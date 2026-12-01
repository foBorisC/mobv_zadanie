package com.example.mobv_zadanie.ui.lobby

import com.example.mobv_zadanie.domain.model.Difficulty
import com.example.mobv_zadanie.domain.model.GameMode
import com.example.mobv_zadanie.domain.model.QuestionType
import com.example.mobv_zadanie.domain.model.QuizCategory

data class LobbyUiState(
    val categories: List<QuizCategory> = emptyList(),
    val selectedCategoryid: Int? = null,
    val selectedDifficulty: Difficulty = Difficulty.ANY,
    val selectedQuestionType: QuestionType = QuestionType.MULTIPLE_CHOICE,
    val selectedGameMode: GameMode = GameMode.CLASSIC,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)