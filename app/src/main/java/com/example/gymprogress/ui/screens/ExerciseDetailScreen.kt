
package com.example.gymprogress.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.gymprogress.domain.model.ExerciseSet
import com.example.gymprogress.ui.events.ExerciseDetailEvent
import com.example.gymprogress.ui.theme.DarkBlue
import com.example.gymprogress.ui.theme.LightBlue
import com.example.gymprogress.ui.theme.MediumBlue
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de Ejercicio", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MediumBlue,
                    titleContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Atrás",
                            tint = Color.White
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(LightBlue)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Sección de foto del equipo
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clickable { imagePickerLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.equipmentPhotoUri == null) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.AddAPhoto,
                                "Añadir foto",
                                tint = MediumBlue,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Añadir foto del equipo",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = MediumBlue
                                )
                            )
                        }
                    } else {
                        AsyncImage(
                            model = uiState.equipmentPhotoUri,
                            contentDescription = "Foto del equipo",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            // Sección para añadir series
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                        .background(LightBlue)
                ) {
                    Text(
                        "Añadir serie",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = DarkBlue,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = uiState.currentRepsInput,
                            onValueChange = { viewModel.onEvent(ExerciseDetailEvent.OnWeightChanged(  it)) },
                            label = { Text("Reps (kg)") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            enabled = !uiState.isLoading,
                            shape = RoundedCornerShape(8.dp)//it
                        )

                        OutlinedTextField(
                            value = uiState.currentWeightInput,
                            onValueChange = { viewModel.onEvent(ExerciseDetailEvent.OnRepsChanged(it)) },//onValueChange = { viewModel.onEvent(ExerciseDetailEvent.OnRepsChanged(it)) },
                            label = { Text("Peso") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            enabled = !uiState.isLoading,
                            shape = RoundedCornerShape(8.dp)
                        )

                        IconButton(
                            onClick = { viewModel.onEvent(ExerciseDetailEvent.OnAddSet) },
                            enabled = uiState.currentWeightInput.isNotBlank() &&
                                    uiState.currentRepsInput.isNotBlank() &&
                                    !uiState.isLoading,
                            modifier = Modifier
                                .background(MediumBlue, RoundedCornerShape(8.dp))
                                .size(48.dp)
                        ) {
                            Icon(
                                Icons.Default.Add,
                                "Añadir serie",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // Sección de notas
            OutlinedTextField(
                value = uiState.notes,
                onValueChange = { viewModel.onEvent(ExerciseDetailEvent.OnNotesChanged(it)) },
                label = { Text("Notas") },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp)),
                maxLines = 3,
                enabled = !uiState.isLoading,
                shape = RoundedCornerShape(12.dp)
            )

            // Mensajes de error
            uiState.errorMessage?.let { error ->
                if (!error.contains("Ejercicio no encontrado") && !error.contains("Error al cargar ejercicio")) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(vertical = 4.dp),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            // Lista de series realizadas
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)

            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                        .background(LightBlue)
                ) {
                    Text(
                        "Series realizadas",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = DarkBlue,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (uiState.sets.isEmpty()) {
                        Text(
                            "Aún no has añadido series.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.Gray
                            ),
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f)
                        ) {
                            items(uiState.sets, key = { it.hashCode() }) { set ->
                                SetItemRow(
                                    set = set,
                                    onRemoveClick = {
                                        viewModel.onEvent(ExerciseDetailEvent.OnRemoveSet(set))
                                    },
                                    enabled = !uiState.isLoading
                                )
                                Divider(color = LightBlue, thickness = 1.dp)
                            }
                        }
                    }
                }
            }

            // Botón de guardar
            Button(
                onClick = { viewModel.onEvent(ExerciseDetailEvent.OnSaveExerciseDetails) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = uiState.sets.isNotEmpty() && !uiState.isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (uiState.isLoading && uiState.exerciseName.isNotEmpty()) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White
                    )
                } else {
                    Text(
                        "Guardar Cambios",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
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
        Text(
            "${set.weight} kg x ${set.reps} reps",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Color.Black
            )
        )
        IconButton(
            onClick = onRemoveClick,
            enabled = enabled,
            modifier = Modifier
                .background(Color(0xFFFFEBEE), RoundedCornerShape(8.dp))
                .size(36.dp)
        ) {
            Icon(
                Icons.Default.Delete,
                "Eliminar serie",
                tint = Color(0xFFD32F2F)
            )
        }
    }
}