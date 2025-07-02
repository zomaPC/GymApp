package com.example.gymprogress.ui.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.gymprogress.ui.modelsUi.DetailedSessionViewData
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun SessionCard(
    session: DetailedSessionViewData,
    onClick: () -> Unit
)
{
        Card(
            modifier = Modifier.fillMaxWidth(),
            onClick = onClick,
            elevation = CardDefaults.cardElevation(2.dp)
        ){
            Column (
                modifier = Modifier.padding(16.dp)
            ){
                Row (
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ){
                    Text(session.dayOfWeek, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = session.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)), // <--- CORRECCIÓN AQUÍ
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                SpacerHorizontal(8.dp)
                Column {
                 if(session.exercises.isEmpty()){
                     Text("No hay ejercicios en esta sesión.")
                 } else {
                     Text("Ejercicios en la sesión", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                     session.exercises.forEach { exerciseData ->
                         Text(
                             text = exerciseData.name,
                             style = MaterialTheme.typography.bodyMedium,
                             maxLines = 1,
                             overflow = TextOverflow.Ellipsis,
                             modifier = Modifier.padding(start = 8.dp)
                         )
                    }
                    SpacerHorizontal(8.dp)
                    Text(
                        "Volumen total: ${session.totalSessionVolume} kg",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
}
}