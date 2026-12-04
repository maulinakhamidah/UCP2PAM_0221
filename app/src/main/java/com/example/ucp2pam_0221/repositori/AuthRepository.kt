package com.example.ucp2pam_0221.repositori

import com.example.ucp2pam_0221.apiservice.TernakApiService
import com.example.ucp2pam_0221.modeldata.ApiErrorParser
import com.example.ucp2pam_0221.modeldata.LoginRequest
import com.example.ucp2pam_0221.modeldata.LoginResponse
import com.example.ucp2pam_0221.modeldata.RegisterRequest
import com.example.ucp2pam_0221.modeldata.RegisterResponse

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<LoginResponse>
    suspend fun register(username: String, email: String, password: String): Result<RegisterResponse>
    fun logout()
}

class NetworkAuthRepository(
    private val apiService: TernakApiService,
    private val sessionManager: SessionManager
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.login(
                LoginRequest(email = email.trim(), password = password)
            )
            sessionManager.saveSession(
                token = response.token,
                userId = response.user.id,
                username = response.user.username,
                email = email.trim()
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(ApiErrorParser.toApiFailure(e))
        }
    }

    override suspend fun register(
        username: String,
        email: String,
        password: String
    ): Result<RegisterResponse> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(ApiErrorParser.toApiFailure(e))
        }
    }

    override fun logout() {
        sessionManager.clearSession()
    }
}
