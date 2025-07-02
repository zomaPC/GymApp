package com.example.gymprogress.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.example.gymprogress.domain.model.relations.SetEntry



@Composable
fun SetItemRow(
    setEntry: ExerciseSet,
    setIndex: Int,
    onSetChange: (reps: String, weight: String) -> Unit,
    onRemoveSet: () -> Unit,
    isLastSet: Boolean
) {
    var repsState by remember { mutableStateOf(setEntry.reps.toString()) }
    var weightState by remember { mutableStateOf(setEntry.weight.toString()) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text("Serie ${setIndex + 1}:", modifier = Modifier.width(60.dp))
        OutlinedTextField(
            value = repsState,
            onValueChange = {
                repsState = it
                onSetChange(it, weightState)
            },
            label = { Text("Reps") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = weightState,
            onValueChange = {
                weightState = it
                onSetChange(repsState, it)
            },
            label = { Text("Peso (kg)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f)
        )
        if (isLastSet) { // Solo mostrar el botón de eliminar para la última serie si hay más de una
            IconButton(onClick = onRemoveSet) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar Serie")
            }
        } else if (!isLastSet && setIndex !=0){ //O si no es la ultima y tampoco la primera
            IconButton(onClick = onRemoveSet) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar Serie")
            }
        }
        else {
            Spacer(modifier = Modifier.size(48.dp)) // Espacio para alinear si no hay botón
        }
    }
}