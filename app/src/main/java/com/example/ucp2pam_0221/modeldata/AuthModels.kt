package com.example.ucp2pam_0221.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class UserDto(
    val id: String,
    val username: String,
    val email: String? = null
)

@Serializable
data class RegisterResponse(
    val success: Boolean = true,
    val message: String,
    val data: UserDto? = null
)

@Serializable
data class LoginResponse(
    val success: Boolean = true,
    val message: String,
    val token: String,
    val user: UserDto
)
