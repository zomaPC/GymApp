package com.example.gymprogress.ui.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gymprogress.domain.model.Session
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun SessionHistoryCard(
    session: Session,
    onClick: () -> Unit,
    onDelete:()-> Unit) {
    val dateFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
    val parsedDate = try {
        LocalDate.parse(session.date, DateTimeFormatter.ISO_LOCAL_DATE)
    } catch (e: Exception) {
        null
    }
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    if(showDeleteConfirmation) {
        androidx.compose.material.AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Eliminar Sesión") },
            text = { Text("¿Estás seguro de que deseas eliminar esta sesión? ${parsedDate?.format(dateFormatter)} ? Esta accion no se puede deshacer.") },

            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                        onDelete() // Ejecutar la acción de eliminación
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirmation = false }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp, vertical = 8.dp)
                .fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) { // Columna para que el texto ocupe el espacio disponible
                Text(
                    text = "Fecha: ${
                        LocalDate.parse(session.date).format(
                            DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM) // Estilo de fecha
                        )
                    } (${session.day})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (session.exercises.isNotEmpty()) {
                    Text(
                        text = "Ejercicios: ${session.exercises.size}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (!session.notes.isNullOrBlank()) {
                    Text(
                        text = "Notas: ${session.notes}",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1 // Evita que notas largas ocupen mucho espacio
                    )
                }
            }
            IconButton(onClick = { showDeleteConfirmation = true }, modifier = Modifier.size(40.dp))
            {
           Icon(
               imageVector = Icons.Filled.Delete,
               contentDescription = "Eliminar toda la Session",
               tint = MaterialTheme.colorScheme.error
           )
            }
            }
    }
    }