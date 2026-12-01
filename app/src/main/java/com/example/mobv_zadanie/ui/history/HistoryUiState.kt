package com.example.mobv_zadanie.ui.history

import com.example.mobv_zadanie.domain.model.*

data class HistoryUiState(
    val games: List<QuizHistoryEntry> = emptyList(),
    val categories: List<String> = emptyList(),
    val selectedCategory: String? = null,
    val sort: HistorySort = HistorySort.NEWEST,
    val isLoading: Boolean = true,
    val error: String? = null,
    val selectedId: String? = null,
    val detail: QuizResult? = null,
    val detailLoading: Boolean = false,
    val detailError: String? = null
)
