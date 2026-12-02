package com.example.mobv_zadanie.ui.challenges

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobv_zadanie.domain.challenge.StreakCalculator
import com.example.mobv_zadanie.domain.repository.HistoryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

class ChallengesViewModel(private val historyRepository: HistoryRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(ChallengesUiState())
    val uiState = _uiState.asStateFlow()
    private var recordJob: Job? = null
    private var gamesJob: Job? = null
    private var completionTimes: List<Long> = emptyList()
    private var dataLoaded = false

    init {
        reload()
        viewModelScope.launch {
            while (true) {
                delay(30_000L)
                refreshDate()
            }
        }
    }

    fun reload() {
        observeMarathonBest()
        gamesJob?.cancel()
        dataLoaded = false
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        gamesJob = viewModelScope.launch {
            try {
                historyRepository.observeQualifyingCompletionTimes().collect {
                    completionTimes = it
                    dataLoaded = true
                    refreshDate()
                }
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false,
                    error = "Postup výzvy sa nepodarilo načítať.")
            }
        }
    }

    private fun observeMarathonBest() {
        recordJob?.cancel()
        _uiState.value = _uiState.value.copy(marathonError = null)
        recordJob = viewModelScope.launch {
            try {
                historyRepository.observeMarathonBest().collect { best ->
                    _uiState.value = _uiState.value.copy(marathonBest = best, marathonError = null)
                }
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(marathonError = "Maratónsky rekord sa nepodarilo načítať.")
            }
        }
    }

    fun refreshDate() {
        if (!dataLoaded) return
        val zone = ZoneId.systemDefault()
        _uiState.value = _uiState.value.copy(isLoading = false, error = null,
            progress = StreakCalculator.calculate(completionTimes, LocalDate.now(zone), zone))
    }
}
