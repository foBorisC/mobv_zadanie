package com.example.mobv_zadanie.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.mobv_zadanie.data.local.ProfileSettingsDataSource
import com.example.mobv_zadanie.data.local.history.QuizDatabase
import com.example.mobv_zadanie.domain.challenge.StreakCalculator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import java.time.ZonedDateTime

class DailyChallengeWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val now = ZonedDateTime.now()
        val date = now.toLocalDate()
        if (inputData.getString(DailyChallengeScheduler.TARGET_DATE) != date.toString() ||
            inputData.getString(DailyChallengeScheduler.ZONE) != now.zone.id) {
            DailyChallengeScheduler.scheduleNext(applicationContext)
            return Result.success()
        }
        // A clock change can make an already scheduled task run before 17:00.
        if (now.hour < 17) return Result.retry()
        DailyChallengeScheduler.scheduleNext(applicationContext)
        try {
            val notifications = AppNotifications(applicationContext)
            if (!notifications.hasPermission()) return Result.success()
            if (ProfileSettingsDataSource(applicationContext).profile.first() == null) return Result.success()
            val preferences = NotificationPreferences(applicationContext)
            if (preferences.lastReminderDate() == date.toString()) return Result.success()
            val dao = QuizDatabase.getInstance(applicationContext).historyDao()
            val times = dao.observeQualifyingCompletionTimes().first()
            if (StreakCalculator.calculate(times, date, now.zone).todayCompleted) return Result.success()
            if (notifications.showDailyReminder(date)) {
                preferences.markReminderDate(date.toString())
                // A game may have finished while the reminder was being prepared.
                val latest = dao.observeQualifyingCompletionTimes().first()
                if (StreakCalculator.calculate(latest, date, now.zone).todayCompleted) {
                    notifications.cancelDailyReminder(date)
                }
            }
            return Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            return Result.retry()
        }
    }
}
