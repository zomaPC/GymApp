package com.example.gymprogress.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.gymprogress.ui.components.WarmUpProtocolTable
import com.example.gymprogress.ui.viewModel.rmcalculation.RmCalculationScreenEvent
import com.example.gymprogress.ui.viewModel.rmcalculation.RmCalculationViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RmScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    rmCalculationViewModel: RmCalculationViewModel = hiltViewModel()
) {
    val state = rmCalculationViewModel.state.collectAsStateWithLifecycle().value
    val context = LocalContext.current

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(state.screenTitle)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Card para la entrada de datos
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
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
                        onClick = { rmCalculationViewModel.onEven(RmCalculationScreenEvent.OnCalculateClick) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Calcular 1RM")
                    }
                }
            }

            // Card para los resultados, solo si se ha calculado
            if (state.hasCalculated) {
                Spacer(modifier = Modifier.height(24.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Estimación de 1RM", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Fórmula Brzycki: ${state.oneRmResult.brzycki} kg")
                        Text("Fórmula Epley: ${state.oneRmResult.epley} kg")
                        Text("Fórmula O'Conner: ${state.oneRmResult.oConner} kg")
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("1RM Promedio Estimado: ${state.oneRmResult.average} kg", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Tabla de protocolo de calentamiento
            Text(
                text = stringResource(state.header, state.oneRmResult.average),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            WarmUpProtocolTable(
                warmUpSets = state.tableRows,
                headers = context.resources.getStringArray(state.tableHeaders).toList(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}