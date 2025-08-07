package com.example.gymprogress.ui.components

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.gymprogress.domain.model.Exercise
import java.io.File

@Composable
fun ReadOnlyExerciseItem(
    exercise: Exercise,
    containerColor: Color = Color.White,
    accentColor: Color = MaterialTheme.colorScheme.primary,

) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
        ){
            Text(
                text = exercise.name,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.weight(1f) // Ocupa el espacio disponible
            )
            Spacer(modifier = Modifier.width(8.dp)) // Espacio entre nombre y volumen
            Text(
                text = "Vol: ${exercise.volume} kg", // Asumiendo que 'kg' es tu unidad por defecto
                style = MaterialTheme.typography.titleSmall.copy( // Un poco más pequeño que el título
                    color = MaterialTheme.colorScheme.secondary, // Un color diferente para destacarlo
                    fontWeight = FontWeight.SemiBold
                )
            )
    }


        if (exercise.notes != null && exercise.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Notas del ejercicio:",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = accentColor
                )
            )
            Text(
                exercise.notes,
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic
            )
        }

        // Foto del Equipo del Ejercicio
        if (!exercise.equipmentPhoto.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                AsyncImage(
                    model = File(exercise.equipmentPhoto),
                    contentDescription = "Foto del Equipo: ${exercise.name}",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop,
                    onSuccess = {
                        Log.d("ImageLoad_Exercise", "Imagen de equipo cargada: ${exercise.equipmentPhoto}")
                    },
                    onError = { errorResult ->
                        Log.e("ImageLoad_Exercise", "Error al cargar imagen de equipo", errorResult.result.throwable)
                    }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Series del Ejercicio
        if (exercise.sets.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "Series:",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = accentColor
                )
            )
            exercise.sets.forEachIndexed { index, set ->
                Text(
                    "Serie ${index + 1}: ${set.weight} kg x ${set.reps} reps",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 2.dp))

            }
        } else {
            Text(
                "No hay series registradas",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp))
        }
    }
}
