package com.royal.pokerclub.backend

import com.royal.pokerclub.backend.config.ServerConfig
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty

fun main() {
    val config = ServerConfig.fromEnvironment()
    println("Запуск ROYAL Backend: http://${config.host}:${config.port}")
    embeddedServer(Netty, host = config.host, port = config.port, module = { module() }).start(wait = true)
}
