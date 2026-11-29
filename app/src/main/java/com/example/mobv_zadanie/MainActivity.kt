package com.example.mobv_zadanie

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.mobv_zadanie.data.local.ProfileSettingsDataSource
import com.example.mobv_zadanie.data.repository.ProfileRepositoryImpl
import com.example.mobv_zadanie.domain.repository.ProfileRepository
import com.example.mobv_zadanie.ui.app.AppRoot
import com.example.mobv_zadanie.ui.theme.Mobv_zadanieTheme
import com.example.mobv_zadanie.ui.lobby.QuizLobbyScreen

class MainActivity : ComponentActivity() {
    private val profileRepository: ProfileRepository by lazy {
        val dataSource = ProfileSettingsDataSource(applicationContext)
        ProfileRepositoryImpl(dataSource)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Mobv_zadanieTheme {
                AppRoot(
                    repository = profileRepository,
                    lobbyContent = { QuizLobbyScreen() }
                )
            }
        }
    }
}
