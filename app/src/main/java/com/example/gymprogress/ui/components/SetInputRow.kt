package com.example.gymprogress.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.gymprogress.domain.model.ExerciseSet


@Composable
fun SetInputRow(
    setNumber: Int,
    exerciseSet: ExerciseSet,
    onSetChanged: (ExerciseSet) -> Unit,
    onRemoveSet: () -> Unit,
    isLoading: Boolean
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Serie $setNumber:", modifier = Modifier.width(60.dp))
        OutlinedTextField(
            value = exerciseSet.weight.toString(),
            onValueChange = { value ->
                onSetChanged(exerciseSet.copy(weight = (value.toIntOrNull() ?: 0).toDouble()))
            },
            label = { Text("Peso") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
            enabled = !isLoading
        )
        OutlinedTextField(
            value = exerciseSet.reps.toString(),
            onValueChange = { value ->
                onSetChanged(exerciseSet.copy(reps = value.toIntOrNull() ?: 0))
            },
            label = { Text("Reps") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f),
            enabled = !isLoading
        )
        IconButton(onClick = onRemoveSet, enabled = !isLoading) {
            Icon(Icons.Filled.Delete, contentDescription = "Eliminar Serie")
        }
    }
}