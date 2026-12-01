package com.example.mobv_zadanie.ui.quiz

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mobv_zadanie.domain.repository.TriviaRepository
import com.example.mobv_zadanie.domain.repository.HistoryRepository

fun createQuizViewModelFactory(
    repository: TriviaRepository,
    historyRepository: HistoryRepository
): ViewModelProvider.Factory = viewModelFactory {
    initializer { QuizViewModel(repository, historyRepository) }
}
