package com.example.mobv_zadanie.domain.repository

import com.example.mobv_zadanie.domain.model.QuizCategory

interface TriviaRepository {
    suspend fun getCategories(): List<QuizCategory>
}