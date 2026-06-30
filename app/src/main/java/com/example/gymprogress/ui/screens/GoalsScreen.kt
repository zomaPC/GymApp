package com.example.gymprogress.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.gymprogress.ui.components.DeleteConfirmationDialog
import com.example.gymprogress.ui.components.AnimatedGeminiBackground


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreen(
    navController: NavController,
    viewModel: GoalViewModel = hiltViewModel()
) {

    var goalIdToDelete by remember { mutableStateOf<Long?>(null) }
    var showDeleteConfirmationDialog by remember { mutableStateOf(false) }
    val uiState by viewModel.goalsUiState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedGeminiBackground()

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text(text = "Mis Metas", color = MaterialTheme.colorScheme.onBackground) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                        navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                        actionIconContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Atrás",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        navController.navigate(Screen.AddEditGoalScreen.createRoute(null))
                    },
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Agregar Meta")
                }
            }
        ) { innerPadding ->
            GoalsScreenContent(
                modifier = Modifier.padding(innerPadding),
                uiState = uiState,
                onGoalClick = { goalId ->
                    navController.navigate(Screen.AddEditGoalScreen.createRoute(goalId))
                },
                onDeleteGoalClicked = { id ->
                    goalIdToDelete = id
                    showDeleteConfirmationDialog = true
                }
            )
        }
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
