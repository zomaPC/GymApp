package com.example.gymprogress.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.gymprogress.navigation.Screen
import com.example.gymprogress.ui.components.GoalsScreenContent
import com.example.gymprogress.ui.viewModel.GoalViewModel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton // Para los botones del diálogo
import androidx.compose.runtime.mutableStateOf // Para el estado del diálogo
import androidx.compose.runtime.remember // Para recordar el estado
import androidx.compose.runtime.setValue // Para el delegate by
import com.example.gymprogress.ui.components.DeleteConfirmationDialog


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreen( // Eliminado "Screen." del nombre de la función si es un Composable
    navController: NavController,
    viewModel: GoalViewModel = hiltViewModel()
) {

    var goalIdToDelete by remember { mutableStateOf<Long?>(null) }
    var showDeleteConfirmationDialog by remember { mutableStateOf(false) }
    val uiState by viewModel.goalsUiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Mis Metas") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    // Usar la función createRoute para consistencia
                    navController.navigate(Screen.AddEditGoalScreen.createRoute(null))
                },
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Agregar Meta")
            }
        }
    ) { innerPadding ->
        // Asumiendo que GoalsScreenContent y GoalItem están definidos (ya los tenías)
        // y que GoalsUiState se importa correctamente.
        GoalsScreenContent(
            modifier = Modifier.padding(innerPadding),
            uiState = uiState, // uiState ya no es Flow aquí, es el valor del estado
            onGoalClick = { goalId ->
                navController.navigate(Screen.AddEditGoalScreen.createRoute(goalId))
            },
            onDeleteGoalClicked = { id -> // Cambiamos el nombre para claridad
                goalIdToDelete = id
                showDeleteConfirmationDialog = true
            }
        )
    }
    if (showDeleteConfirmationDialog && goalIdToDelete != null) {
        DeleteConfirmationDialog(
            onConfirm = {
                goalIdToDelete?.let { viewModel.deleteGoal(it) }
                showDeleteConfirmationDialog = false
                goalIdToDelete = null
            },
            onDismiss = {
                showDeleteConfirmationDialog = false
                goalIdToDelete = null
            }
        )
    }
}

