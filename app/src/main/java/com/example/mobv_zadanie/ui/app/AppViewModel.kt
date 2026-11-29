package com.example.mobv_zadanie.ui.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobv_zadanie.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

class AppViewModel(private val repository: ProfileRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<AppUiState>(AppUiState.Loading)
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    init {
        observeProfile()
    }

    private fun observeProfile() {
        viewModelScope.launch {
            try {
                repository.profile.collect { profile ->
                    _uiState.value = if (profile == null) {
                        AppUiState.Onboarding
                    } else {
                        AppUiState.Ready
                    }
                }
            } catch (e: IOException) {
                _uiState.value = AppUiState.Error
            }
        }
    }
}
