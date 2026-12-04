package com.example.ucp2pam_0221.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0221.repositori.AuthRepository
import kotlinx.coroutines.launch

data class RegisterUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class RegisterViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    var uiState by mutableStateOf(RegisterUiState())
        private set

    fun onUsernameChange(value: String) {
        uiState = uiState.copy(username = value, errorMessage = null)
    }

    fun onEmailChange(value: String) {
        uiState = uiState.copy(email = value, errorMessage = null)
    }

    fun onPasswordChange(value: String) {
        uiState = uiState.copy(password = value, errorMessage = null)
    }

    fun onConfirmPasswordChange(value: String) {
        uiState = uiState.copy(confirmPassword = value, errorMessage = null)
    }

    fun register() {
        val username = uiState.username.trim()
        val email = uiState.email.trim()
        val password = uiState.password
        val confirm = uiState.confirmPassword

        val validationError = validateRegisterInput(username, email, password, confirm)
        if (validationError != null) {
            uiState = uiState.copy(errorMessage = validationError)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val result = authRepository.register(username, email, password)
            result.onSuccess { res ->
                uiState = uiState.copy(
                    isLoading = false,
                    successMessage = res.message.ifBlank { "Registrasi berhasil, silakan login" }
                )
            }.onFailure { err ->
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = err.message ?: "Registrasi gagal"
                )
            }
        }
    }

    companion object {
        fun validateRegisterInput(
            username: String,
            email: String,
            password: String,
            confirm: String
        ): String? {
            if (username.length < 3) return "Username minimal 3 karakter"
            if (username.any { it.isWhitespace() }) return "Username tidak boleh mengandung spasi"
            if (email.isBlank() || !email.contains("@") || !email.contains(".")) {
                return "Format email belum valid"
            }
            if (password.length < 8) return "Password minimal 8 karakter"
            if (password != confirm) return "Konfirmasi password tidak cocok"
            return null
        }
    }
}
