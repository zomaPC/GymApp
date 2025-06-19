package com.example.gymprogress.ui.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.gymprogress.domain.model.Session
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.text.format

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun SessionHistoryCard(session: Session, onClick: () -> Unit) {
    val dateFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
    val parsedDate = try {
        LocalDate.parse(session.date, DateTimeFormatter.ISO_LOCAL_DATE)
    } catch (e: Exception) {
        null // Manejar fechas mal formateadas si es necesario
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                // Intenta formatear la fecha de forma más legible
                text = "${session.day} - ${parsedDate?.format(dateFormatter) ?: session.date}",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Ejercicios: ${session.exercises.joinToString { it.name }}", // Muestra nombres de ejercicios
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Volumen Total: ${session.totalVolume} kg", // Asumiendo que Session tiene totalVolume
                style = MaterialTheme.typography.bodyMedium
            )
            // Podrías añadir más detalles aquí o un botón de "Ver más"
        }
    }
}