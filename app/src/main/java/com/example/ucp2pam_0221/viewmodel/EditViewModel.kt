package com.example.ucp2pam_0221.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0221.modeldata.ApiFailure
import com.example.ucp2pam_0221.modeldata.DetailHewanForm
import com.example.ucp2pam_0221.modeldata.FormHewanUiState
import com.example.ucp2pam_0221.modeldata.toDetailHewanForm
import com.example.ucp2pam_0221.modeldata.toHewanRequest
import com.example.ucp2pam_0221.repositori.HewanRepository
import com.example.ucp2pam_0221.repositori.SessionManager
import com.example.ucp2pam_0221.uicontroller.DestinasiEdit
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val hewanRepository: HewanRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val hewanId: Int = checkNotNull(savedStateHandle[DestinasiEdit.hewanIdArg])

    var uiState by mutableStateOf(FormHewanUiState(isInitialLoading = true))
        private set

    init {
        loadExisting()
    }

    fun loadExisting() {
        viewModelScope.launch {
            uiState = uiState.copy(isInitialLoading = true, loadError = null)
            val result = hewanRepository.getHewanById(hewanId)
            result.onSuccess { hewan ->
                val form = hewan.toDetailHewanForm()
                uiState = FormHewanUiState(
                    form = form,
                    isEntryValid = HewanFormValidator.validate(form) == null,
                    isInitialLoading = false
                )
            }.onFailure { err ->
                val failure = err as? ApiFailure
                if (failure?.isUnauthorized == true) {
                    sessionManager.clearSession()
                }
                uiState = uiState.copy(
                    isInitialLoading = false,
                    loadError = err.message ?: "Gagal memuat data hewan",
                    isSessionExpired = failure?.isUnauthorized == true
                )
            }
        }
    }

    fun updateForm(updated: DetailHewanForm) {
        val err = HewanFormValidator.validate(updated)
        uiState = uiState.copy(
            form = updated,
            isEntryValid = err == null,
            validationMessage = err,
            submitError = null
        )
    }

    fun saveEdit(onSuccess: () -> Unit) {
        val validationError = HewanFormValidator.validate(uiState.form)
        if (validationError != null) {
            uiState = uiState.copy(
                isEntryValid = false,
                validationMessage = validationError,
                submitError = validationError
            )
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isSubmitting = true, submitError = null)
            val result = hewanRepository.updateHewan(hewanId, uiState.form.toHewanRequest())
            result.onSuccess {
                uiState = uiState.copy(isSubmitting = false)
                onSuccess()
            }.onFailure { err ->
                val failure = err as? ApiFailure
                if (failure?.isUnauthorized == true) {
                    sessionManager.clearSession()
                }
                uiState = uiState.copy(
                    isSubmitting = false,
                    submitError = err.message ?: "Gagal memperbarui data hewan",
                    isSessionExpired = failure?.isUnauthorized == true
                )
            }
        }
    }
}
