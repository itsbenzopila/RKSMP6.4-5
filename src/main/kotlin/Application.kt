package org.example

import org.example.data.database.DatabaseFactory
import org.example.plugins.configurePlugins
import org.example.routing.configureRouting
import io.ktor.server.application.Application
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import org.example.security.PasswordHasher

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module).start(wait = true)
}

fun Application.module() {
    val generatedHash = PasswordHasher.hash("password123")
    println("ПРАВИЛЬНЫЙ ХЭШ ДЛЯ PASSWORD123: $generatedHash")
    DatabaseFactory.init() // Инициализация HikariCP и создание таблиц
    configurePlugins()     // Подключение JSON, JWT, Swagger, Logging
    configureRouting()     // Подключение всех роутов
}