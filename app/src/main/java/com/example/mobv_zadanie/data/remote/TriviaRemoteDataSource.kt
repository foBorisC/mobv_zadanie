package com.example.mobv_zadanie.data.remote

import android.os.SystemClock
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class TriviaRemoteDataSource(private val api: TriviaApi) {
    suspend fun getCategories(): CategoriesResponseDto = request { api.getCategories() }

    suspend fun getQuestions(
        amount: Int, categoryId: Int?, difficulty: String?, type: String,
        token: String? = null
    ): QuestionsResponseDto = request {
        api.getQuestions(amount, categoryId, difficulty, type, token)
    }

    suspend fun createSessionToken(): SessionTokenDto = request { api.createSessionToken() }

    private suspend fun <T> request(block: suspend () -> T): T = requestMutex.withLock {
        val waitMillis = nextRequestAt - SystemClock.elapsedRealtime()
        if (waitMillis > 0) delay(waitMillis)
        try {
            block()
        } finally {
            nextRequestAt = SystemClock.elapsedRealtime() + 5_100L
        }
    }

    private companion object {
        val requestMutex = Mutex()
        var nextRequestAt = 0L
    }
}
