package com.example.gymprogress.ui.screens

import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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

    Scaffold(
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
                        Text("Nueva Sesión")
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        bottomBar = {
            // Solo mostramos la barra si hay ejercicios (o si quieres que siempre esté visible pero deshabilitada)
            if (uiState.exercises.isNotEmpty() || !uiState.isLoading) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 8.dp, // Sombra para separarlo del contenido
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Button(
                        onClick = { viewModel.onEvent(NewSessionEvent.OnSaveSession) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(56.dp), // Altura cómoda para el dedo
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        // Habilitado solo si hay ejercicios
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
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (uiState.isLoading && uiState.exercises.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(paddingValues),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    // 1. HEADER
                    item {
                        SessionHeader(
                            selectedDay = uiState.selectedDay,
                            imageUri = uiState.sessionImageUri,
                            onImageClick = { imagePickerLauncher.launch("image/*") },
                            onDayClick = { /* Lógica opcional */ }
                        )
                    }

                    // Banner informativo (si es plantilla)
                    if (sourceSessionId != null) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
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

                    // 2. SELECTOR DE DÍA
                    item {
                        DaySelector(
                            selectedDay = uiState.selectedDay,
                            onDaySelected = {
                                viewModel.onEvent(NewSessionEvent.OnDaySelected(it))
                            },
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                    // 3. NOTAS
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
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            )
                        )
                    }

                    // 4. TÍTULO DE EJERCICIOS
                    item {
                        Text(
                            text = "Ejercicios",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(
                                start = 16.dp,
                                top = 16.dp,
                                bottom = 8.dp
                            )
                        )
                    }

                    // 5. BARRA DE BÚSQUEDA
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
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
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

                    // 6. LISTA DE EJERCICIOS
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

                    // 7. ESTADO VACÍO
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