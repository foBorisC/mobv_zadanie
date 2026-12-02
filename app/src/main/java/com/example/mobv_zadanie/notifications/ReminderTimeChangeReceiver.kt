package com.example.mobv_zadanie.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderTimeChangeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        DailyChallengeScheduler.scheduleNext(context)
    }
}
