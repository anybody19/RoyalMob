package com.royal.pokerclub.backend.clock

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

class ClockStore(statePath: String, private val timeSource: () -> Long = System::currentTimeMillis) {
    private val path: Path = Paths.get(statePath).toAbsolutePath()
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val random = SecureRandom()
    private var data = load()

    @Synchronized
    fun snapshot(): ClockSnapshot {
        advanceIfNeeded()
        return data.snapshot
    }

    @Synchronized
    fun issueAdminSession(): AdminSessionResponse {
        val now = timeSource()
        val token = newToken()
        val expiry = now + ADMIN_TTL_MILLIS
        data = data.copy(adminSessions = (data.adminSessions + (digest(token) to expiry)).filterValues { it > now })
        persist()
        return AdminSessionResponse(token, expiry)
    }

    @Synchronized
    fun isAdminSession(token: String): Boolean = valid(data.adminSessions, token)

    @Synchronized
    fun issueViewerToken(token: String): ViewerTokenResponse {
        require(valid(data.adminSessions, token)) { "admin_session_required" }
        val now = timeSource()
        val viewer = newToken()
        val expiry = now + VIEWER_TTL_MILLIS
        data = data.copy(viewerTokens = (data.viewerTokens + (digest(viewer) to expiry)).filterValues { it > now })
        persist()
        return ViewerTokenResponse(viewer, expiry)
    }

    @Synchronized
    fun isViewerToken(token: String): Boolean = valid(data.viewerTokens, token)

    @Synchronized
    fun saveConfiguration(request: SaveClockConfigurationRequest): ClockSnapshot {
        require(request.commandId.matches(COMMAND_ID_PATTERN)) { "invalid_command_id" }
        advanceIfNeeded()
        if (request.commandId in data.snapshot.commandIds) return data.snapshot
        checkVersion(request.expectedVersion)
        validate(request.configuration)
        if (data.snapshot.running) throw ClockConflict("pause_clock_before_editing")
        val firstDuration = request.configuration.levels.first().durationMinutes * 60_000L
        return commit(
            data.snapshot.copy(
                configuration = request.configuration,
                currentIndex = 0,
                running = false,
                deadlineEpochMillis = null,
                pausedRemainingMillis = firstDuration
            ),
            request.commandId
        )
    }

    @Synchronized
    fun execute(request: ClockCommandRequest): ClockSnapshot {
        require(request.commandId.matches(COMMAND_ID_PATTERN)) { "invalid_command_id" }
        advanceIfNeeded()
        if (request.commandId in data.snapshot.commandIds) return data.snapshot
        checkVersion(request.expectedVersion)
        val config = data.snapshot.configuration ?: throw ClockConflict("clock_configuration_required")
        val levels = config.levels
        val index = data.snapshot.currentIndex.coerceIn(0, levels.lastIndex)
        val current = levels[index]
        val now = timeSource()
        val remaining = if (data.snapshot.running) {
            ((data.snapshot.deadlineEpochMillis ?: now) - now).coerceAtLeast(0)
        } else data.snapshot.pausedRemainingMillis
        val next = when (request.command.lowercase()) {
            "start", "resume" -> {
                if (data.snapshot.running) throw ClockConflict("clock_already_running")
                if (remaining <= 0) throw ClockConflict("clock_level_finished")
                data.snapshot.copy(running = true, deadlineEpochMillis = now + remaining, pausedRemainingMillis = remaining)
            }
            "pause" -> {
                if (!data.snapshot.running) throw ClockConflict("clock_not_running")
                data.snapshot.copy(running = false, deadlineEpochMillis = null, pausedRemainingMillis = remaining)
            }
            "next" -> moveTo(index + 1, levels, now)
            "previous" -> moveTo((index - 1).coerceAtLeast(0), levels, now)
            "reset" -> data.snapshot.copy(
                currentIndex = 0,
                running = false,
                deadlineEpochMillis = null,
                pausedRemainingMillis = levels.first().durationMinutes * 60_000L
            )
            "finish" -> data.snapshot.copy(running = false, deadlineEpochMillis = null, pausedRemainingMillis = 0)
            "add_time" -> adjustTime(remaining, request.amountSeconds, now, true)
            "remove_time" -> adjustTime(remaining, request.amountSeconds, now, false)
            "start_break" -> {
                val breakIndex = levels.indices.firstOrNull { it > index && levels[it].isBreak }
                    ?: throw ClockConflict("no_next_break")
                moveTo(breakIndex, levels, now)
            }
            "end_break" -> {
                if (!current.isBreak) throw ClockConflict("current_level_is_not_break")
                moveTo(index + 1, levels, now)
            }
            else -> throw IllegalArgumentException("unknown_clock_command")
        }
        return commit(next, request.commandId)
    }

