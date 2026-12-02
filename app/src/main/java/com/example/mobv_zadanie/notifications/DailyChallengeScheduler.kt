package com.example.mobv_zadanie.notifications

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.time.Duration
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

object DailyChallengeScheduler {
    fun scheduleNext(context: Context) {
        val now = ZonedDateTime.now()
        var target = now.toLocalDate().atTime(17, 0).atZone(now.zone)
        if (!target.isAfter(now)) target = target.plusDays(1)
        val request = OneTimeWorkRequestBuilder<DailyChallengeWorker>()
            .setInitialDelay(Duration.between(now, target).toMillis(), TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(TARGET_DATE to target.toLocalDate().toString(), ZONE to target.zone.id))
            .addTag("daily-challenge-reminder")
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "daily-challenge-${target.toLocalDate()}-${target.zone.id}", ExistingWorkPolicy.KEEP, request
        )
    }
    const val TARGET_DATE = "target_date"
    const val ZONE = "target_zone"
}
