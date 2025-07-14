package com.example.gymprogress.ui.components

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.gymprogress.domain.model.Exercise
import java.io.File // Asegúrate de importar java.io.File

@Composable
fun ReadOnlyExerciseItem(exercise: Exercise) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(exercise.name, style = MaterialTheme.typography.titleSmall)

        if (exercise.notes != null && exercise.notes.isNotBlank()) {
            Text(
                "Notas del ejercicio: ${exercise.notes}",
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic
            )
        }

        // Mostrar Foto del Equipo del Ejercicio (si existe)
        if (!exercise.equipmentPhoto.isNullOrBlank()) { // Usar isNullOrBlank para más robustez
            Spacer(modifier = Modifier.height(4.dp))
            AsyncImage(
                model = File(exercise.equipmentPhoto), // Cambio aquí: envuelve la ruta en File()
                contentDescription = "Foto del Equipo: ${exercise.name}",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(MaterialTheme.shapes.small),
                contentScale = ContentScale.Crop,
                onSuccess = {
                    Log.d("ImageLoad_Exercise", "Imagen de equipo cargada: ${exercise.equipmentPhoto}")
                },
                onError = { errorResult ->
                    Log.e("ImageLoad_Exercise", "Error al cargar imagen de equipo desde: ${exercise.equipmentPhoto}", errorResult.result.throwable)
                }
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        // Mostrar Series del Ejercicio
        if (exercise.sets.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp)) // Un poco de espacio antes de las series
            Text("Series:", style = MaterialTheme.typography.titleSmall.copy(fontStyle = FontStyle.Italic)) // Un poco de estilo
            exercise.sets.forEachIndexed { index, set ->
                Text(
                    "Serie ${index + 1}: ${set.weight} kg x ${set.reps} reps",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            // Opcional: Mostrar un mensaje si no hay series
            // Text("No hay series registradas para este ejercicio.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

