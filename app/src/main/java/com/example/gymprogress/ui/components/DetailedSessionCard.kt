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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.gymprogress.ui.modelsUi.DetailedSessionViewData
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DetailedSessionCard(
    session: DetailedSessionViewData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = session.sessionTitle ?: "Sesión", // Título de la sesión si existe
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = session.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (session.sessionNotes != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(

                    text = "Notas de la sesión: ${session.sessionNotes}",
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (session.exercises.isEmpty()) {
                Text("No hay ejercicios en esta sesión.")
            } else {
                session.exercises.forEach { exercise ->
                    ExerciseItemView(exercise = exercise) // Nuevo Composable para el ejercicio
                    Divider(modifier = Modifier.padding(vertical = 8.dp)) // Separador entre ejercicios
                }
            }

            // Opcional: Mostrar volumen total de la sesión
            // Spacer(modifier = Modifier.height(8.dp))
            // Text(
            //     "Volumen total de la sesión: ${session.totalSessionVolume} kg",
            //     style = MaterialTheme.typography.labelSmall,
            //     modifier = Modifier.align(Alignment.End)
            // )
        }
    }
}