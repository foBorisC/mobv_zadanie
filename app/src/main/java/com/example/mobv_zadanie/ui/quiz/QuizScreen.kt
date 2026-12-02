package com.example.mobv_zadanie.ui.quiz

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mobv_zadanie.domain.model.*
import java.util.Locale

@Composable
internal fun QuizPage(content: @Composable ColumnScope.() -> Unit) {
    Scaffold { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

@Composable
fun QuizScreen(
    state: QuizUiState,
    onQuestionDisplayed: (String) -> Unit,
    onAnswer: (String, String) -> Unit,
    onNext: () -> Unit,
    onQuit: () -> Unit,
    onRetryBatch: () -> Unit
) {
    val question = state.currentQuestion ?: return
    val answer = state.currentAnswer
    LaunchedEffect(question.id) {
        // Wait for composition to reach a rendered frame before starting the deadline.
        withFrameNanos { }
        withFrameNanos { }
        onQuestionDisplayed(question.id)
    }
    key(question.id) {
        QuizPage {
            val marathon = state.config?.gameMode == GameMode.MARATHON
            Text(if (marathon) "Maratón • otázka ${state.questionIndex + 1}"
                else "Otázka ${state.questionIndex + 1} z ${state.questions.size}",
                style = MaterialTheme.typography.titleLarge)
            if (marathon) {
                Text("Skóre: ${state.answers.count { it.isCorrect }}")
                if (state.isPrefetching) Text("Ďalšie otázky sa načítavajú na pozadí…")
                state.batchError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = onRetryBatch) { Text("Zopakovať načítanie zásoby") }
                }
                state.marathonEndReason?.let { Text("Po dohraní zásoby: $it") }
            }
            Text("${question.category} • ${question.difficulty.label}")
            Text("Zostáva: ${state.remainingSeconds} s",
                color = if (state.remainingSeconds <= 5) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurface)
            Text(question.text, style = MaterialTheme.typography.headlineSmall)
            question.options.forEach { option ->
                val color = when {
                    answer != null && option.id == question.correctOptionId -> MaterialTheme.colorScheme.primaryContainer
                    answer != null && option.id == answer.selectedOptionId -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                Surface(
                    onClick = { onAnswer(question.id, option.id) },
                    enabled = state.questionStarted && answer == null,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = color
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(option.text)
                        if (answer != null && option.id == question.correctOptionId) Text("Správna odpoveď")
                        if (answer != null && option.id == answer.selectedOptionId) Text("Tvoja odpoveď")
                    }
                }
            }
            if (answer != null) {
                Text(when {
                    answer.selectedOptionId == null -> "Čas vypršal. Otázka sa počíta ako nesprávna."
                    answer.isCorrect -> "Správne!"
                    else -> "Nesprávna odpoveď."
                })
                Text("Čas odpovede: ${seconds(answer.responseTimeMillis)} s")
                Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
                    Text(if (!marathon && state.questionIndex == state.questions.lastIndex) "Zobraziť výsledky" else "Ďalšia otázka")
                }
            }
            TextButton(onClick = onQuit) { Text("Ukončiť kvíz") }
        }
    }
}

@Composable
fun QuizResultScreen(
    result: QuizResult,
    onReturn: () -> Unit,
    isSaving: Boolean = false,
    isSaved: Boolean = false,
    newMarathonRecord: Boolean = false,
    saveError: String? = null,
    onRetrySave: () -> Unit = {}
) {
    val context = LocalContext.current
    Scaffold { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val marathon = result.config.gameMode == GameMode.MARATHON
                    Text(if (marathon) "Výsledok maratónu" else "Výsledok kvízu",
                        style = MaterialTheme.typography.headlineMedium)
                    if (marathon) Text("Skóre: ${result.correctCount}")
                    if (marathon && newMarathonRecord) {
                        Surface(color = MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialTheme.shapes.medium) {
                            Text("Nový osobný rekord! ${result.correctCount} správnych odpovedí.",
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    Text("Správne: ${result.correctCount} / ${result.answers.size}")
                    Text("Nesprávne: ${result.incorrectCount}")
                    result.completionNote?.let { Text(it) }
                    Text("Celkový čas odpovedania: ${seconds(result.durationMillis)} s")
                    Text("Náročnosť: ${result.config.difficulty.label} • ${result.config.questionType.label}")
                    if (isSaving) Text("Ukladám výsledok do histórie…")
                    if (isSaved) Text("Výsledok je uložený v histórii.")
                    saveError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                        Button(onClick = onRetrySave) { Text("Zopakovať uloženie") }
                    }
                    OutlinedButton(onClick = { shareQuizResult(context, result) }) {
                        Text("Zdieľať výsledok")
                    }
                    Button(onClick = onReturn, enabled = !isSaving) { Text("Späť") }
                    Text("Rozbor odpovedí", style = MaterialTheme.typography.titleLarge)
                }
            }
            itemsIndexed(result.answers, key = { _, answer -> answer.question.id }) { index, answer ->
                val question = answer.question
                Surface(
                    modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium,
                    color = if (answer.isCorrect) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.errorContainer
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${index + 1}. ${question.text}")
                        Text("Kategória: ${question.category}")
                        if (answer.selectedOptionId == null) Text("Čas vypršal")
                        question.options.forEach { option ->
                            val correctOption = option.id == question.correctOptionId
                            val selectedOption = option.id == answer.selectedOptionId
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.small,
                                color = when {
                                    correctOption -> MaterialTheme.colorScheme.primaryContainer
                                    selectedOption -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            ) {
                                Column(Modifier.padding(12.dp)) {
                                    Text(option.text)
                                    if (correctOption) Text("Správna odpoveď")
                                    if (selectedOption) Text("Tvoja odpoveď")
                                }
                            }
                        }
                        Text("Čas: ${seconds(answer.responseTimeMillis)} s")
                    }
                }
            }
        }
    }
}

private fun seconds(millis: Long): String = String.format(Locale.getDefault(), "%.1f", millis / 1000.0)
