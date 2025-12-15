package com.example.gymprogress.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.gymprogress.R
import com.example.gymprogress.navigation.Screen
import com.example.gymprogress.ui.components.DaySelector
import com.example.gymprogress.ui.components.ExerciseEditCard
import com.example.gymprogress.ui.events.NewSessionEvent
import com.example.gymprogress.ui.viewModel.NewSessionViewModel

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewSessionScreen(
    navController: NavController,
    viewModel: NewSessionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current

    val sessionComposition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.session))
    val sessionRegisterAnimation by animateLottieCompositionAsState(
        composition = sessionComposition,
        iterations = LottieConstants.IterateForever,
        isPlaying = true
    )

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            uri?.let {
                viewModel.onEvent(NewSessionEvent.OnSessionImageSelected(it.toString()))
            }
        }
    )

    val strengthExercises = remember {
        listOf(
            "Press Banca Plano", "Press Banca Inclinado", "Sentadilla Libre",
            "Sentadilla Hack", "Peso Muerto", "Dominadas", "Press Militar", "Hip Thrust", "Curl Barra"
        ).sorted()
    }

    var exerciseDropdownExpanded by remember { mutableStateOf(false) }

    val filteredExercises = if (uiState.newExerciseName.isBlank()) {
        emptyList()
    } else {
        strengthExercises.filter { it.contains(uiState.newExerciseName, ignoreCase = true) }
    }

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nueva Sesión") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.onEvent(NewSessionEvent.OnSaveSession) },
                        enabled = uiState.exercises.isNotEmpty() && !uiState.isLoading
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        } else {
                            Icon(Icons.Default.Save, contentDescription = "Guardar Sesión")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- Sección de Detalles de la Sesión ---
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Detalles de la Sesión", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        
                        DaySelector(
                            selectedDay = uiState.selectedDay,
                            onDaySelected = { day -> viewModel.onEvent(NewSessionEvent.OnDaySelected(day)) }
                        )

                        // --- Selector de Imagen Mejorado ---
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .clickable { imagePickerLauncher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            if (uiState.sessionImageUri == null) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AddAPhoto, 
                                        contentDescription = "Añadir foto",
                                        modifier = Modifier.size(48.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "Añadir Foto de Portada",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "(Opcional)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                }
                            } else {
                                AsyncImage(
                                    model = uiState.sessionImageUri,
                                    contentDescription = "Foto de la sesión",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                // Botón de edición flotante sobre la imagen
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(12.dp)
                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f), CircleShape)
                                        .padding(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Cambiar foto",
                                        modifier = Modifier.size(20.dp),
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = uiState.sessionNotes,
                            onValueChange = { notes -> viewModel.onEvent(NewSessionEvent.OnSessionNotesChanged(notes)) },
                            label = { Text("Notas de la Sesión") },
                            placeholder = { Text("Escribe aquí tus objetivos o comentarios...") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            // --- Sección para Añadir Ejercicio ---
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Añadir Ejercicios", 
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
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
                                label = { Text("Buscar o añadir ejercicio") },
                                modifier = Modifier.fillMaxWidth().menuAnchor(),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() }),
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = exerciseDropdownExpanded) },
                                shape = RoundedCornerShape(12.dp)
                            )
                            ExposedDropdownMenu(
                                expanded = exerciseDropdownExpanded && filteredExercises.isNotEmpty(),
                                onDismissRequest = { exerciseDropdownExpanded = false }
                            ) {
                                filteredExercises.forEach {
                                    DropdownMenuItem(
                                        text = { Text(it) },
                                        onClick = {
                                            viewModel.onEvent(NewSessionEvent.OnExerciseNameChanged(it))
                                            exerciseDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = {
                                keyboardController?.hide()
                                viewModel.onEvent(NewSessionEvent.OnAddExercise)
                            },
                            enabled = uiState.newExerciseName.isNotBlank(),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Añadir Ejercicio")
                        }
                    }
                }
            }

            // --- Título de la Lista de Ejercicios (si no está vacía) ---
            if (uiState.exercises.isNotEmpty()) {
                item {
                    Text(
                        "Ejercicios de la Sesión", 
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            // --- Lista de Ejercicios ---
            items(uiState.exercises, key = { it.id }) { exercise ->
                ExerciseEditCard(
                    exercise = exercise,
                    onNotesChanged = { notes -> viewModel.onEvent(NewSessionEvent.OnExerciseNotesChanged(exercise.id, notes)) },
                    onPhotoAdded = { uri -> viewModel.onEvent(NewSessionEvent.OnExercisePhotoAdded(exercise.id, uri.toString())) },
                    onRemoveExercise = { viewModel.onEvent(NewSessionEvent.OnRemoveExercise(exercise.id)) },
                    onAddSet = { viewModel.onEvent(NewSessionEvent.OnAddSetToExercise(exercise.id)) },
                    onUpdateSet = { setIndex, updatedSet -> viewModel.onEvent(NewSessionEvent.OnUpdateSetInExercise(exercise.id, setIndex, updatedSet)) },
                    onRemoveSet = { setIndex -> viewModel.onEvent(NewSessionEvent.OnRemoveSetFromExercise(exercise.id, setIndex)) },
                    isLoading = uiState.isLoading,
                )
            }

            // --- Estado Vacío con Animación ---
            if (uiState.exercises.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LottieAnimation(
                                composition = sessionComposition,
                                progress = { sessionRegisterAnimation },
                                modifier = Modifier.size(200.dp)
                            )
                            Text(
                                "Empieza añadiendo tu primer ejercicio",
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
