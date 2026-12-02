package com.example.mobv_zadanie.ui.challenges

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.format.DateTimeFormatter

@Composable
fun ChallengesScreen(state: ChallengesUiState, onRetry: () -> Unit) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Výzvy", style = MaterialTheme.typography.headlineMedium)
            Text("Maratónsky osobný rekord", style = MaterialTheme.typography.titleLarge)
            val marathonBest = state.marathonBest
            val marathonError = state.marathonError
            when {
                marathonError != null -> {
                    Text(marathonError, color = MaterialTheme.colorScheme.error)
                    Button(onClick = onRetry) { Text("Skúsiť znova") }
                }
                marathonBest == null -> CircularProgressIndicator()
                else -> Text("${marathonBest} správnych odpovedí",
                    style = MaterialTheme.typography.headlineSmall)
            }
            Text("Rekord sa počíta z dokončených maratónov. Vyrovnanie rekordu nie je nový rekord.")
            HorizontalDivider()
            Text("7 dní za sebou", style = MaterialTheme.typography.titleLarge)
            Text("Každý deň dokonči aspoň jednu hru s úspešnosťou minimálne 80 %.")
            if (state.isLoading) CircularProgressIndicator()
            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
                Button(onClick = onRetry) { Text("Skúsiť znova") }
            }
            state.progress?.let { progress ->
                Text(
                    "Postup: ${progress.displayedDays}/${progress.targetDays}",
                    style = MaterialTheme.typography.headlineSmall
                )
                LinearProgressIndicator(
                    progress = { progress.displayedDays.toFloat() / progress.targetDays },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1..progress.targetDays).forEach { day ->
                        Surface(
                            modifier = Modifier.weight(1f), shape = MaterialTheme.shapes.small,
                            color = if (day <= progress.displayedDays) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                if (day <= progress.displayedDays) "$day ✓" else "$day",
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }
                Text("Aktuálna séria: ${progress.currentStreak} dní")
                Text("Dnes: ${progress.today.format(DateTimeFormatter.ofPattern("d. M. yyyy"))}")
                Text(
                    if (progress.todayCompleted) "Dnešný deň je splnený."
                    else "Dnes ešte potrebuješ dokončiť hru s úspešnosťou aspoň 80 %."
                )
                if (progress.isComplete) {
                    Text(
                        "Výzva je splnená! Pokračuj v sérii aj ďalší deň.",
                        color = MaterialTheme.colorScheme.primary
                    )
                } else if (!progress.todayCompleted && progress.currentStreak > 0) {
                    Text("Včerajšia séria ostáva zachovaná do konca dnešného dňa.")
                }
            }
        }
    }
}
