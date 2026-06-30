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
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.gymprogress.ui.viewmodels.StepsViewModel
import com.example.gymprogress.R.raw.heart
import com.example.gymprogress.ui.components.AnimatedGeminiBackground
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.Color


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StepsScreen(
    navController: NavController,
) {
    val viewModel: StepsViewModel = hiltViewModel()
    val currentSessionSteps by viewModel.currentSessionSteps.collectAsStateWithLifecycle()
    val sensorAvailable by viewModel.sensorAvailable.collectAsStateWithLifecycle()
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
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            viewModel.startStepCountingSession()
        }
        permissionRequested = true
    }

    DisposableEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            if (!permissionRequested) {
                permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
            }
        } else {
            viewModel.startStepCountingSession()
        }
        onDispose {
            viewModel.stopStepCountingSession()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Fondo animado estilo Gemini
        AnimatedGeminiBackground()

        Scaffold(
            containerColor = Color.Transparent, // Fondo transparente para ver la animación
            topBar = {
                TopAppBar(
                    title = { Text("Contador de Pasos", color = MaterialTheme.colorScheme.onBackground) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                        navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                        actionIconContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (!sensorAvailable) {
                    Text(
                        text = "Sensor de pasos no disponible o permiso de reconocimiento de actividad denegado.",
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
                        Button(onClick = { permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION) }) {
                            Text("Otorgar Permiso")
                        }
                    }
                } else {
                    // Animación Lottie
                    LottieAnimation(
                        composition = heartComposition,
                        progress = { heartProgress },
                        modifier = Modifier.size(200.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Pasos en esta sesión:",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground // Texto adaptable
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "$currentSessionSteps",
                        fontSize = 72.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(onClick = {
                        viewModel.startStepCountingSession()
                        scope.launch {
                            snackbarHostState.showSnackbar("Conteo reiniciado")
                        }
                    }) {
                        Text("Reiniciar Conteo")
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                    Text(
                        text = "El conteo se reinicia cada vez que entras a esta pantalla y solo cuenta mientras la app está abierta en esta sección.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant // Texto adaptable
                    )
                }
            }
        }
    }
}

@Composable
fun DotLottieAnimation(modifier: Modifier, src: String, autoplay: Boolean, loop: Boolean) {
    TODO("Not yet implemented")
}
