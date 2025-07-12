package com.example.gymprogress.ui.screens // O tu paquete de pantallas

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.gymprogress.domain.model.ExerciseSet
import com.example.gymprogress.ui.events.ExerciseDetailEvent
import com.example.gymprogress.ui.viewModel.ExerciseDetailViewModel

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(
    navController: NavController,

    viewModel: ExerciseDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current



    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            uri?.let {
                viewModel.onEvent(ExerciseDetailEvent.OnEquipmentPhotoAdded(it.toString()))
            }
        }
    )

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {

            viewModel.onEvent(ExerciseDetailEvent.ResetSaveSuccess)
            navController.popBackStack()
        }
    }


    Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { imagePickerLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (uiState.equipmentPhotoUri == null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AddAPhoto, "Añadir foto")
                        Text("Añadir foto del equipo")
                    }
                } else {
                    AsyncImage(
                        model = uiState.equipmentPhotoUri,
                        contentDescription = "Foto del equipo",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))


            Text("Añadir serie", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = uiState.currentWeightInput,
                    onValueChange = { viewModel.onEvent(ExerciseDetailEvent.OnWeightChanged(it)) },
                    label = { Text("Peso (kg)") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    enabled = !uiState.isLoading
                )
                OutlinedTextField(
                    value = uiState.currentRepsInput,
                    onValueChange = { viewModel.onEvent(ExerciseDetailEvent.OnRepsChanged(it)) },
                    label = { Text("Reps") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    enabled = !uiState.isLoading
                )
                IconButton(
                    onClick = { viewModel.onEvent(ExerciseDetailEvent.OnAddSet) },
                    enabled = uiState.currentWeightInput.isNotBlank() && uiState.currentRepsInput.isNotBlank() && !uiState.isLoading
                ) {
                    Icon(Icons.Default.Add, "Añadir serie")
                }
            }

            // Notas
            OutlinedTextField(
                value = uiState.notes,
                onValueChange = { viewModel.onEvent(ExerciseDetailEvent.OnNotesChanged(it)) },
                label = { Text("Notas") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                maxLines = 3,
                enabled = !uiState.isLoading
            )


            uiState.errorMessage?.let { error ->
                if (!error.contains("Ejercicio no encontrado") && !error.contains("Error al cargar ejercicio")) { // No mostrar errores de carga aquí de nuevo
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))


            Text("Series realizadas", style = MaterialTheme.typography.titleMedium)
            if (uiState.sets.isEmpty()) {
                Text("Aún no has añadido series.", modifier = Modifier.padding(vertical = 8.dp))
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    items(uiState.sets, key = { it.hashCode() }) { set ->
                        SetItemRow(
                            set = set,
                            onRemoveClick = { viewModel.onEvent(ExerciseDetailEvent.OnRemoveSet(set)) },
                            enabled = !uiState.isLoading
                        )
                        Divider()
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))


            Button(
                onClick = { viewModel.onEvent(ExerciseDetailEvent.OnSaveExerciseDetails) },
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.sets.isNotEmpty() && !uiState.isLoading
            ) {
                if (uiState.isLoading && uiState.exerciseName.isNotEmpty()) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Guardar Cambios")
                }
            }
        }
    }



@Composable
fun SetItemRow(set: ExerciseSet, onRemoveClick: () -> Unit, enabled: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("${set.weight} kg x ${set.reps} reps")
        IconButton(onClick = onRemoveClick, enabled = enabled) {
            Icon(Icons.Default.Delete, "Eliminar serie")
        }
    }
}