package com.example.mobv_zadanie.notifications

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.notificationDataStore by preferencesDataStore(name = "notification_settings")

class NotificationPreferences(context: Context) {
    private val store = context.applicationContext.notificationDataStore
    suspend fun permissionRequested(): Boolean = store.data.first()[PERMISSION_REQUESTED] ?: false
    suspend fun markPermissionRequested() { store.edit { it[PERMISSION_REQUESTED] = true } }
    suspend fun lastReminderDate(): String? = store.data.first()[LAST_REMINDER_DATE]
    suspend fun markReminderDate(date: String) { store.edit { it[LAST_REMINDER_DATE] = date } }

    private companion object {
        val PERMISSION_REQUESTED = booleanPreferencesKey("permission_requested")
        val LAST_REMINDER_DATE = stringPreferencesKey("last_reminder_date")
    }
}
