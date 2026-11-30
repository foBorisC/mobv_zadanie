package com.example.mobv_zadanie.data.remote

import retrofit2.http.GET

interface TriviaApi {

    @GET("api_category.php")
    suspend fun getCategories(): CategoriesResponseDto
}