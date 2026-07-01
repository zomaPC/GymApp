package com.example.gymprogress.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.airbnb.lottie.compose.*
import com.example.gymprogress.ui.viewmodels.StepsViewModel
import com.example.gymprogress.R.raw.heart
import com.example.gymprogress.ui.components.AnimatedGeminiBackground
import com.example.gymprogress.data.entities.DailyStepsEntity
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StepsScreen(
    navController: NavController,
) {
    val viewModel: StepsViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var permissionRequested by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val heartComposition by rememberLottieComposition(LottieCompositionSpec.RawRes(heart))
    val heartProgress by animateLottieCompositionAsState(
        composition = heartComposition,
        iterations = LottieConstants.IterateForever,
        speed = 1.0f,
        isPlaying = true
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val activityGranted = permissions[Manifest.permission.ACTIVITY_RECOGNITION] ?: false
        val notificationGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions[Manifest.permission.POST_NOTIFICATIONS] ?: false
        } else {
            true
        }

        if (activityGranted && notificationGranted) {
            viewModel.startStepCountingSession()
        }
        permissionRequested = true
    }

    DisposableEffect(Unit) {
        val permissionsToRequest = mutableListOf<String>()
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionsToRequest.add(Manifest.permission.ACTIVITY_RECOGNITION)
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        if (permissionsToRequest.isNotEmpty()) {
            if (!permissionRequested) {
                permissionLauncher.launch(permissionsToRequest.toTypedArray())
            }
        } else {
            viewModel.startStepCountingSession()
        }
        onDispose { }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedGeminiBackground()

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Contador de Pasos", color = MaterialTheme.colorScheme.onBackground) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                        navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                        actionIconContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    if (!uiState.sensorAvailable) {
                        Text(
                            text = "Sensor de pasos no disponible o permiso denegado.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACTIVITY_RECOGNITION
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { 
                            val perms = mutableListOf(Manifest.permission.ACTIVITY_RECOGNITION)
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                perms.add(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            permissionLauncher.launch(perms.toTypedArray()) 
                        }) {
                            Text("Otorgar Permiso")
                        }
                    }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            LottieAnimation(
                                composition = heartComposition,
                                progress = { heartProgress },
                                modifier = Modifier.size(180.dp)
                            )
                            Text(
                                text = "Pasos en esta sesión:",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${uiState.currentSessionSteps}",
                                fontSize = 64.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Button(
                                onClick = {
                                    viewModel.saveManualSteps(uiState.currentSessionSteps)
                                    viewModel.startStepCountingSession()
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Pasos guardados en el día")
                                    }
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Guardar pasos de sesión")
                            }
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Total de Hoy",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            
                            val progress = (uiState.todaySteps.toFloat() / uiState.dailyGoal.toFloat()).coerceIn(0f, 1f)
                            val isGoalReached = uiState.todaySteps >= uiState.dailyGoal
                            
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 16.dp)) {
                                CircularProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.size(140.dp),
                                    strokeWidth = 10.dp,
                                    color = if (isGoalReached) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                                )
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${uiState.todaySteps}",
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isGoalReached) Color(0xFF4CAF50) else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "/ ${uiState.dailyGoal}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (isGoalReached) {
                                Text(
                                    text = "¡Meta cumplida! 🏆",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFF4CAF50),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            var showManualDialog by remember { mutableStateOf(false) }
                            OutlinedButton(onClick = { showManualDialog = true }, modifier = Modifier.fillMaxWidth()) {
                                Text("Añadir manualmente")
                            }
                            
                            if (showManualDialog) {
                                var stepsInput by remember { mutableStateOf("") }
                                AlertDialog(
                                    onDismissRequest = { showManualDialog = false },
                                    title = { Text("Añadir Pasos") },
                                    text = {
                                        OutlinedTextField(
                                            value = stepsInput,
                                            onValueChange = { stepsInput = it.filter { char -> char.isDigit() } },
                                            label = { Text("Número de pasos") },
                                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                                        )
                                    },
                                    confirmButton = {
                                        TextButton(onClick = {
                                            val s = stepsInput.toIntOrNull() ?: 0
                                            viewModel.saveManualSteps(s)
                                            showManualDialog = false
                                        }) { Text("Añadir") }
                                    },
                                    dismissButton = {
                                        TextButton(onClick = { showManualDialog = false }) { Text("Cancelar") }
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Historial de Pasos",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Start
                    )
                }

                if (uiState.stepsHistory.isEmpty()) {
                    item {
                        Text("No hay registros previos", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    items(uiState.stepsHistory) { record ->
                        StepHistoryItem(record, onDelete = { viewModel.deleteStepsRecord(record) })
                    }
                }
            }
        }
    }
}

@Composable
fun StepHistoryItem(record: com.example.gymprogress.data.entities.DailyStepsEntity, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                val dateText = try {
                    LocalDate.parse(record.date).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
                } catch (e: Exception) { record.date }
                
                Text(text = dateText, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(text = "${record.steps} pasos", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun DotLottieAnimation(modifier: Modifier, src: String, autoplay: Boolean, loop: Boolean) {
    TODO("Not yet implemented")
}
