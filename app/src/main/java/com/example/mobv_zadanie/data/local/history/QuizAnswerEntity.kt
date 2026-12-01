package com.example.mobv_zadanie.data.local.history

import androidx.room.*
import com.example.mobv_zadanie.domain.model.*

@Entity(
    tableName = "quiz_answers",
    primaryKeys = ["sessionId", "position"],
    foreignKeys = [ForeignKey(
        entity = QuizSessionEntity::class, parentColumns = ["id"],
        childColumns = ["sessionId"], onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("sessionId"), Index("categoryName")]
)
data class QuizAnswerEntity(
    val sessionId: String,
    val position: Int,
    val questionId: String,
    val questionText: String,
    val categoryName: String,
    val difficulty: Difficulty,
    val questionType: QuestionType,
    val options: List<AnswerOption>,
    val correctOptionId: String,
    val selectedOptionId: String?,
    val responseTimeMillis: Long
)
