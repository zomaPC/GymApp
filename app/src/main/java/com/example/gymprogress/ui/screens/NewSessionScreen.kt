package com.example.gymprogress.ui.screens

import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.gymprogress.ui.components.AnimatedGeminiBackground
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.gymprogress.R
import com.example.gymprogress.ui.components.DaySelector
import com.example.gymprogress.ui.components.ModernExerciseCard
import com.example.gymprogress.ui.components.SessionHeader
import com.example.gymprogress.ui.events.NewSessionEvent
import com.example.gymprogress.ui.viewModel.NewSessionViewModel
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.unit.sp

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewSessionScreen(
    navController: NavController,
    sourceSessionId: String? = null,
    initialNotes: String? = null,
    viewModel: NewSessionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val keyboardController = LocalSoftwareKeyboardController.current
    var showAiRoutineDialog by remember { mutableStateOf(false) }

    // Animación Lottie
    val sessionComposition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.session))
    val sessionRegisterAnimation by animateLottieCompositionAsState(
        composition = sessionComposition,
        iterations = LottieConstants.IterateForever,
        isPlaying = true
    )

    // Selector de Imagen
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            uri?.let {
                viewModel.onEvent(NewSessionEvent.OnSessionImageSelected(it.toString()))
            }
        }
    )

    // Lista de Ejercicios Sugeridos
    val strengthExercises = remember {
        listOf(
            "Press Banca Plano", "Press Banca Inclinado", "Sentadilla Libre",
            "Sentadilla Hack", "Peso Muerto", "Dominadas", "Press Militar",
            "Hip Thrust", "Curl Barra", "Fondos", "Remo con Barra"
        ).sorted()
    }

    var exerciseDropdownExpanded by remember { mutableStateOf(false) }

    val filteredExercises = if (uiState.newExerciseName.isBlank()) {
        emptyList()
    } else {
        strengthExercises.filter {
            it.contains(uiState.newExerciseName, ignoreCase = true)
        }
    }

    // Efectos
    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            navController.popBackStack()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedGeminiBackground()

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        if (sourceSessionId != null) {
                            AssistChip(
                                onClick = { },
                                label = {
                                    Text(
                                        "Basado en plantilla",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                                )
                            )
                        } else {
                            Text("Nueva Sesión", color = MaterialTheme.colorScheme.onBackground)
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { navController.popBackStack() }
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    },
                    actions = {
                        if (uiState.aiRoutineRawText != null) {
                            IconButton(onClick = { showAiRoutineDialog = true }) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Ver Rutina IA",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            },
            bottomBar = {
                if (uiState.exercises.isNotEmpty() || !uiState.isLoading) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shadowElevation = 8.dp,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                    ) {
                        Button(
                            onClick = { viewModel.onEvent(NewSessionEvent.OnSaveSession) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            enabled = uiState.exercises.isNotEmpty() && !uiState.isLoading
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(Icons.Default.Save, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Guardar Sesión",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                if (uiState.isLoading && uiState.exercises.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        item {
                            SessionHeader(
                                selectedDay = uiState.selectedDay,
                                imageUri = uiState.sessionImageUri,
                                onImageClick = { imagePickerLauncher.launch("image/*") },
                                onDayClick = { }
                            )
                        }

                        if (sourceSessionId != null) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .padding(top = 16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.Info,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Esta sesión se ha creado a partir de una plantilla.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            if (uiState.aiRoutineRawText != null) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                        .clickable { showAiRoutineDialog = true },
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                "Rutina IA disponible",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                "Toca para ver el plan completo",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            DaySelector(
                                selectedDay = uiState.selectedDay,
                                onDaySelected = {
                                    viewModel.onEvent(NewSessionEvent.OnDaySelected(it))
                                },
                                modifier = Modifier.padding(16.dp)
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = uiState.sessionNotes,
                                onValueChange = {
                                    viewModel.onEvent(NewSessionEvent.OnSessionNotesChanged(it))
                                },
                                label = { Text("Objetivo de hoy") },
                                placeholder = { Text("Ej: Enfocarse en la técnica...") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .padding(bottom = 8.dp),
                                shape = RoundedCornerShape(12.dp),
                                textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                )
                            )
                        }

                        item {
                            Text(
                                text = "Ejercicios",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
                            )
                        }

                        item {
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 16.dp)
                                    .padding(bottom = 8.dp)
                            ) {
                                ExposedDropdownMenuBox(
                                    expanded = exerciseDropdownExpanded && filteredExercises.isNotEmpty(),
                                    onExpandedChange = { exerciseDropdownExpanded = !exerciseDropdownExpanded },
                                ) {
                                    OutlinedTextField(
                                        value = uiState.newExerciseName,
                                        onValueChange = {
                                            viewModel.onEvent(NewSessionEvent.OnExerciseNameChanged(it))
                                            exerciseDropdownExpanded = true
                                        },
                                        placeholder = { Text("Buscar o añadir ejercicio") },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.Search,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        },
                                        trailingIcon = {
                                            IconButton(
                                                onClick = {
                                                    if (uiState.newExerciseName.isNotBlank()) {
                                                        viewModel.onEvent(NewSessionEvent.OnAddExercise)
                                                        keyboardController?.hide()
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    Icons.Default.Add,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor(),
                                        shape = RoundedCornerShape(24.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            unfocusedBorderColor = Color.Transparent,
                                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                                            unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                                            focusedContainerColor = MaterialTheme.colorScheme.surface
                                        ),
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                        keyboardActions = KeyboardActions(
                                            onDone = {
                                                if(uiState.newExerciseName.isNotBlank()) {
                                                    viewModel.onEvent(NewSessionEvent.OnAddExercise)
                                                }
                                                keyboardController?.hide()
                                            }
                                        )
                                    )

                                    ExposedDropdownMenu(
                                        expanded = exerciseDropdownExpanded && filteredExercises.isNotEmpty(),
                                        onDismissRequest = { exerciseDropdownExpanded = false }
                                    ) {
                                        filteredExercises.forEach { exerciseName ->
                                            DropdownMenuItem(
                                                text = { Text(exerciseName) },
                                                onClick = {
                                                    viewModel.onEvent(NewSessionEvent.OnExerciseNameChanged(exerciseName))
                                                    viewModel.onEvent(NewSessionEvent.OnAddExercise)
                                                    exerciseDropdownExpanded = false
                                                    keyboardController?.hide()
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (uiState.exercises.isNotEmpty()) {
                            items(uiState.exercises, key = { it.id }) { exercise ->
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 16.dp)
                                        .padding(vertical = 8.dp)
                                ) {
                                    ModernExerciseCard(
                                        exercise = exercise,
                                        onAddSet = {
                                            viewModel.onEvent(
                                                NewSessionEvent.OnAddSetToExercise(exercise.id)
                                            )
                                        },
                                        onUpdateSet = { index, set ->
                                            viewModel.onEvent(
                                                NewSessionEvent.OnUpdateSetInExercise(
                                                    exercise.id,
                                                    index,
                                                    set
                                                )
                                            )
                                        },
                                        onRemoveSet = { index ->
                                            viewModel.onEvent(
                                                NewSessionEvent.OnRemoveSetFromExercise(exercise.id, index)
                                            )
                                        },
                                        onRemoveExercise = {
                                            viewModel.onEvent(
                                                NewSessionEvent.OnRemoveExercise(exercise.id)
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        if (uiState.exercises.isEmpty() && !uiState.isLoading) {
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    LottieAnimation(
                                        composition = sessionComposition,
                                        progress = { sessionRegisterAnimation },
                                        modifier = Modifier.size(200.dp)
                                    )
                                    Text(
                                        text = "Empieza tu rutina añadiendo un ejercicio",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAiRoutineDialog && uiState.aiRoutineRawText != null) {
        AlertDialog(
            onDismissRequest = { showAiRoutineDialog = false },
            confirmButton = {
                TextButton(onClick = { showAiRoutineDialog = false }) {
                    Text("Cerrar")
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Guía de Rutina IA")
                }
            },
            text = {
                Column {
                    Text(
                        "Usa esta guía mientras registras tu entrenamiento. He extraído los ejercicios por ti.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.padding(16.dp).heightIn(max = 400.dp)) {
                            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                SelectionContainer {
                                    Text(
                                        text = uiState.aiRoutineRawText!!,
                                        style = MaterialTheme.typography.bodyMedium,
                                        lineHeight = 22.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        )
    }
}