    private fun adjustTime(remaining: Long, amount: Long, now: Long, add: Boolean): ClockSnapshot {
        require(amount in 1..86_400) { "invalid_time_adjustment" }
        val delta = amount * 1000L
        val adjusted = if (add) remaining + delta else (remaining - delta).coerceAtLeast(0)
        return if (data.snapshot.running) data.snapshot.copy(
            deadlineEpochMillis = now + adjusted,
            pausedRemainingMillis = adjusted,
            running = adjusted > 0
        ) else data.snapshot.copy(pausedRemainingMillis = adjusted)
    }

    private fun moveTo(target: Int, levels: List<ClockLevel>, now: Long): ClockSnapshot {
        if (target !in levels.indices) throw ClockConflict("no_level_in_that_direction")
        val remaining = levels[target].durationMinutes * 60_000L
        return data.snapshot.copy(
            currentIndex = target,
            running = data.snapshot.running,
            deadlineEpochMillis = if (data.snapshot.running) now + remaining else null,
            pausedRemainingMillis = remaining
        )
    }

    private fun advanceIfNeeded() {
        val current = data.snapshot
        val config = current.configuration ?: return
        if (!current.running) return
        var index = current.currentIndex
        var deadline = current.deadlineEpochMillis ?: return
        val now = timeSource()
        if (deadline > now) return
        while (deadline <= now && index < config.levels.lastIndex) {
            index += 1
            deadline += config.levels[index].durationMinutes * 60_000L
        }
        if (index == config.levels.lastIndex && deadline <= now) {
            data = data.copy(snapshot = current.copy(
                version = current.version + 1,
                currentIndex = index,
                running = false,
                deadlineEpochMillis = null,
                pausedRemainingMillis = 0,
                updatedAtEpochMillis = now
            ))
        } else {
            data = data.copy(snapshot = current.copy(
                version = current.version + 1,
                currentIndex = index,
                deadlineEpochMillis = deadline,
                pausedRemainingMillis = (deadline - now).coerceAtLeast(0),
                updatedAtEpochMillis = now
            ))
        }
        persist()
    }

    private fun commit(snapshot: ClockSnapshot, commandId: String): ClockSnapshot {
        val ids = (data.snapshot.commandIds + commandId).takeLast(MAX_COMMAND_IDS)
        data = data.copy(snapshot = snapshot.copy(
            version = data.snapshot.version + 1,
            commandIds = ids,
            updatedAtEpochMillis = timeSource()
        ))
        persist()
        return data.snapshot
    }

    private fun checkVersion(expected: Long) {
        if (expected != data.snapshot.version) throw ClockConflict("clock_version_conflict", data.snapshot.version)
    }

    private fun validate(configuration: ClockConfiguration) {
        require(configuration.tournamentId.isNotBlank()) { "tournament_id_required" }
        require(configuration.tournamentTitle.isNotBlank()) { "tournament_title_required" }
        require(configuration.levels.isNotEmpty()) { "clock_levels_required" }
        require(configuration.levels.all {
            it.durationMinutes > 0 && it.smallBlind >= 0 && it.ante >= 0 && (it.isBreak || it.bigBlind > 0)
        }) { "invalid_clock_level" }
    }

    private fun valid(tokens: Map<String, Long>, token: String): Boolean {
        val now = timeSource()
        val hash = digest(token)
        return tokens[hash]?.let { it > now } == true
    }

    private fun newToken(): String = ByteArray(32).also(random::nextBytes).let {
        Base64.getUrlEncoder().withoutPadding().encodeToString(it)
    }

    private fun digest(token: String): String = MessageDigest.getInstance("SHA-256").digest(token.toByteArray())
        .joinToString("") { byte -> "%02x".format(byte) }

    private fun load(): StoredClockData = if (!Files.exists(path)) StoredClockData()
    else json.decodeFromString<StoredClockData>(Files.readString(path))

    private fun persist() {
        Files.createDirectories(path.parent)
        val temp = path.resolveSibling(path.fileName.toString() + ".tmp")
        Files.writeString(temp, json.encodeToString(data))
        runCatching { Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE) }
            .getOrElse { Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING) }
    }

    @Serializable
    private data class StoredClockData(
        val snapshot: ClockSnapshot = ClockSnapshot(),
        val adminSessions: Map<String, Long> = emptyMap(),
        val viewerTokens: Map<String, Long> = emptyMap()
    )

    companion object {
        private const val ADMIN_TTL_MILLIS = 30 * 60 * 1000L
        private const val VIEWER_TTL_MILLIS = 24 * 60 * 60 * 1000L
        private const val MAX_COMMAND_IDS = 100
        private val COMMAND_ID_PATTERN = Regex("^[0-9a-fA-F-]{36}$")
    }
}

class ClockConflict(message: String, val currentVersion: Long? = null) : RuntimeException(message)
