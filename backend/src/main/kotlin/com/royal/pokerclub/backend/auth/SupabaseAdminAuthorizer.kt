package com.royal.pokerclub.backend.auth

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

class SupabaseAdminAuthorizer(
    private val projectUrl: String,
    private val publishableKey: String,
    private val client: HttpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build()
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun isAdmin(accessToken: String): Boolean = withContext(Dispatchers.IO) {
        if (projectUrl.isBlank() || publishableKey.isBlank() || accessToken.isBlank()) return@withContext false
        val userResponse = request("$projectUrl/auth/v1/user", accessToken)
        if (userResponse.statusCode() != 200) return@withContext false
        val userId = runCatching { json.parseToJsonElement(userResponse.body()).jsonObject["id"]?.jsonPrimitive?.content }.getOrNull()
            ?: return@withContext false
        if (!userId.matches(Regex("^[0-9a-fA-F-]{36}$"))) return@withContext false
        val profileResponse = request("$projectUrl/rest/v1/profiles?id=eq.$userId&select=role", accessToken)
        if (profileResponse.statusCode() != 200) return@withContext false
        runCatching {
            json.parseToJsonElement(profileResponse.body()).jsonArray.firstOrNull()
                ?.jsonObject?.get("role")?.jsonPrimitive?.content == "admin"
        }.getOrDefault(false)
    }

    private fun request(url: String, accessToken: String): HttpResponse<String> = client.send(
        HttpRequest.newBuilder(URI.create(url))
            .timeout(Duration.ofSeconds(8))
            .header("apikey", publishableKey)
            .header("Authorization", "Bearer $accessToken")
            .header("Accept", "application/json")
            .GET()
            .build(),
        HttpResponse.BodyHandlers.ofString()
    )
}
