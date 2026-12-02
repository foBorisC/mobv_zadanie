package com.example.mobv_zadanie.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.example.mobv_zadanie.R
import com.example.mobv_zadanie.domain.repository.ProfileRepository
import com.example.mobv_zadanie.ui.settings.SettingsScreen

@Composable
fun MainScreen(
    repository: ProfileRepository,
    lobbyContent: @Composable () -> Unit,
    historyContent: @Composable () -> Unit,
    challengesContent: @Composable () -> Unit,
    requestedTab: MainTab? = null,
    onTabRequestConsumed: () -> Unit = {}
) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.QUIZ) }
    val stateHolder = rememberSaveableStateHolder()

    LaunchedEffect(requestedTab) {
        requestedTab?.let {
            selectedTab = it
            onTabRequestConsumed()
        }
    }

    BackHandler(enabled = selectedTab != MainTab.QUIZ) {
        selectedTab = MainTab.QUIZ
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                MainTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {
                            Icon(
                                painter = painterResource(
                                    when (tab) {
                                        MainTab.QUIZ -> R.drawable.ic_quiz
                                        MainTab.SETTINGS -> R.drawable.ic_settings
                                        MainTab.HISTORY -> R.drawable.ic_history
                                        MainTab.CHALLENGES -> R.drawable.ic_challenges
                                    }
                                ),
                                contentDescription = null
                            )
                        },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            stateHolder.SaveableStateProvider(selectedTab.name) {
                when (selectedTab) {
                    MainTab.QUIZ -> lobbyContent()
                    MainTab.HISTORY -> historyContent()
                    MainTab.CHALLENGES -> challengesContent()
                    MainTab.SETTINGS -> SettingsScreen(repository = repository)
                }
            }
        }
    }
}
