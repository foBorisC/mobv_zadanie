package com.example.mobv_zadanie.data.repository

import com.example.mobv_zadanie.data.remote.TriviaRemoteDataSource
import com.example.mobv_zadanie.domain.model.QuizCategory
import com.example.mobv_zadanie.domain.repository.TriviaRepository

class TriviaRepositoryImpl(private val remoteDataSource: TriviaRemoteDataSource) :
    TriviaRepository {
    override suspend fun getCategories(): List<QuizCategory> {
        val response = remoteDataSource.getCategories()
        return response.categories.map { dto -> QuizCategory(id = dto.id, name = dto.name) }
    }
}