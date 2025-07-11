package com.example.gymprogress.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.gymprogress.domain.model.Exercise
import com.example.gymprogress.ui.screens.SetItemRow
import com.example.gymprogress.domain.model.relations.SetEntry

@Composable
fun ExerciseItem(
    exercise: Exercise,
    onExerciseNameChange: (String) -> Unit,
    onSetChange: (setIndex: Int, reps: String, weight: String) -> Unit,
    onAddSet: () -> Unit,
    onRemoveSet: (setIndex: Int) -> Unit,
    onRemoveExercise: () -> Unit
) {
    var exerciseNameState by remember { mutableStateOf(exercise.name) }
    var currentName by remember(exercise.name) { mutableStateOf(exercise.name) }

    OutlinedCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                TextField( // Para editar el nombre del ejercicio
                    value = exerciseNameState,
                    onValueChange = { newName ->
                        exerciseNameState = newName
                        //currentName = newName
                        // Idealmente, esto se haría con un debounce o al perder el foco para no llamar al ViewModel en cada tecleo
                        onExerciseNameChange(newName) // Necesitarías que ViewModel maneje esto
                    },
                    label = { Text("Nombre del Ejercicio") },
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onRemoveExercise) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar Ejercicio")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            exercise.sets.forEachIndexed { setIndex, set ->
                SetItemRow(
                    setEntry = set,
                    setIndex = setIndex,
                    onSetChange = { reps, weight -> onSetChange(setIndex, reps, weight) },
                    onRemoveSet = { onRemoveSet(setIndex) },
                    isLastSet = setIndex == exercise.sets.size -1 && exercise.sets.size > 1 // Solo mostrar si no es el único set
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onAddSet, modifier = Modifier.align(Alignment.End)) {
                Text("Añadir Serie")
            }
        }
    }
}
