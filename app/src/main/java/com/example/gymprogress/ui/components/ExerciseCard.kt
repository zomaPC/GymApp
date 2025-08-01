package com.example.gymprogress.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.unit.dp
import com.example.gymprogress.domain.model.Exercise

@Composable
fun ExerciseCard
            (
    exercise: Exercise,
    isImageExpanded: Boolean,
    onImageExpandChange: (Boolean) -> Unit
)
{ Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceVariant
    )
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = exercise.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        if (!exercise.notes.isNullOrBlank()) {
            SpacerHorizontal(8.dp)
            Text(
                text = exercise.notes,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (!exercise.equipmentPhoto.isNullOrBlank()) {
            SpacerHorizontal(12.dp)
            val imageModifier = Modifier
                .fillMaxWidth()
                .then( // Usamos .then para aplicar modificadores condicionales limpiamente
                    if (isImageExpanded) {
                        Modifier.height(160.dp) // <<<--- ALTURA CUANDO ESTÁ EXPANDIDO (ajusta este valor)
                    } else {
                        Modifier.height(80.dp)  // <<<--- ALTURA CUANDO ESTÁ CONTRAÍDO
                    }
                )
            ExpandableImageCard(
                imagePath = exercise.equipmentPhoto,
                contentDescription = "Equipo: ${exercise.name}",
                isExpanded = isImageExpanded,
                onExpandChange = onImageExpandChange,
                modifier = imageModifier

            )
        }
        if (exercise.sets.isNotEmpty()) {
            SpacerHorizontal(12.dp)
            Text(
                text = "Series:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            exercise.sets.forEachIndexed { index, set ->
                Text(
                    text = "Serie ${index + 1}: ${set.weight} kg x ${set.reps} reps",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}
}