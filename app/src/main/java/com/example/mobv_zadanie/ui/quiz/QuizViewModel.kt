package com.example.mobv_zadanie.ui.quiz

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobv_zadanie.domain.model.*
import com.example.mobv_zadanie.domain.repository.TriviaRepository
import com.example.mobv_zadanie.domain.repository.HistoryRepository
import com.example.mobv_zadanie.domain.notification.GameNotifications
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class QuizViewModel(
    private val repository: TriviaRepository,
    private val historyRepository: HistoryRepository,
    private val notifications: GameNotifications
) : ViewModel() {
    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState = _uiState.asStateFlow()
    private var saveJob: Job? = null
    private var loadJob: Job? = null
    private var batchJob: Job? = null
    private var timerJob: Job? = null
    private var questionStartedAt = 0L
    private var startedAtEpochMillis = 0L
    private var sessionToken: String? = null

    fun start(config: QuizConfig) {
        if (_uiState.value.phase !in listOf(QuizPhase.LOBBY, QuizPhase.ERROR)) return
        cancelJobs()
        startedAtEpochMillis = 0L
        sessionToken = null
        _uiState.value = QuizUiState(phase = QuizPhase.LOADING, config = config)
        loadJob = viewModelScope.launch {
            try {
                val questions = if (config.gameMode == GameMode.MARATHON) {
                    val token = repository.createSessionToken()
                    sessionToken = token
                    repository.getMarathonBatch(config, token)
                } else repository.getClassicQuestions(config)
                _uiState.value = QuizUiState(
                    phase = QuizPhase.PLAYING, config = config, questions = questions
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(phase = QuizPhase.ERROR, errorMessage = errorMessage(e))
            }
        }
    }

    private fun errorMessage(e: Exception): String = when (e) {
        is MarathonUnavailableException -> e.message ?: "Ďalšie otázky už nie sú dostupné."
        is TriviaException -> e.message ?: "Otázky sa nepodarilo načítať."
        is IOException -> "Otázky sa nepodarilo načítať. Skontroluj pripojenie a skús znova."
        is HttpException -> "Server je nedostupný (HTTP ${e.code()}). Skús znova neskôr."
        is com.google.gson.JsonParseException -> "Server vrátil nečitateľné údaje."
        else -> "Otázky sa nepodarilo spracovať. Skús znova neskôr."
    }

    private fun prefetch(force: Boolean = false) {
        val state = _uiState.value
        val config = state.config ?: return
        val token = sessionToken ?: return
        if (config.gameMode != GameMode.MARATHON ||
            state.phase !in listOf(QuizPhase.PLAYING, QuizPhase.WAITING) ||
            batchJob?.isActive == true || state.marathonEndReason != null ||
            (!force && state.batchError != null)) return
        val remaining = state.questions.size - state.questionIndex - 1
        if (!force && remaining > PREFETCH_THRESHOLD) return
        _uiState.value = state.copy(isPrefetching = true, batchError = null)
        batchJob = viewModelScope.launch {
            try {
                val batch = repository.getMarathonBatch(config, token)
                val latest = _uiState.value
                _uiState.value = latest.copy(
                    questions = latest.questions + batch, isPrefetching = false,
                    phase = if (latest.phase == QuizPhase.WAITING) QuizPhase.PLAYING else latest.phase
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: MarathonUnavailableException) {
                val latest = _uiState.value.copy(isPrefetching = false, marathonEndReason = errorMessage(e))
                _uiState.value = latest
                if (latest.phase == QuizPhase.WAITING) finish(latest, latest.marathonEndReason)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isPrefetching = false, batchError = errorMessage(e))
            }
        }
    }

    fun retryBatch() { prefetch(force = true) }

    fun onQuestionDisplayed(questionId: String) {
        val state = _uiState.value
        if (state.phase != QuizPhase.PLAYING || state.currentQuestion?.id != questionId ||
            state.questionStarted || state.currentAnswer != null) return
        questionStartedAt = SystemClock.elapsedRealtime()
        if (startedAtEpochMillis == 0L) startedAtEpochMillis = System.currentTimeMillis()
        _uiState.value = state.copy(questionStarted = true)
        timerJob = viewModelScope.launch {
            while (true) {
                val remaining = (QUESTION_LIMIT_MS - (SystemClock.elapsedRealtime() - questionStartedAt))
                    .coerceAtLeast(0L)
                if (remaining == 0L) {
                    answer(questionId, null)
                    break
                }
                _uiState.value = _uiState.value.copy(remainingSeconds = ((remaining + 999) / 1000).toInt())
                delay(100)
            }
        }
        prefetch()
    }

    fun answer(questionId: String, optionId: String?) {
        val state = _uiState.value
        val question = state.currentQuestion ?: return
        if (state.phase != QuizPhase.PLAYING || question.id != questionId ||
            !state.questionStarted || state.currentAnswer != null) return
        if (optionId != null && question.options.none { it.id == optionId }) return
        val elapsed = SystemClock.elapsedRealtime() - questionStartedAt
        val selected = if (elapsed >= QUESTION_LIMIT_MS) null else optionId
        timerJob?.cancel()
        val answer = QuizAnswer(question, selected, elapsed.coerceIn(0L, QUESTION_LIMIT_MS))
        val updated = state.copy(answers = state.answers + answer,
            remainingSeconds = if (selected == null) 0 else state.remainingSeconds)
        if (state.config?.gameMode == GameMode.MARATHON && !answer.isCorrect) {
            finish(updated)
        } else {
            _uiState.value = updated
        }
    }

    fun nextQuestion() {
        val state = _uiState.value
        if (state.phase != QuizPhase.PLAYING || state.currentAnswer == null) return
        if (state.config?.gameMode == GameMode.CLASSIC && state.questionIndex == state.questions.lastIndex) {
            finish(state)
            return
        }
        if (state.questionIndex == state.questions.lastIndex && state.marathonEndReason != null) {
            finish(state, state.marathonEndReason)
            return
        }
        val waiting = state.questionIndex == state.questions.lastIndex
        _uiState.value = state.copy(
            phase = if (waiting) QuizPhase.WAITING else QuizPhase.PLAYING,
            questionIndex = state.questionIndex + 1, remainingSeconds = 15, questionStarted = false
        )
        prefetch()
    }

    private fun finish(state: QuizUiState, note: String? = null) {
        val config = state.config ?: return
        timerJob?.cancel()
        batchJob?.cancel()
        _uiState.value = state.copy(
            phase = QuizPhase.RESULTS, isPrefetching = false,
            result = QuizResult(config, startedAtEpochMillis,
                state.answers.sumOf { it.responseTimeMillis }, state.answers, note)
        )
        saveResult()
    }

    fun saveResult() {
        val state = _uiState.value
        val result = state.result ?: return
        if (state.phase != QuizPhase.RESULTS || state.resultSaved || saveJob?.isActive == true) return
        _uiState.value = state.copy(isSavingResult = true, saveError = null)
        saveJob = viewModelScope.launch {
            try {
                val outcome = historyRepository.saveResult(result)
                if (_uiState.value.result?.id == result.id) {
                    _uiState.value = _uiState.value.copy(isSavingResult = false, resultSaved = true,
                        newMarathonRecord = outcome.newMarathonRecord)
                }
                // Posting a notification must not turn a successful database save into a save error.
                runCatching { notifications.onResultSaved(result, outcome.newMarathonRecord) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (_uiState.value.result?.id == result.id) {
                    _uiState.value = _uiState.value.copy(isSavingResult = false,
                        saveError = "Výsledok sa nepodarilo uložiť. Skús znova. Pri odchode sa neuložený výsledok stratí.")
                }
            }
        }
    }

    fun finishInterrupted() {
        val state = _uiState.value
        if (state.phase == QuizPhase.WAITING) {
            finish(state, "Maratón bol prerušený pri čakaní na ďalšie otázky. Skóre je priebežné.")
        }
    }

    private fun cancelJobs() {
        loadJob?.cancel()
        timerJob?.cancel()
        batchJob?.cancel()
    }

    fun returnToLobby() {
        if (_uiState.value.isSavingResult) return
        cancelJobs()
        sessionToken = null
        _uiState.value = QuizUiState()
    }

    private companion object {
        const val QUESTION_LIMIT_MS = 15_000L
        const val PREFETCH_THRESHOLD = 15
    }
}
