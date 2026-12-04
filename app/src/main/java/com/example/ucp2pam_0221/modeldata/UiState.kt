package com.example.ucp2pam_0221.modeldata

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(val hewanList: List<Hewan>) : HomeUiState
    data class Error(val message: String, val isUnauthorized: Boolean = false) : HomeUiState
}

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Success(val hewan: Hewan) : DetailUiState
    data class Error(val message: String, val isUnauthorized: Boolean = false) : DetailUiState
}

data class FormHewanUiState(
    val form: DetailHewanForm = DetailHewanForm(),
    val isEntryValid: Boolean = false,
    val validationMessage: String? = null,
    val isSubmitting: Boolean = false,
    val isInitialLoading: Boolean = false,
    val loadError: String? = null,
    val submitError: String? = null,
    val isSessionExpired: Boolean = false
)
