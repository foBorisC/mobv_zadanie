package com.example.mobv_zadanie

import android.os.Bundle
import android.Manifest
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import com.example.mobv_zadanie.notifications.AppNotifications
import com.example.mobv_zadanie.notifications.DailyChallengeScheduler
import com.example.mobv_zadanie.notifications.NotificationPreferences
import com.example.mobv_zadanie.ui.main.MainTab
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.mobv_zadanie.data.local.ProfileSettingsDataSource
import com.example.mobv_zadanie.data.remote.NetworkModule
import com.example.mobv_zadanie.data.remote.TriviaRemoteDataSource
import com.example.mobv_zadanie.data.repository.ProfileRepositoryImpl
import com.example.mobv_zadanie.data.repository.TriviaRepositoryImpl
import com.example.mobv_zadanie.domain.repository.ProfileRepository
import com.example.mobv_zadanie.domain.repository.TriviaRepository
import com.example.mobv_zadanie.ui.app.AppRoot
import com.example.mobv_zadanie.ui.quiz.QuizRoute
import com.example.mobv_zadanie.ui.history.HistoryRoute
import com.example.mobv_zadanie.ui.challenges.ChallengesRoute
import com.example.mobv_zadanie.data.local.history.QuizDatabase
import com.example.mobv_zadanie.data.repository.HistoryRepositoryImpl
import com.example.mobv_zadanie.domain.repository.HistoryRepository
import com.example.mobv_zadanie.ui.theme.Mobv_zadanieTheme

class MainActivity : ComponentActivity() {
    private val notifications by lazy { AppNotifications(applicationContext) }
    private var requestedTab by mutableStateOf<MainTab?>(null)
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> DailyChallengeScheduler.scheduleNext(applicationContext) }

    private val profileRepository: ProfileRepository by lazy {
        val dataSource = ProfileSettingsDataSource(applicationContext)
        ProfileRepositoryImpl(dataSource)
    }

    private val triviaRepository: TriviaRepository by lazy {
        val remoteDataSource = TriviaRemoteDataSource(NetworkModule.api)
        TriviaRepositoryImpl(remoteDataSource)
    }

    private val historyRepository: HistoryRepository by lazy {
        HistoryRepositoryImpl(QuizDatabase.getInstance(applicationContext).historyDao())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestedTab = savedInstanceState?.getString("pending_notification_tab")
            ?.let { name -> MainTab.entries.firstOrNull { it.name == name } }
            ?: tabFromIntent(intent)
        notifications.createChannels()
        if (savedInstanceState == null) requestNotificationPermissionOnce()
        setContent {
            Mobv_zadanieTheme {
                AppRoot(
                    repository = profileRepository,
                    lobbyContent = { QuizRoute(repository = triviaRepository, historyRepository = historyRepository, notifications = notifications) },
                    historyContent = { HistoryRoute(repository = historyRepository) },
                    challengesContent = { ChallengesRoute(repository = historyRepository) },
                    requestedTab = requestedTab,
                    onTabRequestConsumed = { requestedTab = null }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        DailyChallengeScheduler.scheduleNext(applicationContext)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        requestedTab = tabFromIntent(intent)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("pending_notification_tab", requestedTab?.name)
        super.onSaveInstanceState(outState)
    }

    private fun tabFromIntent(intent: Intent): MainTab? {
        val target = intent.getStringExtra(AppNotifications.OPEN_TAB_EXTRA)
        intent.removeExtra(AppNotifications.OPEN_TAB_EXTRA)
        return if (target == AppNotifications.CHALLENGES_TAB) MainTab.CHALLENGES else null
    }

    private fun requestNotificationPermissionOnce() {
        if (notifications.hasPermission()) return
        lifecycleScope.launch {
            try {
                val preferences = NotificationPreferences(applicationContext)
                if (!preferences.permissionRequested()) {
                    preferences.markPermissionRequested()
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            } catch (e: CancellationException) { throw e
            } catch (_: Exception) {
                // Notification preferences must not block opening the app.
            }
        }
    }
}
