package com.example.ucp2pam_0221.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0221.modeldata.ApiFailure
import com.example.ucp2pam_0221.modeldata.DetailUiState
import com.example.ucp2pam_0221.repositori.HewanRepository
import com.example.ucp2pam_0221.repositori.SessionManager
import com.example.ucp2pam_0221.uicontroller.DestinasiDetail
import kotlinx.coroutines.launch

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val hewanRepository: HewanRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val hewanId: Int = checkNotNull(savedStateHandle[DestinasiDetail.hewanIdArg])

    var uiState: DetailUiState by mutableStateOf(DetailUiState.Loading)
        private set

    var isDeleting by mutableStateOf(false)
        private set

    var actionError by mutableStateOf<String?>(null)
        private set

    init {
        loadDetail()
    }

    fun loadDetail() {
        viewModelScope.launch {
            uiState = DetailUiState.Loading
            val result = hewanRepository.getHewanById(hewanId)
            result.onSuccess { hewan ->
                uiState = DetailUiState.Success(hewan)
            }.onFailure { err ->
                val failure = err as? ApiFailure
                if (failure?.isUnauthorized == true) {
                    sessionManager.clearSession()
                }
                uiState = DetailUiState.Error(
                    message = err.message ?: "Gagal memuat detail hewan",
                    isUnauthorized = failure?.isUnauthorized == true
                )
            }
        }
    }

    fun deleteHewan(onDeleted: () -> Unit) {
        viewModelScope.launch {
            isDeleting = true
            actionError = null
            val result = hewanRepository.deleteHewan(hewanId)
            result.onSuccess {
                isDeleting = false
                onDeleted()
            }.onFailure { err ->
                val failure = err as? ApiFailure
                if (failure?.isUnauthorized == true) {
                    sessionManager.clearSession()
                }
                isDeleting = false
                actionError = err.message ?: "Gagal menghapus hewan"
            }
        }
    }
}
