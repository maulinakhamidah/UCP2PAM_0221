package com.example.ucp2pam_0221.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0221.modeldata.ApiFailure
import com.example.ucp2pam_0221.modeldata.DetailHewanForm
import com.example.ucp2pam_0221.modeldata.FormHewanUiState
import com.example.ucp2pam_0221.modeldata.toHewanRequest
import com.example.ucp2pam_0221.repositori.HewanRepository
import com.example.ucp2pam_0221.repositori.SessionManager
import kotlinx.coroutines.launch

object HewanFormValidator {
    private val dateRegex = Regex("""^\d{4}-\d{2}-\d{2}$""")

    fun validate(form: DetailHewanForm): String? {
        if (form.nama.trim().isEmpty()) return "Nama hewan wajib diisi"
        if (form.jenis.trim().isEmpty()) return "Jenis hewan wajib diisi"
        val hargaInt = form.harga.trim().toIntOrNull()
        if (hargaInt == null || hargaInt <= 0) return "Harga harus berupa angka lebih dari 0"
        val tgl = form.tanggalLahir.trim()
        if (tgl.isNotEmpty() && !dateRegex.matches(tgl)) {
            return "Format tanggal lahir harus YYYY-MM-DD"
        }
        return null
    }
}

class EntryViewModel(
    private val hewanRepository: HewanRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    var uiState by mutableStateOf(FormHewanUiState())
        private set

    fun updateForm(updated: DetailHewanForm) {
        val err = HewanFormValidator.validate(updated)
        uiState = uiState.copy(
            form = updated,
            isEntryValid = err == null,
            validationMessage = err,
            submitError = null
        )
    }

    fun saveHewan(onSuccess: () -> Unit) {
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
            val result = hewanRepository.createHewan(uiState.form.toHewanRequest())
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
                    submitError = err.message ?: "Gagal menyimpan data hewan",
                    isSessionExpired = failure?.isUnauthorized == true
                )
            }
        }
    }
}
