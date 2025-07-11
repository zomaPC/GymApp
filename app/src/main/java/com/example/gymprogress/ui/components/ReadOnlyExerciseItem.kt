package com.example.gymprogress.ui.components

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
        if (exercise.equipmentPhoto != null) {
            Spacer(modifier = Modifier.height(4.dp))
            AsyncImage(
                model = exercise.equipmentPhoto,
                contentDescription = "Foto del equipamiento: ${exercise.name}",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(MaterialTheme.shapes.small),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
        exercise.sets.forEachIndexed { index, set ->
            Text(
                "Serie ${index + 1}: ${set.weight} kg x ${set.reps} reps",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}