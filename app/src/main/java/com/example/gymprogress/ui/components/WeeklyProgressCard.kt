package com.example.gymprogress.ui.components

// import androidx.compose.material.icons.filled.KeyboardArrowUp // Alternativa
// import androidx.compose.material.icons.filled.ArrowDropDown // Alternativa
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gymprogress.ui.theme.MediumBlue
import kotlin.math.abs
@Composable
fun WeeklyProgressCard(
    userName: String,
    currentWeekVolume: Int,
    lastWeekVolume: Int,
    progressPercentage: Float, // Renombré para evitar confusión con el método get
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            // Para poder usar Modifier.align(Alignment.CenterHorizontally) en los hijos directos
            horizontalAlignment = Alignment.CenterHorizontally // Puedes añadir esto si muchos hijos lo necesitan
        ) {
            // Fila Superior: Título y Saludo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Progreso Semanal", // Nombre de usuario ya no aquí, o diferente
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
                Text(
                    "Hola, $userName",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }

            Spacer(Modifier.height(16.dp)) // Usar el Spacer de Compose directamente

            // Volumen Actual (Centrado por el Column padre si tiene horizontalAlignment)
            Text(
                text = "$currentWeekVolume kg",
                style = MaterialTheme.typography.displaySmall.copy( // Hice el texto más grande
                    fontWeight = FontWeight.ExtraBold,
                    color = MediumBlue
                )
                // modifier = Modifier.align(Alignment.CenterHorizontally) // Necesario si Column no tiene horizontalAlignment
            )
            Text(
                text = "Volumen esta semana",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                // modifier = Modifier.align(Alignment.CenterHorizontally)
            )


            Spacer(Modifier.height(16.dp))

            // Fila de Progreso (Icono y Porcentaje)
            Row(
                verticalAlignment = Alignment.CenterVertically
                // modifier = Modifier.align(Alignment.CenterHorizontally) // Esta Row se centrará si el Column padre lo hace
            ) {
                val isPositiveProgress = progressPercentage > 0
                val trendColor = if (progressPercentage == 0f) MaterialTheme.colorScheme.onSurfaceVariant // Manejar 0% de cambio
                else if (isPositiveProgress) Color.Green
                else Color.Red

                if (progressPercentage != 0f) {
                    Icon(
                        imageVector = if (isPositiveProgress) Icons.Filled.ArrowUpward else Icons.Default.ArrowDownward,
                        contentDescription = if (isPositiveProgress) "Aumento" else "Disminucion",
                        tint = trendColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(4.dp)) // Usar el Spacer de Compose
                }

                Text(
                    text = if (progressPercentage == 0f && lastWeekVolume > 0) "Igual que la semana pasada"
                    else if (lastWeekVolume == 0 && currentWeekVolume > 0) "¡Primeros datos!"
                    else if (lastWeekVolume == 0 && currentWeekVolume == 0) "Sin datos aún"
                    else "${abs(progressPercentage).toInt()}% ${if (isPositiveProgress) "más" else "menos"}",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = trendColor,
                        fontWeight = FontWeight.Medium
                    )
                )
            }

            // Volumen Semana Pasada (Centrado por el Column padre)
            if (lastWeekVolume > 0) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Semana pasada: $lastWeekVolume kg",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    // modifier = Modifier.align(Alignment.CenterHorizontally) // Necesario si Column no tiene horizontalAlignment
                )
            }
        }
    }
}