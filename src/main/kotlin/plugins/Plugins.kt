package org.example.plugins

import org.example.security.JwtConfig
import io.github.smiley4.ktorswaggerui.SwaggerUI
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import org.slf4j.event.Level

fun Application.configurePlugins() {
    // 1. JSON Serialization
    install(ContentNegotiation) {
        json()
    }

    // 2. Logging
    install(CallLogging) {
        level = Level.INFO
    }

    // 3. Swagger / Redoc Documentation (доступно по адресу /swagger или /redoc)
    install(SwaggerUI) {
        info {
            title = "Nobel Prize API"
            version = "1.0"
            description = "API для работы с лауреатами Нобелевской премии"
        }
    }

    // 4. Authentication (JWT)
    install(Authentication) {
        jwt("auth-jwt") {
            verifier(JwtConfig.verifier)
            validate { credential ->
                if (credential.payload.getClaim("username").asString() != "") {
                    JWTPrincipal(credential.payload)
                } else null
            }
        }
    }
}