package com.example.gymprogress.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.text.font.FontWeight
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
    modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ,
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceVariant
    )
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ){
           Text(
                text = exercise.name.uppercase(), // Como lo tenías en formatSessionDetailsAsText
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Vol: ${exercise.volume} kg",
                style = MaterialTheme.typography.titleSmall.copy(
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }

        if (!exercise.notes.isNullOrBlank()) {
            SpacerHorizontal(8.dp)
            Text(
                text = "Notas:  ${exercise.notes}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        SpacerHorizontal(8.dp)
        if (!exercise.equipmentPhoto.isNullOrBlank()) {
            SpacerHorizontal(12.dp)
            val imageModifier = Modifier
                .fillMaxWidth()
                .then( // Usamos .then para aplicar modificadores condicionales limpiamente
                    if (isImageExpanded) {
                        Modifier.height(160.dp)
                    } else {
                        Modifier.height(80.dp)
                    }
                )
            ExpandableImageCard(
                imagePath = exercise.equipmentPhoto!!,
                contentDescription = "Equipo: ${exercise.name}",
                isExpanded = isImageExpanded,
                onExpandChange = onImageExpandChange,
                modifier = imageModifier

            )
        }

        // Series del Ejercicio
        if (exercise.sets.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp)) // Corregido: Spacer con height
            Text(
                text = "Series:",
                style = MaterialTheme.typography.labelMedium.copy( // Considera añadir fontWeight si quieres
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            )
            exercise.sets.forEachIndexed { index, currentSet -> // 'currentSet' es la variable correcta aquí
                Text(
                    // Corregida la construcción del texto de la serie
                    text = "- Set ${index + 1}: ${currentSet.reps} reps" +
                            if (currentSet.weight > 0) " con ${currentSet.weight} kg" else "" +
                                    (currentSet.restTime?.let { " (Descanso: ${it}s)" } ?: ""),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp, bottom = 4.dp) // Añadido padding
                )
            }
        } else { // 'else' para cuando exercise.sets está vacío
            Spacer(modifier = Modifier.height(8.dp)) // Espacio antes del mensaje
            Text(
                text = "No hay series registradas para este ejercicio.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
            }


