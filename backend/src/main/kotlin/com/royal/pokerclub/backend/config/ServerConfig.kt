package com.royal.pokerclub.backend.config

data class ServerConfig(
    val host: String,
    val port: Int,
    val supabaseUrl: String,
    val supabasePublishableKey: String,
    val statePath: String
) {
    companion object {
        fun fromEnvironment(environment: Map<String, String> = System.getenv()): ServerConfig {
            val host = environment["ROYAL_BACKEND_HOST"]?.takeIf { it.isNotBlank() } ?: "0.0.0.0"
            val port = environment["ROYAL_BACKEND_PORT"]?.toIntOrNull() ?: 8080
            require(port in 1..65535) { "ROYAL_BACKEND_PORT must be between 1 and 65535." }
            val supabaseUrl: String = environment["ROYAL_SUPABASE_URL"]?.trimEnd('/') ?: ""
            val publishableKey: String = environment["ROYAL_SUPABASE_PUBLISHABLE_KEY"] ?: ""
            val defaultStatePath = java.nio.file.Paths.get(System.getProperty("user.home") ?: ".", ".royal", "clock-state.json").toString()
            val statePath = environment["ROYAL_CLOCK_STATE_PATH"]?.takeIf { it.isNotBlank() } ?: defaultStatePath
            return ServerConfig(host, port, supabaseUrl, publishableKey, statePath)
        }
    }
}
