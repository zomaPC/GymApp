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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gymprogress.data.entities.ExerciseSetEntity
import com.example.gymprogress.domain.model.relations.ExerciseWithSets

@Composable
fun ExerciseDetailCard(
    exercise: ExerciseWithSets,
    modifier: Modifier = Modifier,
    onSetUpdated: ((setId: String, weight: String, reps: String, notes: String) -> Unit)? = null,
    onSetDeleted: ((setId: String) -> Unit)? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = exercise.exercise.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            if (exercise.exercise.notes.isNotBlank()) { // Corregido a 'notes'
                Text(
                    text = exercise.exercise.notes, // Corregido a 'notes'
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            // Cabecera de la tabla de sets
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Set", modifier = Modifier.weight(0.5f), fontWeight = FontWeight.Bold)
                Text("Peso", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                Text("Reps", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                // Dejar más espacio para las notas
                Text("Notas", modifier = Modifier.weight(2f), fontWeight = FontWeight.Bold)
                if (onSetDeleted != null || onSetUpdated != null) {
                    Spacer(modifier = Modifier.weight(1f)) // Espacio para los botones
                }
            }
            HorizontalDivider()

            // Lista de sets
            exercise.sets.forEachIndexed { index, set ->
                SetRow(set = set, index = index + 1, onSetUpdated = onSetUpdated, onSetDeleted = onSetDeleted)
            }
        }
    }
}

@Composable
private fun SetRow(
    set: ExerciseSetEntity,
    index: Int,
    onSetUpdated: ((setId: String, weight: String, reps: String, notes: String) -> Unit)?,
    onSetDeleted: ((setId: String) -> Unit)?
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(index.toString(), modifier = Modifier.weight(0.5f))
        Text("${set.weight} kg", modifier = Modifier.weight(1f))
        Text(set.reps.toString(), modifier = Modifier.weight(1f))
        Text(set.notes, modifier = Modifier.weight(2f))

        // Los botones solo se muestran si las funciones no son nulas
        Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.End) {
            if (onSetUpdated != null) {
                IconButton(onClick = { /* TODO: Implementar diálogo de edición */ }, modifier = Modifier.padding(0.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar Set", tint = MaterialTheme.colorScheme.secondary)
                }
            }
            if (onSetDeleted != null) {
                IconButton(onClick = { onSetDeleted(set.id) }, modifier = Modifier.padding(0.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Borrar Set", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
