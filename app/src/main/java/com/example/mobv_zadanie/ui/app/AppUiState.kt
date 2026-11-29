package com.example.mobv_zadanie.ui.app

sealed interface AppUiState {
    data object Loading : AppUiState
    data object Onboarding : AppUiState
    data object Ready : AppUiState
    data object Error : AppUiState
}

