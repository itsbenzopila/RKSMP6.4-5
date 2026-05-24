package org.example.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(val username: String, val password: String)

@Serializable
data class TokenResponse(val token: String)

@Serializable
data class UserDto(val id: Int, val username: String, val role: String)

@Serializable
data class PrizeDto(
    val id: String,
    val awardYear: String,
    val category: String,
    val motivation: String? = null
)