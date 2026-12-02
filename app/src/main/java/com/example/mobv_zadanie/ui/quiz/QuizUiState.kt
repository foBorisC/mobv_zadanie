package com.example.mobv_zadanie.ui.quiz

import com.example.mobv_zadanie.domain.model.*

enum class QuizPhase { LOBBY, LOADING, PLAYING, WAITING, RESULTS, ERROR }

data class QuizUiState(
    val phase: QuizPhase = QuizPhase.LOBBY,
    val config: QuizConfig? = null,
    val questions: List<QuizQuestion> = emptyList(),
    val questionIndex: Int = 0,
    val answers: List<QuizAnswer> = emptyList(),
    val remainingSeconds: Int = 15,
    val questionStarted: Boolean = false,
    val result: QuizResult? = null,
    val errorMessage: String? = null,
    val isSavingResult: Boolean = false,
    val resultSaved: Boolean = false,
    val newMarathonRecord: Boolean = false,
    val saveError: String? = null,
    val isPrefetching: Boolean = false,
    val batchError: String? = null,
    val marathonEndReason: String? = null
) {
    val currentQuestion: QuizQuestion? get() = questions.getOrNull(questionIndex)
    val currentAnswer: QuizAnswer? get() = answers.getOrNull(questionIndex)
}
