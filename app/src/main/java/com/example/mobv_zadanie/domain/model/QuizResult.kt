package com.example.mobv_zadanie.domain.model

data class QuizAnswer(
    val question: QuizQuestion,
    val selectedOptionId: String?,
    val responseTimeMillis: Long
) {
    val isCorrect: Boolean get() = selectedOptionId == question.correctOptionId
}

data class QuizResult(
    val config: QuizConfig,
    val startedAtEpochMillis: Long,
    val durationMillis: Long,
    val answers: List<QuizAnswer>,
    val completionNote: String? = null,
    val id: String = java.util.UUID.randomUUID().toString(),
    val finishedAtEpochMillis: Long = System.currentTimeMillis()
) {
    val correctCount: Int get() = answers.count { it.isCorrect }
    val incorrectCount: Int get() = answers.size - correctCount
}
