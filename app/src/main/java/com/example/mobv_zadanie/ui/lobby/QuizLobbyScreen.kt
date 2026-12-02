package com.example.mobv_zadanie.ui.lobby

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.mobv_zadanie.R
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mobv_zadanie.domain.model.Difficulty
import com.example.mobv_zadanie.domain.model.GameMode
import com.example.mobv_zadanie.domain.model.QuestionType
import com.example.mobv_zadanie.ui.theme.Mobv_zadanieTheme

@Composable
fun QuizLobbyScreen(
    uiState: LobbyUiState,
    onDifficultySelected: (Difficulty) -> Unit,
    onQuestionTypeSelected: (QuestionType) -> Unit,
    onCategorySelected: (Int?) -> Unit,
    onRetryClick: () -> Unit,
    onGameModeSelected: (GameMode) -> Unit,
    onStartClick: () -> Unit
) {

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text("Nastavenie kvízu", style = MaterialTheme.typography.headlineSmall)
            Button(
                onClick = onStartClick,
                enabled = !uiState.isLoading && uiState.errorMessage == null &&
                    uiState.categories.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (uiState.selectedGameMode == GameMode.MARATHON)
                "Spustiť maratón" else "Spustiť kvíz – 10 otázok") }
            Text("Kategória", style = MaterialTheme.typography.titleMedium)
            when {
                uiState.isLoading -> {
                    Text("Načítavam kategórie…")
                }

                uiState.errorMessage != null -> {
                    Text(
                        text = uiState.errorMessage,
                        color = MaterialTheme.colorScheme.error
                    )

                    Button(onClick = onRetryClick) {
                        Text("Skúsiť znova")
                    }
                }

                uiState.categories.isEmpty() -> {
                    Text("Nie sú dostupné žiadne kategórie.")
                }

                else -> {
                    Column(Modifier.selectableGroup()) {
                        LobbyOption(
                            label = "Ľubovoľná kategória",
                            selected = uiState.selectedCategoryid == null,
                            onClick = { onCategorySelected(null) }
                        )

                        uiState.categories.forEach { category ->
                            LobbyOption(
                                label = category.name,
                                selected = uiState.selectedCategoryid == category.id,
                                onClick = { onCategorySelected(category.id) }
                            )
                        }
                    }
                }
            }
            Text("Náročnosť", style = MaterialTheme.typography.titleMedium)
            Column(Modifier.selectableGroup()) {
                Difficulty.entries.forEach { difficulty ->
                    LobbyOption(
                        label = difficulty.label,
                        selected = uiState.selectedDifficulty == difficulty,
                        onClick = { onDifficultySelected(difficulty) })
                }
            }
            Text("Herný režim", style = MaterialTheme.typography.titleMedium)
            Column(Modifier.selectableGroup()) {
                GameMode.entries.forEach { gameMode ->
                    LobbyOption(
                        label = gameMode.label,
                        selected = uiState.selectedGameMode == gameMode,
                        onClick = { onGameModeSelected(gameMode) }
                    )
                }
            }
            Text("Typ otázok", style = MaterialTheme.typography.titleMedium)
            Column(Modifier.selectableGroup()) {
                QuestionType.entries.forEach { questionType ->
                    LobbyOption(
                        label = questionType.label,
                        selected = uiState.selectedQuestionType == questionType,
                        onClick = { onQuestionTypeSelected(questionType) })
                }
            }
        }
    }
}

@Composable
private fun LobbyOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .selectable(
                selected = selected, onClick = onClick, role = Role.RadioButton
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(label)
    }
}

@Preview(showBackground = true)
@Composable
private fun QuizLobbyScreenPreview() {
    Mobv_zadanieTheme {
        QuizLobbyScreen(
            uiState = LobbyUiState(isLoading = false),
            onDifficultySelected = {},
            onQuestionTypeSelected = {},
            onCategorySelected = {},
            onRetryClick = {},
            onGameModeSelected = {},
            onStartClick = {}
        )
    }
}
