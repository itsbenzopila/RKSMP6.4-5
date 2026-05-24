package org.example.security

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import java.util.Date

object JwtConfig {
    private const val secret = "super-secret-key-for-nobel-api-32-chars-long"
    private const val issuer = "ktor-nobel-server"
    private const val validityInMs = 30 * 60 * 1000L // 30 минут

    val algorithm: Algorithm = Algorithm.HMAC512(secret)
    val verifier = JWT.require(algorithm).withIssuer(issuer).build()

    fun generateToken(userId: Int, username: String): String {
        return JWT.create()
            .withIssuer(issuer)
            .withClaim("id", userId)
            .withClaim("username", username)
            .withExpiresAt(Date(System.currentTimeMillis() + validityInMs))
            .sign(algorithm)
    }
}