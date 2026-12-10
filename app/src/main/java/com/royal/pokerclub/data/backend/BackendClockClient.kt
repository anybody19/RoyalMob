package com.royal.pokerclub.data.backend

import com.royal.pokerclub.data.SupabaseClientProvider
import com.royal.pokerclub.domain.model.PokerClockSnapshot
import io.github.jan.supabase.auth.auth
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

object BackendClockClient {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val client by lazy {
        HttpClient(Android) {
            expectSuccess = false
            install(HttpTimeout) {
                connectTimeoutMillis = 5_000
                requestTimeoutMillis = 8_000
                socketTimeoutMillis = 8_000
            }
        }
    }

    suspend fun openAdminSession(): RemoteClockSession {
        val accessToken = SupabaseClientProvider.client.auth.currentAccessTokenOrNull()
            ?: throw IllegalStateException("Требуется войти в аккаунт заново.")
        return request("POST", "/api/clock/session", accessToken, null)
    }

    suspend fun loadState(session: String): RemoteClockSnapshot = request("GET", "/api/clock/state", session, null)

    suspend fun saveConfiguration(session: String, snapshot: PokerClockSnapshot): RemoteClockSnapshot = request(
        "PUT",
        "/api/clock/configuration",
        session,
        json.encodeToString(SaveRemoteClockConfiguration(
            UUID.randomUUID().toString(),
            snapshot.version,
            RemoteClockConfiguration(
                snapshot.tournamentId,
                snapshot.tournamentTitle,
                snapshot.structureId,
                snapshot.levels.map { RemoteClockLevel(it.durationMinutes, it.smallBlind, it.bigBlind, it.ante, it.isBreak) }
            )
        ))
    )

    suspend fun command(session: String, snapshot: PokerClockSnapshot, command: String, amountSeconds: Long = 60, commandId: String = UUID.randomUUID().toString()): RemoteClockSnapshot = request(
        "POST",
        "/api/clock/commands",
        session,
        json.encodeToString(RemoteClockCommand(commandId, snapshot.version, command, amountSeconds))
    )

    suspend fun createViewerToken(session: String): RemoteViewerToken = request("POST", "/api/clock/viewer-token", session, null)

    private suspend inline fun <reified T> request(method: String, path: String, bearer: String, body: String?): T {
        val base = BackendConfig.baseUrl.trim().trimEnd('/')
        if (base.isBlank()) throw IllegalStateException("Адрес backend для этого устройства не настроен.")
        val response = when (method) {
            "GET" -> client.get("$base$path") { header("Authorization", "Bearer $bearer") }
            "PUT" -> client.put("$base$path") {
                header("Authorization", "Bearer $bearer")
                header("Content-Type", "application/json")
                setBody(body.orEmpty())
            }
            else -> client.post("$base$path") {
                header("Authorization", "Bearer $bearer")
                if (body != null) {
                    header("Content-Type", "application/json")
                    setBody(body)
                }
            }
        }
        val text = response.bodyAsText()
        if (!response.status.isSuccess()) throw IllegalStateException("Backend ответил HTTP ${response.status.value}: ${text.take(180)}")
        return json.decodeFromString(text)
    }
}

@Serializable
data class RemoteClockLevel(val durationMinutes: Int, val smallBlind: Int, val bigBlind: Int, val ante: Int, val isBreak: Boolean)

@Serializable
data class RemoteClockConfiguration(val tournamentId: String, val tournamentTitle: String, val structureId: String, val levels: List<RemoteClockLevel>)

@Serializable
data class RemoteClockSnapshot(
    val version: Long = 0,
    val commandIds: List<String> = emptyList(),
    val configuration: RemoteClockConfiguration? = null,
    val currentIndex: Int = 0,
    val running: Boolean = false,
    val deadlineEpochMillis: Long? = null,
    val pausedRemainingMillis: Long = 0,
    val updatedAtEpochMillis: Long = System.currentTimeMillis()
) {
    fun toLocal(): PokerClockSnapshot = configuration?.let { config ->
        PokerClockSnapshot(
            tournamentId = config.tournamentId,
            tournamentTitle = config.tournamentTitle,
            structureId = config.structureId,
            levels = config.levels.map { com.royal.pokerclub.domain.model.PokerClockLevel(it.durationMinutes, it.smallBlind, it.bigBlind, it.ante, it.isBreak) },
            currentIndex = currentIndex,
            running = running,
            deadlineEpochMillis = deadlineEpochMillis,
            pausedRemainingMillis = pausedRemainingMillis,
            version = version
        )
    } ?: PokerClockSnapshot(version = version)
}

@Serializable
data class SaveRemoteClockConfiguration(val commandId: String, val expectedVersion: Long, val configuration: RemoteClockConfiguration)

@Serializable
data class RemoteClockCommand(val commandId: String, val expectedVersion: Long, val command: String, val amountSeconds: Long = 60)

@Serializable
data class RemoteClockSession(val sessionToken: String, val expiresAtEpochMillis: Long)

@Serializable
data class RemoteViewerToken(val viewerToken: String, val expiresAtEpochMillis: Long)
