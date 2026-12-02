package com.example.mobv_zadanie.ui.challenges

import androidx.compose.runtime.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mobv_zadanie.domain.repository.HistoryRepository

@Composable
fun ChallengesRoute(repository: HistoryRepository) {
    val factory = remember(repository) {
        viewModelFactory { initializer { ChallengesViewModel(repository) } }
    }
    val challengesViewModel: ChallengesViewModel = viewModel(factory = factory)
    val state by challengesViewModel.uiState.collectAsStateWithLifecycle()
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner, challengesViewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) challengesViewModel.refreshDate()
        }
        owner.lifecycle.addObserver(observer)
        challengesViewModel.refreshDate()
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    ChallengesScreen(state, challengesViewModel::reload)
}
