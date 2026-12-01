package com.example.mobv_zadanie

import android.os.Bundle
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
import com.example.mobv_zadanie.data.local.history.QuizDatabase
import com.example.mobv_zadanie.data.repository.HistoryRepositoryImpl
import com.example.mobv_zadanie.domain.repository.HistoryRepository
import com.example.mobv_zadanie.ui.theme.Mobv_zadanieTheme

class MainActivity : ComponentActivity() {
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
        setContent {
            Mobv_zadanieTheme {
                AppRoot(
                    repository = profileRepository,
                    lobbyContent = { QuizRoute(repository = triviaRepository, historyRepository = historyRepository) },
                    historyContent = { HistoryRoute(repository = historyRepository) }
                )
            }
        }
    }
}
