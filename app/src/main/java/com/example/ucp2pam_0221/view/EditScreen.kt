package com.example.ucp2pam_0221.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam_0221.viewmodel.EditViewModel
import com.example.ucp2pam_0221.viewmodel.PenyediaViewModel

@Composable
fun EditHewanScreen(
    onNavigateBack: () -> Unit,
    onSavedSuccess: () -> Unit,
    viewModel: EditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState = viewModel.uiState

    Scaffold(
        topBar = {
            TernakTopBar(
                title = "Edit Data Ternak",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isInitialLoading -> LoadingScreenState(message = "Memuat data hewan...")
                uiState.loadError != null -> ErrorScreenState(
                    message = uiState.loadError,
                    onRetry = viewModel::loadExisting
                )
                else -> HewanFormBody(
                    uiState = uiState,
                    submitLabel = "Simpan Perubahan",
                    onValueChange = viewModel::updateForm,
                    onSubmit = { viewModel.saveEdit(onSavedSuccess) }
                )
            }
        }
    }
}
