package com.example.mobv_zadanie.domain.repository

import com.example.mobv_zadanie.domain.model.*
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    suspend fun saveResult(result: QuizResult): HistorySaveResult
    fun observeGames(category: String?, sort: HistorySort): Flow<List<QuizHistoryEntry>>
    fun observeCategories(): Flow<List<String>>
    fun observeMarathonBest(): Flow<Int>
    fun observeQualifyingCompletionTimes(): Flow<List<Long>>
    fun observeResult(id: String): Flow<QuizResult?>
}
