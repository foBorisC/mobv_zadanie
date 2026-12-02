package com.example.mobv_zadanie.domain.model

import java.time.LocalDate

data class StreakProgress(
    val currentStreak: Int,
    val todayCompleted: Boolean,
    val today: LocalDate,
    val targetDays: Int = 7
) {
    val displayedDays: Int get() = currentStreak.coerceAtMost(targetDays)
    val isComplete: Boolean get() = currentStreak >= targetDays
}
