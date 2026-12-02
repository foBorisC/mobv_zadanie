package com.example.mobv_zadanie.data.local.history

import androidx.room.Entity
import androidx.room.ColumnInfo
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.mobv_zadanie.domain.model.*

@Entity(tableName = "quiz_sessions", indices = [Index("startedAtEpochMillis"), Index("correctCount"), Index("durationMillis")])
data class QuizSessionEntity(
    @PrimaryKey val id: String,
    val startedAtEpochMillis: Long,
    val categoryId: Int?,
    val categoryName: String,
    val difficulty: Difficulty,
    val questionType: QuestionType,
    val gameMode: GameMode,
    val durationMillis: Long,
    val questionCount: Int,
    val correctCount: Int,
    val incorrectCount: Int,
    val completionNote: String?,
    @ColumnInfo(defaultValue = "0") val finishedAtEpochMillis: Long = 0L
)
