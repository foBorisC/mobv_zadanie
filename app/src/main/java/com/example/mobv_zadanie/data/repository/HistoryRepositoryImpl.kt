package com.example.mobv_zadanie.data.repository

import com.example.mobv_zadanie.data.local.history.*
import com.example.mobv_zadanie.domain.model.*
import com.example.mobv_zadanie.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HistoryRepositoryImpl(private val dao: QuizHistoryDao) : HistoryRepository {
    override suspend fun saveResult(result: QuizResult): HistorySaveResult {
        require(result.answers.isNotEmpty())
        val config = result.config
        val session = QuizSessionEntity(
            id = result.id, startedAtEpochMillis = result.startedAtEpochMillis,
            categoryId = config.categoryId,
            categoryName = if (config.categoryId == null) "Ľubovoľná kategória" else result.answers.first().question.category,
            difficulty = config.difficulty, questionType = config.questionType, gameMode = config.gameMode,
            durationMillis = result.durationMillis, questionCount = result.answers.size,
            correctCount = result.correctCount, incorrectCount = result.incorrectCount,
            completionNote = result.completionNote, finishedAtEpochMillis = result.finishedAtEpochMillis
        )
        val answers = result.answers.mapIndexed { position, answer ->
            val q = answer.question
            QuizAnswerEntity(result.id, position, q.id, q.text, q.category, q.difficulty,
                q.questionType, q.options, q.correctOptionId, answer.selectedOptionId, answer.responseTimeMillis)
        }
        return HistorySaveResult(newMarathonRecord = dao.saveGame(session, answers))
    }

    override fun observeGames(category: String?, sort: HistorySort): Flow<List<QuizHistoryEntry>> =
        dao.observeGames(category, sort.name).map { sessions -> sessions.map { s ->
            QuizHistoryEntry(s.id, s.startedAtEpochMillis, s.categoryName, s.gameMode, s.difficulty,
                s.questionCount, s.correctCount, s.incorrectCount, s.durationMillis, s.completionNote)
        } }

    override fun observeCategories(): Flow<List<String>> = dao.observeCategories()

    override fun observeMarathonBest(): Flow<Int> = dao.observeMarathonBest()

    override fun observeQualifyingCompletionTimes(): Flow<List<Long>> = dao.observeQualifyingCompletionTimes()

    override fun observeResult(id: String): Flow<QuizResult?> = dao.observeDetail(id).map { detail ->
        detail?.let {
            val s = it.session
            QuizResult(
                config = QuizConfig(s.categoryId, s.difficulty, s.questionType, s.gameMode),
                startedAtEpochMillis = s.startedAtEpochMillis, durationMillis = s.durationMillis,
                answers = it.answers.sortedBy { a -> a.position }.map { a ->
                    QuizAnswer(QuizQuestion(a.questionId, a.questionText, a.categoryName, a.difficulty,
                        a.questionType, a.options, a.correctOptionId), a.selectedOptionId, a.responseTimeMillis)
                }, completionNote = s.completionNote, id = s.id, finishedAtEpochMillis = s.finishedAtEpochMillis
            )
        }
    }
}
