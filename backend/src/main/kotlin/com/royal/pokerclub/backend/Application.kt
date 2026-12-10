package com.royal.pokerclub.backend

import com.royal.pokerclub.backend.api.clockRoutes
import com.royal.pokerclub.backend.api.healthRoutes
import com.royal.pokerclub.backend.auth.SupabaseAdminAuthorizer
import com.royal.pokerclub.backend.clock.ClockStore
import com.royal.pokerclub.backend.config.ServerConfig
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.routing.routing

fun Application.module() {
    val config = ServerConfig.fromEnvironment()
    val clockStore = ClockStore(config.statePath)
    val authorizer = SupabaseAdminAuthorizer(config.supabaseUrl, config.supabasePublishableKey)
    install(ContentNegotiation) {
        json()
    }
    routing {
        healthRoutes()
        clockRoutes(clockStore, authorizer)
    }
}
