package com.example.mobv_zadanie.ui.settings

import androidx.compose.runtime.Composable
import com.example.mobv_zadanie.domain.repository.ProfileRepository
import com.example.mobv_zadanie.ui.profile.ProfileRoute

@Composable
fun SettingsScreen(repository: ProfileRepository) {
    ProfileRoute(
        repository = repository,
        viewModelKey = "settings-profile"
    )
}
