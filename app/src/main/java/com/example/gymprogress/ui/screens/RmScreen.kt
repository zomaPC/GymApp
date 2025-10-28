package com.example.gymprogress.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.gymprogress.ui.components.WarmUpProtocolTable
import com.example.gymprogress.ui.modelsUi.WarmUpSet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RmScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val oneRepMax = 100 // Valor por defecto
    val warmUpSets = listOf(
        WarmUpSet("1", "${(oneRepMax * 0.2).toInt()} (solo barra)", "10-12", "60 s", "Calentamiento ligero"),
        WarmUpSet("2", "${(oneRepMax * 0.4).toInt()}", "8", "90 s", "Enfoque en la técnica"),
        WarmUpSet("3", "${(oneRepMax * 0.6).toInt()}", "5", "120 s", "Aumenta la intensidad"),
        WarmUpSet("4", "${(oneRepMax * 0.8).toInt()}", "3", "180 s", "Peso considerable"),
        WarmUpSet("5", "${(oneRepMax * 0.9).toInt()}", "1", "240 s", "Aproximación final")
    )

    Scaffold(
        modifier = modifier.background(MaterialTheme.colorScheme.background),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Cálculo de 1RM",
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
                Text(
                    text = "Protocolo de Calentamiento para tu 1RM de $oneRepMax kg",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                WarmUpProtocolTable(warmUpSets = warmUpSets)
            }
        }
    }
}