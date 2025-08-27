package com.example.gymprogress.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.gymprogress.ui.state.GoalsUiState


@Composable
fun GoalsScreenContent(
    modifier: Modifier = Modifier,
    uiState: GoalsUiState,
    onGoalClick: (Long) -> Unit,
    onDeleteGoalClicked: (Long) -> Unit
) {
    if (uiState.isLoading) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        // Por ahora, solo mostraremos una lista combinada o un mensaje si está vacía.
        // Más adelante podemos añadir pestañas para "Activas" y "Logradas".
        val allGoals = uiState.activeGoals + uiState.achievedGoals // Combinamos por ahora

        if (allGoals.isEmpty()) {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Aún no tienes metas. ¡Añade una!")
            }
        } else {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Podríamos tener secciones separadas para activas y logradas
                if (uiState.activeGoals.isNotEmpty()) {
                    item {
                        Text(
                            "Metas Activas",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    items(uiState.activeGoals, key = { goal -> "active_${goal.id}" }) { goal ->
                        GoalItem(
                            goal = goal,
                            onClick = { onGoalClick(goal.id) },
                            onDelete = { onDeleteGoalClicked(goal.id) }
                        )
                    }
                }

                if (uiState.achievedGoals.isNotEmpty()) {
                    item {
                        Text(
                            "Metas Logradas",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(
                                top = 16.dp,
                                bottom = 8.dp
                            )
                        )
                    }
                    items(uiState.achievedGoals, key = { goal -> "achieved_${goal.id}" }) { goal ->
                        GoalItem(
                            goal = goal,
                            onClick = { /* Quizás no se editan o solo se ven */ },
                            onDelete = { onDeleteGoalClicked(goal.id) }
                        )
                    }
                }
            }
        }
    }
}