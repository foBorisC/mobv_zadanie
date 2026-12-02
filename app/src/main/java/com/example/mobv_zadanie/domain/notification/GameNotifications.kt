package com.example.mobv_zadanie.domain.notification

import com.example.mobv_zadanie.domain.model.QuizResult

interface GameNotifications {
    fun onResultSaved(result: QuizResult, newMarathonRecord: Boolean)
}
