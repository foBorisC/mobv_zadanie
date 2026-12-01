package com.example.mobv_zadanie.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface TriviaApi {

    @GET("api_category.php")
    suspend fun getCategories(): CategoriesResponseDto

    @GET("api.php")
    suspend fun getQuestions(
        @Query("amount") amount: Int,
        @Query("category") categoryId: Int?,
        @Query("difficulty") difficulty: String?,
        @Query("type") type: String,
        @Query("token") token: String? = null
    ): QuestionsResponseDto

    @GET("api_token.php")
    suspend fun createSessionToken(@Query("command") command: String = "request"): SessionTokenDto
}
