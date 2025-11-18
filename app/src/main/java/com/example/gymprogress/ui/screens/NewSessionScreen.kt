package com.example.gymprogress.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.gymprogress.ui.components.DaySelector
import com.example.gymprogress.ui.components.ExerciseEditCard
import com.example.gymprogress.ui.events.NewSessionEvent
import com.example.gymprogress.ui.theme.DarkBlue
import com.example.gymprogress.ui.viewModel.NewSessionViewModel
import com.example.gymprogress.R.raw.session
import com.example.gymprogress.ui.components.SpacerVertical

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NewSessionScreen(
    navController: NavController,
    viewModel: NewSessionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current
    val sessionComposition by rememberLottieComposition(LottieCompositionSpec.RawRes(session))
    val sessionRegisterAnimation by animateLottieCompositionAsState(
        composition = sessionComposition,
        iterations = LottieConstants.IterateForever,
        speed = 1.0f,
        isPlaying = true

    )

    val strengthExercises = listOf(
        "Press Banca Plano", "Press Banca Inclinado", "Sentadilla Libre",
        "Sentadilla Hack", "Peso Muerto", "Dominadas", "Press Militar", "Hip Thrust", "Curl Barra"
    ).sorted()

    var exerciseDropdownExpanded by remember { mutableStateOf(false) }

    val filteredExercises = if (uiState.newExerciseName.isBlank()) {
        emptyList()
    } else {
        strengthExercises.filter {
            it.contains(uiState.newExerciseName, ignoreCase = true)
        }
    }

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            navController.popBackStack()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Nueva Sesión",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground
                ),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.onEvent(NewSessionEvent.OnSaveSession) },
                        enabled = uiState.exercises.isNotEmpty() && !uiState.isLoading,
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        } else {
                            Icon(
                                Icons.Default.Save,
                                contentDescription = "Guardar Sesión",
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)),
                color = Color.White,
                tonalElevation = 16.dp
            ) {

            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Sección de información básica
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        "Crear Nueva Sesión",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = DarkBlue,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    DaySelector(
                        selectedDay = uiState.selectedDay,
                        onDaySelected = { day ->
                            viewModel.onEvent(NewSessionEvent.OnDaySelected(day))
                        }
                    )

                    OutlinedTextField(
                        value = uiState.sessionNotes,
                        onValueChange = { notes ->
                            viewModel.onEvent(NewSessionEvent.OnSessionNotesChanged(notes))
                        },
                        label = { Text("Notas de la Sesión (Opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3,
                        shape = MaterialTheme.shapes.medium
                    )
                }

                // Sección para añadir ejercicios
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column(
                        modifier = Modifier.padding(2.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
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
                                label = { Text("Nombre del Ejercicio") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        keyboardController?.hide()
                                        if (uiState.newExerciseName.isNotBlank()) {
                                            viewModel.onEvent(NewSessionEvent.OnAddExercise)
                                        }
                                    }
                                ),
                                shape = MaterialTheme.shapes.medium,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = exerciseDropdownExpanded) }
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
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text("Añadir Ejercicio")
                        }
                    }
                }

                // Lista de ejercicios
                if (uiState.exercises.isNotEmpty()) {
                    Text(
                        "Ejercicios Añadidos",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = DarkBlue,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                    )

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(
                            items = uiState.exercises,
                            key = { exercise -> exercise.id }
                        ) { exercise ->
                            ExerciseEditCard(
                                exercise = exercise,
                                onNotesChanged = { notes ->
                                    viewModel.onEvent(
                                        NewSessionEvent.OnExerciseNotesChanged(
                                            exercise.id,
                                            notes
                                        )
                                    )
                                },
                                onPhotoAdded = { uri ->
                                    viewModel.onEvent(
                                        NewSessionEvent.OnExercisePhotoAdded(
                                            exercise.id,
                                            uri.toString()
                                        )
                                    )
                                },
                                onRemoveExercise = {
                                    viewModel.onEvent(NewSessionEvent.OnRemoveExercise(exercise.id))
                                },
                                onAddSet = {
                                    viewModel.onEvent(NewSessionEvent.OnAddSetToExercise(exercise.id))
                                },
                                onUpdateSet = { setIndex, updatedSet ->
                                    viewModel.onEvent(
                                        NewSessionEvent.OnUpdateSetInExercise(
                                            exercise.id,
                                            setIndex,
                                            updatedSet
                                        )
                                    )
                                },
                                onRemoveSet = { setIndex ->
                                    viewModel.onEvent(
                                        NewSessionEvent.OnRemoveSetFromExercise(
                                            exercise.id,
                                            setIndex
                                        )
                                    )
                                },
                                isLoading = uiState.isLoading,
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "Añade tu primer ejercicio para empezar",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.padding(bottom = 16.dp) // Espacio entre texto y animación
                            )
                            LottieAnimation(

                                composition = sessionComposition,
                                progress = { sessionRegisterAnimation },
                                modifier = Modifier.size(200.dp)
                            )
                        }
                    }
                    }
                }
            }
        }
    }

