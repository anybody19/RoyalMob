package com.royal.pokerclub.backend.api

import kotlinx.serialization.Serializable
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get

@Serializable
data class HealthResponse(val status: String)

fun Route.healthRoutes() {
    get("/health") {
        call.respond(HealthResponse(status = "ok"))
    }
}
