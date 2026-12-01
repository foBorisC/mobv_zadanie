package com.example.mobv_zadanie.data.remote

import com.google.gson.annotations.SerializedName

data class QuestionsResponseDto(
    @SerializedName("response_code") val responseCode: Int?,
    val results: List<QuestionDto>?
)
