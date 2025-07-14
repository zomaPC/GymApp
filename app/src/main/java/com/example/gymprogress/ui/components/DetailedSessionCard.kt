package com.example.gymprogress.ui.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gymprogress.ui.modelsUi.DetailedSessionViewData
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DetailedSessionCard(
    session: DetailedSessionViewData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showExercisePhotos: Boolean = true,
    showExerciseDetails:  Boolean = true
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${session.dayOfWeek} - ${session.sessionTitle ?: "Sesión"}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = session.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f) // Un poco más tenue
                )
            }
            if (session.sessionNotes != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Notas: ${session.sessionNotes}",
                    style = MaterialTheme.typography.bodyMedium, // Un poco más grande para mejor lectura
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3
                )
            }
            // ---- SECCIÓN CONDICIONAL PARA DETALLES DE EJERCICIOS ----
            if (showExerciseDetails) {
                Spacer(modifier = Modifier.height(12.dp)) // Espacio antes de los ejercicios

                if (session.exercises.isEmpty()) {
                    Text(
                        "No hay ejercicios registrados en esta sesión.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                } else {
                    Text( // Título para la sección de ejercicios
                        text = "Ejercicios:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    session.exercises.forEach { exercise ->
                        // Aquí ExerciseItemView recibe showExercisePhotos,
                        // y si showExerciseDetails es false, esta parte no se ejecuta.
                        ExerciseItemView(
                            exercise = exercise,
                            showPhoto = showExercisePhotos // Pasa el parámetro de la foto
                        )
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                    }
                }

            Spacer(modifier = Modifier.height(8.dp))

            if (session.exercises.isEmpty()) {
                Text("No hay ejercicios en esta sesión.")
            } else {
                session.exercises.forEach { exercise ->
                    ExerciseItemView(
                        exercise = exercise,
                        showPhoto = showExercisePhotos
                        )
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                }
            }


                // Mostrar volumen total de la sesión (solo si se muestran detalles de ejercicios)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Volumen total de la sesión: ${session.totalSessionVolume} kg",
                    style = MaterialTheme.typography.labelLarge, // Un poco más prominente
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.align(Alignment.End),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
