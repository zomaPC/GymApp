package com.example.gymprogress.ui.components


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gymprogress.data.entities.Goal
import com.example.gymprogress.data.entities.GoalTargetType

@OptIn(ExperimentalMaterial3Api::class) // Para Card
@Composable
fun GoalItem(
    goal: Goal,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = when (goal.targetType) {
                        GoalTargetType.STRENGTH_EXERCISE_WEIGHT -> Icons.Filled.FitnessCenter
                        GoalTargetType.BODY_WEIGHT -> Icons.Filled.AccessibilityNew
                        GoalTargetType.CONSISTENCY_TRAINING_DAYS -> Icons.Filled.Flag
                        // Si tienes más tipos en GoalTargetType, añade casos aquí
                        // o un 'else' si es apropiado, por ejemplo:
                        // else -> Icons.Filled.HelpOutline // Un ícono genérico
                    },
                    contentDescription = "Tipo de meta",
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp)) // Usando Spacer directamente
                Text(
                    text = goal.description,
                    style = MaterialTheme.typography.titleMedium, // Cambiado a titleMedium para más énfasis
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (!goal.isAchieved) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Filled.Delete, // Usar Icons.Filled o Icons.Default consistentemente
                            contentDescription = "Eliminar meta",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp)) // Usando Spacer directamente

            if (goal.targetType == GoalTargetType.STRENGTH_EXERCISE_WEIGHT && goal.exerciseName?.isNotBlank() == true) {
                Text(
                    text = "Ejercicio: ${goal.exerciseName}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(4.dp)) // Espacio antes del estado
            }

            Text(
                text = "Estado: ${if (goal.isAchieved) "Lograda" else "Activa"}", // Simplificado por ahora, puedes añadir fecha después
                style = MaterialTheme.typography.bodyMedium,
                color = if (goal.isAchieved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant // Ajusta colores si prefieres
            )

            Spacer(modifier = Modifier.height(4.dp))

            if (!goal.isAchieved && goal.targetValue > 0) {
                val progressValue = if (goal.targetValue > 0) (goal.currentValue / goal.targetValue).toFloat() else 0f
                LinearProgressIndicator(
                    progress = { progressValue.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Progreso: ${String.format("%.1f", goal.currentValue)} / ${String.format("%.1f", goal.targetValue)} ${goal.unit}",
                    style = MaterialTheme.typography.bodySmall
                )
            } else if (goal.isAchieved) {
                Text(
                    text = "Objetivo alcanzado: ${String.format("%.1f", goal.targetValue)} ${goal.unit}",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (goal.notes?.isNotBlank() == true) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Notas: ${goal.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2
                )
            }
        }
    }

}