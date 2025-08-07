package com.example.gymprogress.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.Divider
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.gymprogress.domain.model.Exercise
import com.example.gymprogress.domain.model.ExerciseSet


@Composable
fun ExerciseEditCard(
    exercise: Exercise,
    onNotesChanged: (String) -> Unit,
    onPhotoAdded: (Uri) -> Unit,
    onRemoveExercise: () -> Unit,
    onAddSet: () -> Unit,
    onUpdateSet: (Int, ExerciseSet) -> Unit,
    onRemoveSet: (Int) -> Unit,
    isLoading: Boolean,
) {
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            uri?.let { onPhotoAdded(it) }
        }
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(exercise.name, style = MaterialTheme.typography.titleSmall)
                IconButton(onClick = onRemoveExercise, enabled = !isLoading) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar ejercicio")
                }
            }

            // --- SECCIÓN DE FOTO ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(
                        min = 40.dp, // Altura mínima cuando no hay foto (ajusta según necesites)
                max = 100.dp  // Altura máxima (o deseada) cuando sí hay foto
            )
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable(enabled = !isLoading) { imagePickerLauncher.launch("image/*") }, // Habilitar click
                contentAlignment = Alignment.Center
            ) {
                if (exercise.equipmentPhoto == null) {
                    Row( // <-- CAMBIAR A ROW
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp), // Ajustar padding
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center // O Arrangement.Start si prefieres alineado a la izquierda
                    ) {
                        Icon(
                            Icons.Filled.AddAPhoto,
                            "Añadir foto del equipo",
                            modifier = Modifier.size(24.dp) // Puedes hacerlo aún más pequeño en una Row
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Añadir foto (Opcional)",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                } else {
                    AsyncImage(
                        model = exercise.equipmentPhoto,
                        contentDescription = "Foto del equipo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            // --- NOTAS DEL EJERCICIO ---
            OutlinedTextField(
                value = exercise.notes ?: "",
                label = { Text("Notas del ejercicio") },
                onValueChange = {newNotes ->
                    onNotesChanged(newNotes)
                                              },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 4,
                enabled = !isLoading
            )

            // --- SECCIÓN DE SERIES ---
            Text("Series", style = MaterialTheme.typography.titleMedium)

            // Lista de series existentes (editables)
            if (exercise.sets.isEmpty()) {
                Text(
                    "Aún no has añadido series.",
                    modifier = Modifier.padding(vertical = 8.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    exercise.sets.forEachIndexed { index, set ->
                        SetItemRowForEditing(
                            set = set,
                            setIndex = index,
                            onUpdateSet = { updatedSet -> onUpdateSet(index, updatedSet) },
                            onRemoveSet = { onRemoveSet(index) },
                            enabled = !isLoading
                        )
                        if (index < exercise.sets.lastIndex) {
                            Divider()
                        }
                    }
                }
            }
            Button(
                onClick = {
                    onAddSet()
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = "Añadir Nueva Serie")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Añadir Nueva Serie")
            }
        }
    }
}