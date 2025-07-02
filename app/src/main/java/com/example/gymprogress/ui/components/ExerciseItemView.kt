package com.example.gymprogress.ui.components

import androidx.compose.foundation.gestures.forEach
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.isEmpty
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gymprogress.ui.modelsUi.ExerciseViewData


@Composable
fun ExerciseItemView(exercise: ExerciseViewData) {
    Column {
        Text(
            text = exercise.name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        if (exercise.notes != null) {
            Text(
                text = "Notas: ${exercise.notes}",
                style = MaterialTheme.typography.bodySmall,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
            )
        }
        Spacer(modifier = Modifier.height(4.dp))

        if (exercise.sets.isEmpty()) {
            Text("No hay series registradas para este ejercicio.", style = MaterialTheme.typography.bodySmall)
        } else {
            exercise.sets.forEach { set ->
                SetItemView(set = set) // Nuevo Composable para la serie
            }
        }
        // Opcional: Mostrar volumen total por ejercicio
        // Text(
        //     "Volumen del ejercicio: ${exercise.totalVolumeForExercise} kg",
        //     style = MaterialTheme.typography.labelSmall
        // )
    }
}