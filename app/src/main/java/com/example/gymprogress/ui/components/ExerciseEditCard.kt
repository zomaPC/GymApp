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
    onPhotoAdded: (Uri) -> Unit, // Sigue siendo la forma de pasar la URI seleccionada
    onRemoveExercise: () -> Unit,
    onAddSet: () -> Unit, // Este onAddSet simplemente añade una serie 0/0 al ViewModel
    onUpdateSet: (Int, ExerciseSet) -> Unit, // Para actualizar una serie existente
    onRemoveSet: (Int) -> Unit, // Para eliminar una serie existente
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
            verticalArrangement = Arrangement.spacedBy(12.dp) // Espacio entre elementos principales
        ) {
            // --- NOMBRE DEL EJERCICIO Y BOTÓN DE ELIMINAR ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(exercise.name, style = MaterialTheme.typography.titleLarge) // Un poco más grande
                IconButton(onClick = onRemoveExercise, enabled = !isLoading) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar ejercicio")
                }
            }

            // --- SECCIÓN DE FOTO ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp) // Un poco más alto
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable(enabled = !isLoading) { imagePickerLauncher.launch("image/*") }, // Habilitar click
                contentAlignment = Alignment.Center
            ) {
                if (exercise.equipmentPhoto == null) { // CONDICIÓN CORREGIDA
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(Icons.Filled.AddAPhoto, "Añadir foto del equipo", modifier = Modifier.size(48.dp))
                        Text("Añadir foto", style = MaterialTheme.typography.bodyMedium)
                    }
                } else {
                    AsyncImage(
                        model = exercise.equipmentPhoto, // Usa la URI de la foto del ejercicio
                        contentDescription = "Foto del equipo",
                        modifier = Modifier.fillMaxSize(), // Para que llene el Box
                        contentScale = ContentScale.Crop
                    )
                }
            }

            // --- NOTAS DEL EJERCICIO ---
            OutlinedTextField(
                value = exercise.notes ?: "",
                onValueChange = onNotesChanged,
                label = { Text("Notas del ejercicio") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 4,
                enabled = !isLoading
            )

            // --- SECCIÓN DE SERIES ---
            Text("Series", style = MaterialTheme.typography.titleMedium)

            // Lista de series existentes (editables)
            if (exercise.sets.isEmpty()) { // CONDICIÓN CORREGIDA
                Text(
                    "Aún no has añadido series.",
                    modifier = Modifier.padding(vertical = 8.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    exercise.sets.forEachIndexed { index, set ->
                        SetItemRowForEditing( // Usa tu Composable existente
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

            // Botón para añadir una NUEVA serie (que será 0kg/0reps inicialmente)
            Button(
                onClick = { 
                    onAddSet() // Esto llama a viewModel.onEvent(NewSessionEvent.OnAddSetToExercise(exercise.id))
                    // El ViewModel añade una ExerciseSet(0,0)
                    // SetItemRowForEditing se encargará de permitir editar esos 0s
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