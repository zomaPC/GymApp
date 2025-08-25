package com.example.gymprogress.ui.screens // O tu paquete

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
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
import com.example.gymprogress.ui.viewmodels.StepsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StepsScreen(
    navController: NavController, // Si la necesitas para algo más
    viewModel: StepsViewModel = hiltViewModel()
) {
    val currentSessionSteps by viewModel.currentSessionSteps.collectAsStateWithLifecycle()
    val sensorAvailable by viewModel.sensorAvailable.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Estado para saber si ya hemos solicitado el permiso
    var permissionRequested by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Permiso concedido, intenta iniciar el sensor de nuevo (el ViewModel lo reevaluará)
            viewModel.startStepCountingSession() // O una función que reintente la inicialización del sensor
        } else {
            // Permiso denegado. Muestra un mensaje al usuario.
            // Puedes usar un Snackbar o un Text en la pantalla.
        }
        permissionRequested = true // Marcar que ya se intentó
    }

    // Efecto para iniciar y detener el conteo cuando la pantalla entra/sale de la composición
    LaunchedEffect(Unit) { // Se ejecuta una vez cuando el Composable entra en la composición
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            if (!permissionRequested) { // Solo pedir una vez automáticamente al entrar
                permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
            }
        } else {
            // Permiso ya concedido o no necesario (versión < Q)
            viewModel.startStepCountingSession()
        }

     //   onDispose { // Se ejecuta cuando el Composable sale de la composición
            viewModel.stopStepCountingSession()
     //   }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Contador de Pasos") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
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
                Text(
                    text = "Pasos en esta sesión:",
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "$currentSessionSteps",
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = "El conteo se reinicia cada vez que entras a esta pantalla y solo cuenta mientras la app está abierta en esta sección.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
