package com.example.gymprogress.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.data.entities.GoalTargetType
import com.example.gymprogress.ui.viewModel.GoalViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditGoalScreen(
    navController: NavController,
    viewModel: GoalViewModel = hiltViewModel()
) {
    val uiState by viewModel.addEditGoalUiState.collectAsStateWithLifecycle()

    // Para manejar el estado de expansión del Dropdown
    var expandedTypeDropdown by remember { mutableStateOf(false) }
    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            navController.popBackStack()
            viewModel.resetSaveSuccess()
        }
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (uiState.goalId == null) "Añadir Meta" else "Editar Meta") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        if (uiState.isLoadingGoal) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()), // Para que el contenido sea scrollable
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = uiState.description,
                    onValueChange = { viewModel.onDescriptionChange(it) },
                    label = { Text("Descripción de la meta") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Dropdown para seleccionar el tipo de meta
                ExposedDropdownMenuBox(
                    expanded = expandedTypeDropdown,
                    onExpandedChange = { expandedTypeDropdown = !expandedTypeDropdown },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextField( // OutlinedTextField puede no funcionar bien dentro de ExposedDropdownMenuBox sin `readOnly = true` y `modifier.menuAnchor()`
                        value = uiState.targetType.name, // Muestra el nombre del tipo seleccionado
                        onValueChange = {}, // No se cambia directamente aquí
                        readOnly = true,
                        label = { Text("Tipo de Meta") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTypeDropdown) },
                        modifier = Modifier
                            .menuAnchor() // Importante para que el menú se ancle correctamente
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedTypeDropdown,
                        onDismissRequest = { expandedTypeDropdown = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        GoalTargetType.values().forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type.displayname) },
                                onClick = {
                                    viewModel.onTargetTypeChange(type)
                                    expandedTypeDropdown = false
                                }
                            )
                        }
                    }
                }

                // Campos condicionales basados en el tipo de meta
                when (uiState.targetType) {
                    GoalTargetType.STRENGTH_EXERCISE_WEIGHT -> {
                        OutlinedTextField(
                            value = uiState.exerciseName,
                            onValueChange = { viewModel.onExerciseNameChange(it) },
                            label = { Text("Nombre del Ejercicio") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = uiState.targetValue,
                            onValueChange = { viewModel.onTargetValueChange(it) },
                            label = { Text("Peso Objetivo (${uiState.unit})") },
                            placeholder = {Text("0.0")},
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                    GoalTargetType.BODY_WEIGHT -> {
                        OutlinedTextField(
                            value = uiState.targetValue,
                            onValueChange = { viewModel.onTargetValueChange(it) },
                            label = { Text("Peso Corporal Objetivo (${uiState.unit})") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                    GoalTargetType.CONSISTENCY_TRAINING_DAYS -> {
                        OutlinedTextField(
                            value = uiState.targetValue,
                            onValueChange = { viewModel.onTargetValueChange(it) },
                            label = { Text("Días de Entrenamiento Objetivo (${uiState.unit})") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        // Aquí podrías añadir un selector para 'period' (semana/mes) si lo implementas
                    }
                    // Añadir más casos para otros GoalTargetType si los tienes
                }

                // Campo para valor inicial (opcional, podría ser pre-llenado)
                OutlinedTextField(
                    value = uiState.initialValue,
                    onValueChange = { viewModel.onInitialValueChange(it) },
                    label = { Text("Valor Inicial (${uiState.unit}) (Opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {Text("0.0")},
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )

                OutlinedTextField(
                    value = uiState.notes,
                    onValueChange = { viewModel.onNotesChange(it) },
                    label = { Text("Notas (Opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.saveGoal() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isSaving // Deshabilitar mientras se guarda
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(modifier = Modifier.height(24.dp))
                    } else {
                        Text(if (uiState.goalId == null) "Crear Meta" else "Actualizar Meta")
                    }
                }
            }
        }
    }
}

// Función helper para capitalizar palabras para el dropdown (puedes ponerla en un archivo de Utils)
fun String.capitalizeWords(): String = split(" ").joinToString(" ") { it.lowercase().replaceFirstChar(Char::titlecase) }

