package com.example.mobv_zadanie.data.remote

import com.google.gson.annotations.SerializedName

data class SessionTokenDto(
    @SerializedName("response_code") val responseCode: Int?,
    val token: String?
)
