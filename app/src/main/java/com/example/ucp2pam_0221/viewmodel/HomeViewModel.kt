package com.example.ucp2pam_0221.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0221.modeldata.ApiFailure
import com.example.ucp2pam_0221.modeldata.HomeUiState
import com.example.ucp2pam_0221.repositori.AuthRepository
import com.example.ucp2pam_0221.repositori.HewanRepository
import com.example.ucp2pam_0221.repositori.SessionManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class HomeViewModel(
    private val hewanRepository: HewanRepository,
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    var uiState: HomeUiState by mutableStateOf(HomeUiState.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var selectedStatus by mutableStateOf<String?>(null)
        private set

    var actionMessage by mutableStateOf<String?>(null)
        private set

    val currentUsername: String
        get() = sessionManager.session.value.username ?: "Pengguna"

    private var searchJob: Job? = null

    init {
        loadHewan()
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            loadHewan()
        }
    }

    fun onStatusFilterChange(status: String?) {
        selectedStatus = status
        loadHewan()
    }

    fun loadHewan() {
        viewModelScope.launch {
            uiState = HomeUiState.Loading
            val result = hewanRepository.getAllHewan(
                search = searchQuery.ifBlank { null },
                status = selectedStatus
            )
            result.onSuccess { list ->
                uiState = HomeUiState.Success(list)
            }.onFailure { err ->
                val failure = err as? ApiFailure
                if (failure?.isUnauthorized == true) {
                    sessionManager.clearSession()
                }
                uiState = HomeUiState.Error(
                    message = err.message ?: "Gagal memuat data ternak",
                    isUnauthorized = failure?.isUnauthorized == true
                )
            }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            val result = hewanRepository.deleteHewan(id)
            result.onSuccess { msg ->
                actionMessage = msg
                loadHewan()
            }.onFailure { err ->
                val failure = err as? ApiFailure
                if (failure?.isUnauthorized == true) {
                    sessionManager.clearSession()
                }
                actionMessage = err.message ?: "Gagal menghapus data"
            }
        }
    }

    fun clearActionMessage() {
        actionMessage = null
    }

    fun currentServerUrl(): String = sessionManager.getBaseUrl()

    fun updateServerUrl(url: String) {
        if (url.isBlank()) sessionManager.resetBaseUrl() else sessionManager.setBaseUrl(url)
        loadHewan()
    }

    fun logout() {
        authRepository.logout()
    }
}
