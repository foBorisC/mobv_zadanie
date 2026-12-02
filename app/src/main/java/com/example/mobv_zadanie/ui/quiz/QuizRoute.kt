package com.example.mobv_zadanie.ui.quiz

import androidx.activity.compose.BackHandler
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobv_zadanie.domain.repository.TriviaRepository
import com.example.mobv_zadanie.domain.repository.HistoryRepository
import com.example.mobv_zadanie.domain.notification.GameNotifications
import com.example.mobv_zadanie.ui.lobby.LobbyRoute
import com.example.mobv_zadanie.domain.model.GameMode

@Composable
fun QuizRoute(repository: TriviaRepository, historyRepository: HistoryRepository, notifications: GameNotifications) {
    val factory = remember(repository, historyRepository, notifications) {
        createQuizViewModelFactory(repository, historyRepository, notifications)
    }
    val quizViewModel: QuizViewModel = viewModel(factory = factory)
    val state by quizViewModel.uiState.collectAsStateWithLifecycle()
    var showQuitDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.phase) {
        if (state.phase !in listOf(QuizPhase.PLAYING, QuizPhase.WAITING)) {
            showQuitDialog = false
        }
    }

    BackHandler(enabled = state.phase != QuizPhase.LOBBY) {
        if (state.phase in listOf(QuizPhase.PLAYING, QuizPhase.WAITING)) showQuitDialog = true
        else quizViewModel.returnToLobby()
    }

    when (state.phase) {
        QuizPhase.LOBBY -> LobbyRoute(repository, onStartQuiz = quizViewModel::start)
        QuizPhase.LOADING -> QuizPage {
            CircularProgressIndicator()
            Text(if (state.config?.gameMode == GameMode.MARATHON)
                "Pripravujem reláciu a prvých 50 otázok… Môže to chvíľu trvať."
                else "Načítavam 10 otázok… API môže vyžadovať krátke čakanie.")
            TextButton(onClick = quizViewModel::returnToLobby) { Text("Zrušiť") }
        }
        QuizPhase.ERROR -> QuizPage {
            Text(state.errorMessage ?: "Otázky sa nepodarilo načítať.")
            Button(onClick = { state.config?.let(quizViewModel::start) }) { Text("Skúsiť znova") }
            TextButton(onClick = quizViewModel::returnToLobby) { Text("Zmeniť nastavenia") }
        }
        QuizPhase.PLAYING -> QuizScreen(
            state = state, onQuestionDisplayed = quizViewModel::onQuestionDisplayed,
            onAnswer = quizViewModel::answer, onNext = quizViewModel::nextQuestion,
            onQuit = { showQuitDialog = true }, onRetryBatch = quizViewModel::retryBatch
        )
        QuizPhase.WAITING -> QuizPage {
            Text("Čakám na ďalšiu dávku otázok", style = MaterialTheme.typography.titleLarge)
            Text("Dosiahnuté skóre: ${state.answers.count { it.isCorrect }}")
            Text("Počas čakania sa čas otázky nepočíta.")
            if (state.isPrefetching) {
                CircularProgressIndicator()
            } else {
                Text(state.batchError ?: "Ďalšie otázky sa zatiaľ nepodarilo načítať.")
                Button(onClick = quizViewModel::retryBatch) { Text("Skúsiť znova") }
            }
            TextButton(onClick = quizViewModel::finishInterrupted) {
                Text("Ukončiť s priebežným skóre")
            }
        }
        QuizPhase.RESULTS -> state.result?.let {
            QuizResultScreen(it, onReturn = quizViewModel::returnToLobby,
                isSaving = state.isSavingResult, isSaved = state.resultSaved,
                newMarathonRecord = state.newMarathonRecord,
                saveError = state.saveError, onRetrySave = quizViewModel::saveResult)
        }
    }
    if (showQuitDialog && state.phase in listOf(QuizPhase.PLAYING, QuizPhase.WAITING)) {
        AlertDialog(
            onDismissRequest = { showQuitDialog = false },
            title = { Text("Ukončiť kvíz?") },
            text = { Text(if (state.phase == QuizPhase.WAITING)
                "Rozpracovaný kvíz sa zahodí. Pre priebežný výsledok zvoľ ukončenie so skóre."
                else "Rozpracovaný kvíz sa neuloží. Čas otázky zatiaľ pokračuje.") },
            confirmButton = {
                TextButton(onClick = {
                    showQuitDialog = false
                    quizViewModel.returnToLobby()
                }) { Text("Ukončiť") }
            },
            dismissButton = {
                TextButton(onClick = { showQuitDialog = false }) { Text("Pokračovať") }
            }
        )
    }
}
