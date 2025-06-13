package com.example.gymprogress.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.gymprogress.domain.model.Exercise
import com.example.gymprogress.domain.model.ExerciseSet


@Composable
fun ExerciseInputCard(
    exercise: Exercise,
    onRemoveExercise: () -> Unit,
    onAddSet: () -> Unit,
    onUpdateSet: (index: Int, set: ExerciseSet) -> Unit,
    onRemoveSet: (index: Int) -> Unit,
    isLoading: Boolean
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(exercise.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(
                    1f
                ))
                IconButton(onClick = onRemoveExercise, enabled = !isLoading) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar ejercicio")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            exercise.sets.forEachIndexed { index, set ->
                SetInputRow(
                    setNumber = index + 1,
                    exerciseSet = set,
                    onSetChanged = { updatedDay-> onUpdateSet(index,updatedDay  ) },
                    onRemoveSet = { onRemoveSet(index) },
                    isLoading = isLoading
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            Button(onClick = onAddSet, enabled = !isLoading, modifier = Modifier.fillMaxWidth()) {
                Text("Añadir Serie")
            }
        }
    }
}
