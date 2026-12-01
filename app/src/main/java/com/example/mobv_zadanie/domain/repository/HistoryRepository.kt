package com.example.mobv_zadanie.domain.repository

import com.example.mobv_zadanie.domain.model.*
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    suspend fun saveResult(result: QuizResult)
    fun observeGames(category: String?, sort: HistorySort): Flow<List<QuizHistoryEntry>>
    fun observeCategories(): Flow<List<String>>
    fun observeResult(id: String): Flow<QuizResult?>
}
