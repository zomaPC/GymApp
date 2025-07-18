package com.example.gymprogress.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column // Se usará dentro de items del LazyColumn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer // Necesario si lo usamos
import androidx.compose.foundation.layout.ExperimentalLayoutApi // IMPORTANTE
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height // Necesario si lo usamos
import androidx.compose.foundation.layout.imePadding // IMPORTANTE
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn // IMPORTANTE
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.gymprogress.ui.components.DaySelector
import com.example.gymprogress.ui.components.ExerciseEditCard
import com.example.gymprogress.ui.events.NewSessionEvent
import com.example.gymprogress.ui.theme.AccentBlue
import com.example.gymprogress.ui.theme.DarkBlue
import com.example.gymprogress.ui.theme.LightBlue
import com.example.gymprogress.ui.theme.MediumBlue
import com.example.gymprogress.ui.viewModel.NewSessionViewModel



@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class) // Añadir ExperimentalLayoutApi
@Composable
fun NewSessionScreen(
    navController: NavController,
    viewModel: NewSessionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            navController.popBackStack()
            // Considera añadir viewModel.resetSaveSuccessState() o similar
            // para evitar que navegue de nuevo si la pantalla se recompone.
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding() // Se aplica al Scaffold para que el BottomBar no se solape con la barra de navegación
            // .imePadding() // QUITAMOS imePadding() del Scaffold. Se aplicará al LazyColumn interno.
            .background(LightBlue),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Nueva Sesión",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = Color.White
                        )
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MediumBlue,
                    titleContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            "Volver",
                            tint = Color.White
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface( // El BottomBar no debería ser afectado por imePadding de la lista principal
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                color = Color.White,
                tonalElevation = 16.dp
            ) {
                Button(
                    onClick = { viewModel.onEvent(NewSessionEvent.OnSaveSession) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    enabled = uiState.exercises.isNotEmpty() && !uiState.isLoading && uiState.newExerciseName.isBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkBlue,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (uiState.isLoading && !uiState.saveSuccess) { // Mejor mostrar el loader solo mientras isLoading es true
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White
                        )
                    } else {
                        Text(
                            "Guardar Sesión",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    ) { innerPaddingScaffold -> // Este padding es del Scaffold (para TopAppBar y BottomBar)

        LazyColumn( // <--- AQUÍ ESTÁ EL CAMBIO PRINCIPAL
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPaddingScaffold) // 1. Aplica el padding del Scaffold
                .imePadding()                  // 2. Aplica el padding para el TECLADO
                .padding(horizontal = 16.dp),  // 3. Padding horizontal para el contenido
            verticalArrangement = Arrangement.spacedBy(16.dp), // Espacio vertical entre items del LazyColumn
            contentPadding = PaddingValues(vertical = 8.dp) // Padding vertical DENTRO del LazyColumn (arriba y abajo)
        ) {
            // ITEM 1: Título "Crear Nueva Sesión"
            item {
                Text(
                    "Crear Nueva Sesión",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = DarkBlue,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            // ITEM 2: Selector de día
            item {
                DaySelector(
                    selectedDay = uiState.selectedDay,
                    onDaySelected = { day -> viewModel.onEvent(NewSessionEvent.OnDaySelected(day)) },
                )
            }

            // ITEM 3: Notas de la sesión
            item {
                OutlinedTextField(
                    value = uiState.sessionNotes,
                    onValueChange = { notes ->
                        viewModel.onEvent(NewSessionEvent.OnSessionNotesChanged(notes))
                    },
                    label = { Text("Notas de la Sesión (Opcional)") },
                    modifier = Modifier
                        .fillMaxWidth()
                    // .clip(RoundedCornerShape(12.dp)) // El clip no es tan necesario aquí si el fondo del textfield es transparente
                    ,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp) // La forma sí es buena
                )
            }

            // ITEM 4: Card para añadir nuevo ejercicio
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                            .background(LightBlue),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                        OutlinedTextField(
                            value = uiState.newExerciseName,
                            onValueChange = { name ->
                                viewModel.onEvent(NewSessionEvent.OnExerciseNameChanged(name))
                            },
                            label = { Text("Nombre del Ejercicio") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Button(
                            onClick = { viewModel.onEvent(NewSessionEvent.OnAddExercise) },
                            enabled = uiState.newExerciseName.isNotBlank() && !uiState.isLoading,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentBlue,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Añadir Ejercicio")
                        }
                    }
                }
            }

            // ITEM 5: Cabecera para "Ejercicios Añadidos" (si hay ejercicios)
            if (uiState.exercises.isNotEmpty()) {
                item {
                    Text(
                        "Ejercicios Añadidos:",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = DarkBlue,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            // ITEMS 6+: Lista de ExerciseEditCard
            // Ya no necesitas un LazyColumn anidado, el padre es LazyColumn
            itemsIndexed(
                items = uiState.exercises,
                key = { _, exercise -> exercise.id }
            ) { _, exercise ->
                ExerciseEditCard(
                    exercise = exercise,
                    onNotesChanged = { notes ->
                        viewModel.onEvent(NewSessionEvent.OnExerciseNotesChanged(exercise.id, notes))
                    },
                    onPhotoAdded = { uri ->
                        viewModel.onEvent(NewSessionEvent.OnExercisePhotoAdded(exercise.id, uri.toString()))
                    },
                    onRemoveExercise = {
                        viewModel.onEvent(NewSessionEvent.OnRemoveExercise(exercise.id))
                    },
                    onAddSet = {
                        viewModel.onEvent(NewSessionEvent.OnAddSetToExercise(exercise.id))
                    },
                    onUpdateSet = { setIndex, updatedSet ->
                        viewModel.onEvent(NewSessionEvent.OnUpdateSetInExercise(exercise.id, setIndex, updatedSet))
                    },
                    onRemoveSet = { setIndex ->
                        viewModel.onEvent(NewSessionEvent.OnRemoveSetFromExercise(exercise.id, setIndex))
                    },
                    isLoading = uiState.isLoading // Considera si este isLoading es por ejercicio o general
                )
            }

            // ITEM (condicional): Mensaje si no hay ejercicios
            if (uiState.exercises.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            // .weight(1f) // No se usa .weight() en items de LazyColumn
                            .fillMaxWidth()
                            .padding(vertical = 24.dp) // Añade un poco de padding vertical
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Aún no has añadido ejercicios.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.Gray
                            ),
                            modifier = Modifier.padding(16.dp) // Padding dentro del Box
                        )
                    }
                }
            }

            // ITEM (condicional): Mensaje de error
            if (uiState.errorMessage != null) {
                item {
                    Text(
                        text = uiState.errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        // modifier = Modifier.padding(top = 8.dp) // El spacedBy del LazyColumn ya da espacio
                    )
                }
            }

            // ITEM Espaciador Opcional al final (si el BottomBar es muy alto y quieres asegurar que todo se vea)
            // item {
            //     Spacer(modifier = Modifier.height(16.dp)) // O ajusta según sea necesario
            // }
        }
    }
}
