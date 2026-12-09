package com.royal.pokerclub.data.backend

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode

object BackendHealthCheck {
    private const val TAG = "RoyalBackendHealth"
    private val client by lazy {
        HttpClient(Android) {
            install(HttpTimeout) {
                connectTimeoutMillis = 4_000
                requestTimeoutMillis = 6_000
                socketTimeoutMillis = 6_000
            }
        }
    }

    suspend fun check() {
        val baseUrl = BackendConfig.baseUrl.trim().trimEnd('/')
        if (baseUrl.isBlank()) {
            Log.e(TAG, "Адрес backend для этого устройства не настроен.")
            return
        }
        try {
            val response = client.get("$baseUrl/health")
            val body = response.bodyAsText()
            if (response.status == HttpStatusCode.OK) {
                Log.i(TAG, "Backend доступен: HTTP ${response.status.value}, ответ: $body")
            } else {
                Log.w(TAG, "Backend ответил с HTTP ${response.status.value}: $body")
            }
        } catch (error: Exception) {
            Log.e(TAG, "Не удалось подключиться к backend: ${error.message ?: error.javaClass.simpleName}", error)
        }
    }
}
