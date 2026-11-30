package com.example.mobv_zadanie.ui.lobby

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mobv_zadanie.domain.repository.TriviaRepository

fun createLobbyViewModelFactory(repository: TriviaRepository): ViewModelProvider.Factory {
    return viewModelFactory {
        initializer {
            LobbyViewModel(repository)
        }
    }
}