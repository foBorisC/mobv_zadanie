package com.example.mobv_zadanie.domain.challenge

import com.example.mobv_zadanie.domain.model.StreakProgress
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

object StreakCalculator {
    fun calculate(completionTimes: List<Long>, today: LocalDate, zone: ZoneId): StreakProgress {
        val days = completionTimes.asSequence()
            .map { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() }
            .filter { !it.isAfter(today) }
            .toSet()
        val todayCompleted = today in days
        var date = if (todayCompleted) today else today.minusDays(1)
        var streak = 0
        while (date in days) {
            streak++
            date = date.minusDays(1)
        }
        return StreakProgress(streak, todayCompleted, today)
    }
}
