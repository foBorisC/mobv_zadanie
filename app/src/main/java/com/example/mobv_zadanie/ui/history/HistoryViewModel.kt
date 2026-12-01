package com.example.mobv_zadanie.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobv_zadanie.domain.model.HistorySort
import com.example.mobv_zadanie.domain.repository.HistoryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class HistoryViewModel(private val repository: HistoryRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState = _uiState.asStateFlow()
    private var gamesJob: Job? = null
    private var categoriesJob: Job? = null
    private var detailJob: Job? = null

    init { observeCategories(); observeGames() }

    private fun observeCategories() {
        categoriesJob?.cancel()
        categoriesJob = viewModelScope.launch {
            try {
                repository.observeCategories().collect {
                    _uiState.value = _uiState.value.copy(categories = it)
                }
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Kategórie histórie sa nepodarilo načítať.")
            }
        }
    }

    private fun observeGames() {
        gamesJob?.cancel()
        val filter = _uiState.value
        _uiState.value = filter.copy(isLoading = true, error = null)
        gamesJob = viewModelScope.launch {
            try {
                repository.observeGames(filter.selectedCategory, filter.sort).collect {
                    _uiState.value = _uiState.value.copy(games = it, isLoading = false)
                }
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = "Históriu sa nepodarilo načítať.")
            }
        }
    }

    fun selectCategory(category: String?) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        observeGames()
    }
    fun selectSort(sort: HistorySort) {
        _uiState.value = _uiState.value.copy(sort = sort)
        observeGames()
    }
    fun openDetail(id: String) {
        detailJob?.cancel()
        _uiState.value = _uiState.value.copy(selectedId = id, detailLoading = true, detail = null, detailError = null)
        detailJob = viewModelScope.launch {
            try {
                repository.observeResult(id).collect {
                    _uiState.value = _uiState.value.copy(detail = it, detailLoading = false,
                        detailError = if (it == null) "Záznam sa nenašiel." else null)
                }
            } catch (e: CancellationException) { throw e
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(detailLoading = false, detailError = "Detail sa nepodarilo načítať.")
            }
        }
    }
    fun closeDetail() {
        detailJob?.cancel()
        _uiState.value = _uiState.value.copy(selectedId = null, detail = null, detailError = null)
    }
    fun retry() {
        val id = _uiState.value.selectedId
        if (id != null) openDetail(id) else { observeCategories(); observeGames() }
    }
}
