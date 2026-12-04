package com.example.ucp2pam_0221.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0221.repositori.AuthRepository
import com.example.ucp2pam_0221.repositori.SessionManager
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    fun onEmailChange(value: String) {
        uiState = uiState.copy(email = value, errorMessage = null)
    }

    fun onPasswordChange(value: String) {
        uiState = uiState.copy(password = value, errorMessage = null)
    }

    fun currentServerUrl(): String = sessionManager.getBaseUrl()

    fun updateServerUrl(url: String) {
        if (url.isBlank()) {
            sessionManager.resetBaseUrl()
        } else {
            sessionManager.setBaseUrl(url)
        }
    }

    fun clearError() {
        uiState = uiState.copy(errorMessage = null)
    }

    fun login() {
        val email = uiState.email.trim()
        val password = uiState.password

        if (email.isEmpty() || !email.contains("@")) {
            uiState = uiState.copy(errorMessage = "Masukkan alamat email yang valid")
            return
        }
        if (password.isEmpty()) {
            uiState = uiState.copy(errorMessage = "Password wajib diisi")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val result = authRepository.login(email, password)
            result.onSuccess {
                uiState = uiState.copy(isLoading = false, isSuccess = true, errorMessage = null)
            }.onFailure { err ->
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = err.message ?: "Login gagal"
                )
            }
        }
    }
}
