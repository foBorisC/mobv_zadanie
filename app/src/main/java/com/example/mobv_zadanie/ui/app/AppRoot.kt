package com.example.mobv_zadanie.ui.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobv_zadanie.domain.repository.ProfileRepository
import com.example.mobv_zadanie.ui.main.MainScreen
import com.example.mobv_zadanie.ui.main.MainTab
import com.example.mobv_zadanie.ui.profile.ProfileRoute

@Composable
fun AppRoot(
    repository: ProfileRepository,
    lobbyContent: @Composable () -> Unit,
    historyContent: @Composable () -> Unit,
    challengesContent: @Composable () -> Unit,
    requestedTab: MainTab? = null,
    onTabRequestConsumed: () -> Unit = {}
) {
    val factory = remember(repository) {
        createAppViewModelFactory(repository)
    }

    val appViewModel: AppViewModel = viewModel(factory = factory)
    val uiState by appViewModel.uiState.collectAsStateWithLifecycle()

    when (uiState) {
        AppUiState.Loading -> {
            Scaffold { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    Text("Načítavam profil…")
                }
            }
        }

        AppUiState.Onboarding -> {
            ProfileRoute(repository = repository)
        }

        AppUiState.Ready -> {
            MainScreen(
                repository = repository,
                lobbyContent = lobbyContent,
                historyContent = historyContent,
                challengesContent = challengesContent,
                requestedTab = requestedTab,
                onTabRequestConsumed = onTabRequestConsumed
            )
        }

        AppUiState.Error -> {
            Scaffold { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    Text("Profil sa nepodarilo načítať.")
                }
            }
        }
    }
}
