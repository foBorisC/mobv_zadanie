package com.example.mobv_zadanie.data.remote

class TriviaRemoteDataSource(private val api: TriviaApi) {
    suspend fun getCategories(): CategoriesResponseDto {
        return api.getCategories()
    }
}