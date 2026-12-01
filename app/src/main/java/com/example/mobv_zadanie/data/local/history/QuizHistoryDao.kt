package com.example.mobv_zadanie.data.local.history

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
abstract class QuizHistoryDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertSession(session: QuizSessionEntity): Long

    @Insert
    abstract suspend fun insertAnswers(answers: List<QuizAnswerEntity>)

    @Transaction
    open suspend fun saveGame(session: QuizSessionEntity, answers: List<QuizAnswerEntity>) {
        if (insertSession(session) != -1L) insertAnswers(answers)
    }

    @Query("""
        SELECT s.* FROM quiz_sessions s
        WHERE :category IS NULL OR EXISTS (
            SELECT 1 FROM quiz_answers a WHERE a.sessionId = s.id AND a.categoryName = :category
        )
        ORDER BY
            CASE WHEN :sort = 'BEST_SCORE' THEN s.correctCount END DESC,
            CASE WHEN :sort = 'FASTEST' THEN s.durationMillis END ASC,
            s.startedAtEpochMillis DESC, s.id ASC
    """)
    abstract fun observeGames(category: String?, sort: String): Flow<List<QuizSessionEntity>>

    @Query("SELECT DISTINCT categoryName FROM quiz_answers ORDER BY categoryName COLLATE NOCASE")
    abstract fun observeCategories(): Flow<List<String>>

    @Transaction
    @Query("SELECT * FROM quiz_sessions WHERE id = :id")
    abstract fun observeDetail(id: String): Flow<QuizSessionWithAnswers?>
}
