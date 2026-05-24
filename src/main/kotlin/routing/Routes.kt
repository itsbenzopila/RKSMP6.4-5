package org.example.routing

import org.example.data.repository.PrizeRepositoryImpl
import org.example.data.repository.UserRepositoryImpl
import org.example.model.LoginRequest
import org.example.model.TokenResponse
import org.example.security.JwtConfig
import org.example.security.PasswordHasher
import org.example.data.database.UsersTable
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.call
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.*
import io.github.smiley4.ktorswaggerui.routing.openApiSpec
import io.github.smiley4.ktorswaggerui.routing.swaggerUI
import io.github.smiley4.ktorswaggerui.dsl.routing.post
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

fun Application.configureRouting() {
    val userRepo = UserRepositoryImpl()
    val prizeRepo = PrizeRepositoryImpl()

    routing {
        route("api.json") {
            openApiSpec()
        }
        route("swagger") {
            swaggerUI("/api.json")
        }

        // --- ПУБЛИЧНЫЕ ЭНДПОИНТЫ ---
        post("/login", {
            description = "Авторизация пользователя"
            request { body<LoginRequest>() }
            response { HttpStatusCode.OK to { description = "Успешный вход" } }
        }) {
            val request = call.receive<LoginRequest>()

            val token = newSuspendedTransaction(Dispatchers.IO) {
                val userRow = userRepo.findByUsername(request.username)
                if (userRow != null && PasswordHasher.verify(request.password, userRow[UsersTable.passwordHash])) {
                    JwtConfig.generateToken(userRow[UsersTable.id], userRow[UsersTable.username])
                } else null
            }

            if (token != null) {
                call.respond(HttpStatusCode.OK, TokenResponse(token))
            } else {
                call.respond(HttpStatusCode.Unauthorized, "Неверный логин или пароль")
            }
        } // <--- ВОТ ЗДЕСЬ ЗАКАНЧИВАЕТСЯ POST /login

        // --- ЗАЩИЩЕННЫЕ ЭНДПОИНТЫ (Вынесены наружу!) ---
        authenticate("auth-jwt") {
            get("/prizes") {
                val prizes = prizeRepo.getAllPrizes()
                call.respond(prizes)
            }

            route("/users/me") {
                get {
                    val principal = call.principal<JWTPrincipal>()
                    val userId = principal!!.payload.getClaim("id").asInt()
                    val profile = userRepo.getUserProfile(userId)
                    if (profile != null) call.respond(profile)
                    else call.respond(HttpStatusCode.NotFound)
                }

                get("/prizes") {
                    val principal = call.principal<JWTPrincipal>()
                    val userId = principal!!.payload.getClaim("id").asInt()
                    val favorites = prizeRepo.getFavoritePrizes(userId)
                    call.respond(favorites)
                }

                post("/prizes/{prizeId}") {
                    val principal = call.principal<JWTPrincipal>()
                    val userId = principal!!.payload.getClaim("id").asInt()
                    val prizeId = call.parameters["prizeId"] ?: return@post call.respond(HttpStatusCode.BadRequest)
                    prizeRepo.addFavorite(userId, prizeId)
                    call.respond(HttpStatusCode.Created, "Премия добавлена в избранное")
                }

                delete("/prizes/{prizeId}") {
                    val principal = call.principal<JWTPrincipal>()
                    val userId = principal!!.payload.getClaim("id").asInt()
                    val prizeId = call.parameters["prizeId"] ?: return@delete call.respond(HttpStatusCode.BadRequest)
                    prizeRepo.removeFavorite(userId, prizeId)
                    call.respond(HttpStatusCode.OK, "Премия удалена из избранного")
                }
            }
        }
    }
}