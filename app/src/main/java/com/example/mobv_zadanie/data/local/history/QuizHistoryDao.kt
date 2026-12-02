package com.example.mobv_zadanie.data.local.history

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import com.example.mobv_zadanie.domain.model.GameMode

@Dao
abstract class QuizHistoryDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertSession(session: QuizSessionEntity): Long

    @Insert
    abstract suspend fun insertAnswers(answers: List<QuizAnswerEntity>)

    @Transaction
    open suspend fun saveGame(session: QuizSessionEntity, answers: List<QuizAnswerEntity>): Boolean {
        val eligible = session.gameMode == GameMode.MARATHON && session.completionNote == null
        val previousBest = if (eligible) getMarathonBest() else 0
        if (insertSession(session) == -1L) return false
        insertAnswers(answers)
        return eligible && session.correctCount > previousBest
    }

    @Query("SELECT COALESCE(MAX(correctCount), 0) FROM quiz_sessions WHERE gameMode = 'MARATHON' AND completionNote IS NULL")
    abstract suspend fun getMarathonBest(): Int

    @Query("SELECT COALESCE(MAX(correctCount), 0) FROM quiz_sessions WHERE gameMode = 'MARATHON' AND completionNote IS NULL")
    abstract fun observeMarathonBest(): Flow<Int>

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

    @Query("""
        SELECT CASE WHEN finishedAtEpochMillis > 0 THEN finishedAtEpochMillis
                    ELSE startedAtEpochMillis END
        FROM quiz_sessions
        WHERE questionCount > 0 AND correctCount * 100 >= questionCount * 80
          AND completionNote IS NULL
          AND ((gameMode = 'CLASSIC' AND questionCount = 10) OR gameMode = 'MARATHON')
    """)
    abstract fun observeQualifyingCompletionTimes(): Flow<List<Long>>

    @Transaction
    @Query("SELECT * FROM quiz_sessions WHERE id = :id")
    abstract fun observeDetail(id: String): Flow<QuizSessionWithAnswers?>
}
