package com.example.mobv_zadanie.domain.model

data class AnswerOption(val id: String, val text: String)

data class QuizQuestion(
    val id: String,
    val text: String,
    val category: String,
    val difficulty: Difficulty,
    val questionType: QuestionType,
    val options: List<AnswerOption>,
    val correctOptionId: String
)
