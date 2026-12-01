package com.example.mobv_zadanie.domain.model

enum class HistorySort(val label: String) {
    NEWEST("Najnovšie"), BEST_SCORE("Najlepšie skóre"), FASTEST("Najkratší čas")
}

data class QuizHistoryEntry(
    val id: String,
    val startedAtEpochMillis: Long,
    val categoryName: String,
    val gameMode: GameMode,
    val difficulty: Difficulty,
    val questionCount: Int,
    val correctCount: Int,
    val incorrectCount: Int,
    val durationMillis: Long,
    val completionNote: String?
)
