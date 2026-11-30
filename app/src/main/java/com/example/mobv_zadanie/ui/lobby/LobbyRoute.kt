package com.example.mobv_zadanie.ui.lobby

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobv_zadanie.domain.repository.TriviaRepository

@Composable
fun LobbyRoute(repository: TriviaRepository) {
    val factory = remember(repository) {
        createLobbyViewModelFactory(repository)
    }

    val lobbyViewModel: LobbyViewModel = viewModel(
        factory = factory
    )

    val uiState by lobbyViewModel.uiState.collectAsStateWithLifecycle()

    QuizLobbyScreen(
        uiState = uiState,
        onDifficultySelected = lobbyViewModel::onDifficultySelected,
        onQuestionTypeSelected = lobbyViewModel::onQuestionTypeSelected,
        onCategorySelected = lobbyViewModel::onCategorySelected,
        onRetryClick = lobbyViewModel::loadCategories
    )
}