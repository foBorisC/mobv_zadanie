package com.example.mobv_zadanie.data.local.history

import androidx.room.Embedded
import androidx.room.Relation

data class QuizSessionWithAnswers(
    @Embedded val session: QuizSessionEntity,
    @Relation(parentColumn = "id", entityColumn = "sessionId")
    val answers: List<QuizAnswerEntity>
)
