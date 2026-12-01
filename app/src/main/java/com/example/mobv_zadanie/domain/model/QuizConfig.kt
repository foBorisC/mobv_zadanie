package com.example.mobv_zadanie.domain.model

data class QuizConfig(
    val categoryId: Int?,
    val difficulty: Difficulty,
    val questionType: QuestionType,
    val gameMode: GameMode
)
