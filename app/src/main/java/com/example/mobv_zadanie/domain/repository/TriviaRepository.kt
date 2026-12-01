package com.example.mobv_zadanie.domain.repository

import com.example.mobv_zadanie.domain.model.QuizCategory
import com.example.mobv_zadanie.domain.model.QuizConfig
import com.example.mobv_zadanie.domain.model.QuizQuestion

interface TriviaRepository {
    suspend fun getCategories(): List<QuizCategory>
    suspend fun getClassicQuestions(config: QuizConfig): List<QuizQuestion>
    suspend fun createSessionToken(): String
    suspend fun getMarathonBatch(config: QuizConfig, token: String): List<QuizQuestion>
}
