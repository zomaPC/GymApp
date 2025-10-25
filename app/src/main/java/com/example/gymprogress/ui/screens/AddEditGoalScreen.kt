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
import androidx.compose.material3.ButtonDefaults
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
    var expandedTypeDropdown by remember { mutableStateOf(false) }
    val strengthExercises = listOf(
        "Press Banca Plano", "Press Banca Inclinado", "Sentadilla Libre",
        "Sentadilla Hack", "Peso Muerto", "Dominadas", "Press Militar", "Hip Thrust", "Curl Barra"
    ).sorted()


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
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground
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
                    .verticalScroll(rememberScrollState()),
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

                ExposedDropdownMenuBox(
                    expanded = expandedTypeDropdown,
                    onExpandedChange = { expandedTypeDropdown = !expandedTypeDropdown },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextField(
                        value = uiState.targetType.displayname,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tipo de Meta") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTypeDropdown) },
                        modifier = Modifier
                            .menuAnchor()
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

                when (uiState.targetType) {
                    GoalTargetType.STRENGTH_EXERCISE_WEIGHT -> {
                        var strengthExerciseDropdownExpanded by remember { mutableStateOf(false) }

                        ExposedDropdownMenuBox(
                            expanded = strengthExerciseDropdownExpanded,
                            onExpandedChange = { strengthExerciseDropdownExpanded = !strengthExerciseDropdownExpanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TextField(
                                value = uiState.exerciseName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Nombre del Ejercicio") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = strengthExerciseDropdownExpanded) },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = strengthExerciseDropdownExpanded,
                                onDismissRequest = { strengthExerciseDropdownExpanded = false },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                strengthExercises.forEach { exerciseName ->
                                    DropdownMenuItem(
                                        text = { Text(exerciseName) },
                                        onClick = {
                                            viewModel.onExerciseNameChange(exerciseName)
                                            strengthExerciseDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = uiState.targetValue,
                            onValueChange = { viewModel.onTargetValueChange(it) },
                            label = { Text("Peso Objetivo (${uiState.unit})") },
                            placeholder = { Text("0.0") },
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
                    }
                }

                OutlinedTextField(
                    value = uiState.initialValue,
                    onValueChange = { viewModel.onInitialValueChange(it) },
                    label = { Text("Valor Inicial (${uiState.unit}) (Opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("0.0") },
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
                    enabled = !uiState.isSaving,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary
                    )
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(24.dp),
                            color = MaterialTheme.colorScheme.onTertiary
                        )
                    } else {
                        Text(if (uiState.goalId == null) "Crear Meta" else "Actualizar Meta")
                    }
                }
            }
        }
    }
}
