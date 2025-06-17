package com.example.gymprogress.ui.screens // O tu paquete de pantallas

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel // Importante para Hilt con Nav Compose
import androidx.navigation.NavController
import coil.compose.AsyncImage // Para mostrar la imagen desde URI
import com.example.gymprogress.domain.model.ExerciseSet
import com.example.gymprogress.ui.events.ExerciseDetailEvent
import com.example.gymprogress.ui.viewModel.ExerciseDetailViewModel
import com.example.gymprogress.ui.state.ExerciseDetailUiState // Importa tu UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(
    navController: NavController,
    // El exerciseId será inyectado por Hilt en el ViewModel a través de SavedStateHandle
    viewModel: ExerciseDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Launcher para seleccionar imagen
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            uri?.let {
                // Aquí deberías copiar la imagen a almacenamiento interno/cache
                // y obtener un URI persistente si es necesario.
                // Por ahora, solo pasamos el URI temporal.
                viewModel.onEvent(ExerciseDetailEvent.OnEquipmentPhotoAdded(it.toString()))
            }
        }
    )

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            // Opcional: Mostrar Snackbar/Toast
            viewModel.onEvent(ExerciseDetailEvent.ResetSaveSuccess) // Resetea el flag
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.exerciseName.ifEmpty { "Detalle Ejercicio" }) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading && uiState.exerciseName.isEmpty()) { // Loading inicial
            Box(modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        if (uiState.errorMessage != null && uiState.exerciseName.isEmpty()) { // Error al cargar
            Box(modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("Error: ${uiState.errorMessage}", color = MaterialTheme.colorScheme.error)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Foto del equipo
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

            // Formulario para añadir serie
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

            // Mensaje de error para añadir serie u otros errores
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

            // Lista de series
            Text("Series realizadas", style = MaterialTheme.typography.titleMedium)
            if (uiState.sets.isEmpty()) {
                Text("Aún no has añadido series.", modifier = Modifier.padding(vertical = 8.dp))
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    items(uiState.sets, key = { it.hashCode() }) { set -> // Usar un key más estable si los sets tienen ID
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

            // Botón para guardar
            Button(
                onClick = { viewModel.onEvent(ExerciseDetailEvent.OnSaveExerciseDetails) },
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.sets.isNotEmpty() && !uiState.isLoading
            ) {
                if (uiState.isLoading && uiState.exerciseName.isNotEmpty()) { // isLoading pero no la carga inicial
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Guardar Cambios")
                }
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