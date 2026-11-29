package com.example.mobv_zadanie.ui.app

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mobv_zadanie.domain.repository.ProfileRepository

fun createAppViewModelFactory(
    repository: ProfileRepository
): ViewModelProvider.Factory {
    return viewModelFactory {
        initializer {
            AppViewModel(repository)
        }
    }
}
