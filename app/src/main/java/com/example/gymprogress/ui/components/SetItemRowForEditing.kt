package com.example.gymprogress.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.gymprogress.domain.model.ExerciseSet

@Composable
fun SetItemRowForEditing(
    set: ExerciseSet,
    setIndex: Int, // Necesario para actualizar/eliminar
    onUpdateSet: (ExerciseSet) -> Unit,
    onRemoveSet: () -> Unit,
    enabled: Boolean
){
    var weightState by remember(set.weight) { mutableStateOf(set.weight.toString()) }
    var repsState by remember(set.reps) { mutableStateOf(set.reps.toString()) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = weightState,
            onValueChange = {
                weightState = it
                val newWeight = it.toIntOrNull() ?: set.weight // Mantener valor anterior si no es válido
                onUpdateSet(set.copy(weight = newWeight))
            },
            label = { Text("Peso") },
            modifier = Modifier.weight(1f),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            enabled = enabled,
            singleLine = true
        )
        OutlinedTextField(
            value = repsState,
            onValueChange = {
                repsState = it
                val newReps = it.toIntOrNull() ?: set.reps // Mantener valor anterior si no es válido
                onUpdateSet(set.copy(reps = newReps))
            },
            label = { Text("Reps") },
            modifier = Modifier.weight(1f),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            enabled = enabled,
            singleLine = true
        )
        IconButton(onClick = onRemoveSet, enabled = enabled) {
            Icon(Icons.Filled.Delete, "Eliminar serie")
        }
    }
}
