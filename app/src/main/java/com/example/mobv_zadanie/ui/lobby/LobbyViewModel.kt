package com.example.mobv_zadanie.ui.lobby


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobv_zadanie.domain.model.Difficulty
import com.example.mobv_zadanie.domain.model.GameMode
import com.example.mobv_zadanie.domain.model.QuestionType
import com.example.mobv_zadanie.domain.repository.TriviaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import retrofit2.HttpException

class LobbyViewModel(private val triviaRepository: TriviaRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(LobbyUiState())
    private var loadJob: Job? = null

    val uiState: StateFlow<LobbyUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
    }

    fun loadCategories() {

        if (loadJob?.isActive == true) {
            return
        }

        _uiState.update { currentState ->
            currentState.copy(isLoading = true, errorMessage = null)
        }

        loadJob = viewModelScope.launch {
            try {
                val categories = triviaRepository.getCategories()
                _uiState.update { currentState ->
                    currentState.copy(
                        categories = categories,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            } catch (e: IOException) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = "Kategórie sa nepodarilo načítať. Skontroluj pripojenie."
                    )
                }
            } catch (e: HttpException) {
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        errorMessage = "Server momentálne nedokáže načítať kategórie."
                    )
                }
            }
        }
    }

    fun onCategorySelected(categoryId: Int?) {
        _uiState.update { currentState ->
            currentState.copy(selectedCategoryid = categoryId)
        }
    }

    fun onDifficultySelected(difficulty: Difficulty) {
        _uiState.update { currentState ->
            currentState.copy(selectedDifficulty = difficulty)
        }
    }

    fun onGameModeSelected(gameMode: GameMode) {
        _uiState.update { currentState ->
            currentState.copy(selectedGameMode = gameMode)
        }
    }

    fun onQuestionTypeSelected(questionType: QuestionType) {
        _uiState.update { currentState ->
            currentState.copy(selectedQuestionType = questionType)
        }
    }
}