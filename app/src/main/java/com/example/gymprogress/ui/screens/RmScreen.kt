package com.example.gymprogress.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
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
        modifier = modifier.background(MaterialTheme.colorScheme.background),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(state.screenTitle),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                ),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Surface(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp),
            tonalElevation = 2.dp,
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                OutlinedTextField(
                    value = state.weightInput,
                    onValueChange = {
                        rmCalculationViewModel.onEven(RmCalculationScreenEvent.OnWeightChange(it))
                    },
                    label = { Text("Peso levantado (kg)") },

                    )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = state.repsInput,
                    onValueChange = { rmCalculationViewModel.onEven(RmCalculationScreenEvent.OnRepsChange(it)) },
                    label = { Text("Repeticiones realizadas") },

                    )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        rmCalculationViewModel.onEven(RmCalculationScreenEvent.OnCalculateClick)
                    },

                    ) {
                    Text("Calcular 1RM")
                }
                Spacer(modifier = Modifier.height(16.dp))

                if (state.hasCalculated) {
                    Text("Fórmula Brzycki: ${state.oneRmResult.brzycki} kg")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Fórmula Epley: ${state.oneRmResult.epley} kg")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Fórmula O'Conner: ${state.oneRmResult.oConner} kg")
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("1RM Promedio Estimado: ${state.oneRmResult.average} kg", style = MaterialTheme.typography.titleMedium)
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = stringResource(state.header, state.oneRmResult.average),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                WarmUpProtocolTable(
                    warmUpSets = state.tableRows,
                    headers = context.resources.getStringArray(state.tableHeaders).toList()

                )
            }
        }
    }
}