package com.example.ucp2pam_0221.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ucp2pam_0221.TernakApplication

fun CreationExtras.ternakApplication(): TernakApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TernakApplication)

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            val app = ternakApplication()
            LoginViewModel(
                authRepository = app.container.authRepository,
                sessionManager = app.container.sessionManager
            )
        }
        initializer {
            val app = ternakApplication()
            RegisterViewModel(
                authRepository = app.container.authRepository
            )
        }
        initializer {
            val app = ternakApplication()
            HomeViewModel(
                hewanRepository = app.container.hewanRepository,
                authRepository = app.container.authRepository,
                sessionManager = app.container.sessionManager
            )
        }
        initializer {
            val app = ternakApplication()
            EntryViewModel(
                hewanRepository = app.container.hewanRepository,
                sessionManager = app.container.sessionManager
            )
        }
        initializer {
            val app = ternakApplication()
            DetailViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                hewanRepository = app.container.hewanRepository,
                sessionManager = app.container.sessionManager
            )
        }
        initializer {
            val app = ternakApplication()
            EditViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                hewanRepository = app.container.hewanRepository,
                sessionManager = app.container.sessionManager
            )
        }
    }
}
