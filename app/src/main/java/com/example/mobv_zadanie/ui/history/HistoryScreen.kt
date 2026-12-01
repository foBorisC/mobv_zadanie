package com.example.mobv_zadanie.ui.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mobv_zadanie.domain.model.HistorySort
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    state: HistoryUiState,
    onCategory: (String?) -> Unit,
    onSort: (HistorySort) -> Unit,
    onOpen: (String) -> Unit,
    onRetry: () -> Unit
) {
    var categoriesExpanded by remember { mutableStateOf(false) }
    var sortExpanded by remember { mutableStateOf(false) }
    Scaffold { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("História", style = MaterialTheme.typography.headlineMedium)
                    Box {
                        OutlinedButton(onClick = { categoriesExpanded = true }) {
                            Text("Kategória: ${state.selectedCategory ?: "Všetky"}")
                        }
                        DropdownMenu(expanded = categoriesExpanded, onDismissRequest = { categoriesExpanded = false }) {
                            DropdownMenuItem(text = { Text("Všetky kategórie") }, onClick = {
                                onCategory(null); categoriesExpanded = false
                            })
                            state.categories.forEach { category ->
                                DropdownMenuItem(text = { Text(category) }, onClick = {
                                    onCategory(category); categoriesExpanded = false
                                })
                            }
                        }
                    }
                    Box {
                        OutlinedButton(onClick = { sortExpanded = true }) { Text("Radenie: ${state.sort.label}") }
                        DropdownMenu(expanded = sortExpanded, onDismissRequest = { sortExpanded = false }) {
                            HistorySort.entries.forEach { sort ->
                                DropdownMenuItem(text = { Text(sort.label) }, onClick = {
                                    onSort(sort); sortExpanded = false
                                })
                            }
                        }
                    }
                    if (state.isLoading) CircularProgressIndicator()
                    state.error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                        Button(onClick = onRetry) { Text("Skúsiť znova") }
                    }
                    if (!state.isLoading && state.error == null && state.games.isEmpty()) {
                        Text(if (state.selectedCategory == null) "Zatiaľ nemáš uloženú žiadnu hru."
                            else "Tejto kategórii nezodpovedá žiadna hra.")
                    }
                }
            }
            items(state.games, key = { it.id }) { game ->
                Surface(
                    onClick = { onOpen(game.id) }, modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(game.gameMode.label, style = MaterialTheme.typography.titleMedium)
                        Text(DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                            .format(Date(game.startedAtEpochMillis)))
                        Text("${game.categoryName} • ${game.difficulty.label}")
                        Text("Správne: ${game.correctCount}/${game.questionCount} • Nesprávne: ${game.incorrectCount}")
                        Text("Čas odpovedania: ${String.format(Locale.getDefault(), "%.1f", game.durationMillis / 1000.0)} s")
                        game.completionNote?.let { Text(it) }
                    }
                }
            }
        }
    }
}
