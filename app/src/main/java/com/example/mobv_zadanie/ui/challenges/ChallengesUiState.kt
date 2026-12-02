package com.example.mobv_zadanie.ui.challenges

import com.example.mobv_zadanie.domain.model.StreakProgress

data class ChallengesUiState(
    val isLoading: Boolean = true,
    val progress: StreakProgress? = null,
    val error: String? = null,
    val marathonBest: Int? = null,
    val marathonError: String? = null
)
