package com.example.mobv_zadanie.ui.history

import androidx.activity.compose.BackHandler
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mobv_zadanie.domain.repository.HistoryRepository
import com.example.mobv_zadanie.ui.quiz.QuizPage
import com.example.mobv_zadanie.ui.quiz.QuizResultScreen

@Composable
fun HistoryRoute(repository: HistoryRepository) {
    val factory = remember(repository) {
        viewModelFactory { initializer { HistoryViewModel(repository) } }
    }
    val historyViewModel: HistoryViewModel = viewModel(factory = factory)
    val state by historyViewModel.uiState.collectAsStateWithLifecycle()
    BackHandler(enabled = state.selectedId != null) { historyViewModel.closeDetail() }

    if (state.selectedId == null) {
        HistoryScreen(state, historyViewModel::selectCategory, historyViewModel::selectSort,
            historyViewModel::openDetail, historyViewModel::retry)
    } else {
        val detail = state.detail
        if (detail != null) {
            QuizResultScreen(detail, onReturn = historyViewModel::closeDetail)
        } else {
            QuizPage {
                if (state.detailLoading) CircularProgressIndicator()
                else {
                    Text(state.detailError ?: "Záznam sa nenašiel.")
                    Button(onClick = historyViewModel::retry) { Text("Skúsiť znova") }
                }
                TextButton(onClick = historyViewModel::closeDetail) { Text("Späť do histórie") }
            }
        }
    }
}
