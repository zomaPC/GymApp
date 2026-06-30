package com.example.gymprogress.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.gymprogress.R.raw.weightlifting
import com.example.gymprogress.ui.components.BilboMethodCard
import com.example.gymprogress.ui.components.IntensityTable
import com.example.gymprogress.ui.components.WarmUpProtocolTable
import com.example.gymprogress.ui.components.AnimatedGeminiBackground
import com.example.gymprogress.ui.viewModel.rmcalculation.RmCalculationScreenEvent
import com.example.gymprogress.ui.viewModel.rmcalculation.RmCalculationViewModel
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RmScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    rmCalculationViewModel: RmCalculationViewModel = hiltViewModel()
) {
    val state = rmCalculationViewModel.state.collectAsStateWithLifecycle().value
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current // Obtenemos el controlador
    
    //lottie
    val weightliftingComposition by rememberLottieComposition(LottieCompositionSpec.RawRes(weightlifting))
    val weightlifting by animateLottieCompositionAsState(
        composition = weightliftingComposition,
        iterations = LottieConstants.IterateForever,
        speed = 1.0f,
        isPlaying = true
    )

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedGeminiBackground()

        Scaffold(
            modifier = modifier,
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(state.screenTitle),
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    )
                            },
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
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(0.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        OutlinedTextField(
                            value = state.weightInput,
                            onValueChange = { rmCalculationViewModel.onEven(RmCalculationScreenEvent.OnWeightChange(it)) },
                            label = { Text("Peso levantado (kg)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = state.repsInput,
                            onValueChange = { rmCalculationViewModel.onEven(RmCalculationScreenEvent.OnRepsChange(it)) },
                            label = { Text("Repeticiones realizadas") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { 
                                keyboardController?.hide() // Ocultamos el teclado
                                rmCalculationViewModel.onEven(RmCalculationScreenEvent.OnCalculateClick) 
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Calcular 1RM y Rutinas")
                        }
                        // Centramos la animación
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            LottieAnimation(
                                composition = weightliftingComposition,
                                progress = { weightlifting },
                                modifier = Modifier.size(200.dp)
                            )
                        }
                    }
                }

                if (state.hasCalculated) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Estimación de 1RM", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Fórmula Brzycki: ${state.oneRmResult.brzycki} kg", color = MaterialTheme.colorScheme.onSurface)
                            Text("Fórmula Epley: ${state.oneRmResult.epley} kg", color = MaterialTheme.colorScheme.onSurface)
                            Text("Fórmula O'Conner: ${state.oneRmResult.oConner} kg", color = MaterialTheme.colorScheme.onSurface)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("1RM Promedio Estimado: ${state.oneRmResult.average} kg", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    state.bilboRoutine?.let {
                        BilboMethodCard(routine = it)
                    }

                    if (state.intensityZones.isNotEmpty()) {
                        Text(
                            text = "Zonas de Entrenamiento Sugeridas",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        state.intensityZones.forEach { (objective, zones) ->
                            IntensityTable(objective = objective, zones = zones)
                        }
                    }

                    Text(
                        text = stringResource(state.header, state.oneRmResult.average),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    WarmUpProtocolTable(
                        warmUpSets = state.tableRows,
                        headers = context.resources.getStringArray(state.tableHeaders).toList(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}