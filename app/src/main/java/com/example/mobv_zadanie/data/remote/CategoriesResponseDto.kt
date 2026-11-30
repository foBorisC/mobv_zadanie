package com.example.mobv_zadanie.data.remote

import com.google.gson.annotations.SerializedName

data class CategoriesResponseDto(
    @SerializedName("trivia_categories")
    val categories: List<CategoryDto>
)