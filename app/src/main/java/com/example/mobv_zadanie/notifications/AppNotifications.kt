package com.example.mobv_zadanie.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.mobv_zadanie.MainActivity
import com.example.mobv_zadanie.R
import com.example.mobv_zadanie.domain.model.GameMode
import com.example.mobv_zadanie.domain.model.QuizResult
import com.example.mobv_zadanie.domain.notification.GameNotifications
import java.time.Duration
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

class AppNotifications(context: Context) : GameNotifications {
    private val context = context.applicationContext

    fun createChannels() {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannels(listOf(
            NotificationChannel(RECORD_CHANNEL, "Maratónske rekordy", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Oznámenie pri prekonaní osobného rekordu v maratóne."
            },
            NotificationChannel(CHALLENGE_CHANNEL, "Denná 7-dňová výzva", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Pripomienka o 17:00, ak ešte nie je splnená dnešná výzva."
            }
        ))
    }

    fun hasPermission(): Boolean = ContextCompat.checkSelfPermission(
        context, Manifest.permission.POST_NOTIFICATIONS
    ) == PackageManager.PERMISSION_GRANTED

    private fun show(tag: String, id: Int, channel: String, title: String, text: String,
                     timeoutMillis: Long? = null): Boolean {
        createChannels()
        if (!hasPermission() || !NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        val manager = context.getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(channel)?.importance == NotificationManager.IMPORTANCE_NONE) return false
        val intent = Intent(context, MainActivity::class.java).apply {
            action = "${context.packageName}.OPEN_CHALLENGES.$channel"
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(OPEN_TAB_EXTRA, CHALLENGES_TAB)
        }
        val pendingIntent = PendingIntent.getActivity(context, id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val builder = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_challenges)
            .setContentTitle(title).setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pendingIntent).setAutoCancel(true).setOnlyAlertOnce(true)
        timeoutMillis?.let { builder.setTimeoutAfter(it.coerceAtLeast(1L)) }
        return try {
            NotificationManagerCompat.from(context).notify(tag, id, builder.build())
            true
        } catch (_: SecurityException) { false }
    }

    fun showDailyReminder(date: LocalDate): Boolean {
        val now = ZonedDateTime.now()
        val timeout = Duration.between(now, date.plusDays(1).atStartOfDay(now.zone)).toMillis()
        return show("challenge-$date", DAILY_ID, CHALLENGE_CHANNEL,
            "Dnešná výzva ešte čaká",
            "Dokonči dnes hru s úspešnosťou aspoň 80 % a pokračuj v 7-dňovej sérii.", timeout)
    }

    fun cancelDailyReminder(date: LocalDate) {
        NotificationManagerCompat.from(context).cancel("challenge-$date", DAILY_ID)
    }

    override fun onResultSaved(result: QuizResult, newMarathonRecord: Boolean) {
        val zone = ZoneId.systemDefault()
        val finishedDate = Instant.ofEpochMilli(result.finishedAtEpochMillis).atZone(zone).toLocalDate()
        val eligible = result.completionNote == null && result.answers.isNotEmpty() &&
            (result.config.gameMode == GameMode.MARATHON || result.answers.size == 10) &&
            result.correctCount.toLong() * 100 >= result.answers.size.toLong() * 80
        if (eligible && finishedDate == LocalDate.now(zone)) cancelDailyReminder(finishedDate)
        if (newMarathonRecord) {
            show("record-${result.id}", RECORD_ID, RECORD_CHANNEL, "Nový osobný rekord!",
                "V maratóne máš nový rekord: ${result.correctCount} správnych odpovedí.")
        }
    }

    companion object {
        const val OPEN_TAB_EXTRA = "notification_open_tab"
        const val CHALLENGES_TAB = "challenges"
        private const val RECORD_CHANNEL = "marathon_records"
        private const val CHALLENGE_CHANNEL = "daily_challenge"
        private const val DAILY_ID = 1001
        private const val RECORD_ID = 1002
    }
}
