package com.royal.pokerclub.backend.config

data class ServerConfig(val host: String, val port: Int) {
    companion object {
        fun fromEnvironment(environment: Map<String, String> = System.getenv()): ServerConfig {
            val host = environment["ROYAL_BACKEND_HOST"]?.takeIf { it.isNotBlank() } ?: "0.0.0.0"
            val port = environment["ROYAL_BACKEND_PORT"]?.toIntOrNull() ?: 8080
            require(port in 1..65535) { "ROYAL_BACKEND_PORT must be between 1 and 65535." }
            return ServerConfig(host, port)
        }
    }
}
