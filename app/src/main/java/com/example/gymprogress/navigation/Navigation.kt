package com.example.gymprogress.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gymprogress.ui.screens.AddEditGoalScreen
import com.example.gymprogress.ui.screens.BasicRoutinesScreen
import com.example.gymprogress.ui.screens.DashboardScreen
import com.example.gymprogress.ui.screens.ExerciseDetailScreen
import com.example.gymprogress.ui.screens.ExportScreen
import com.example.gymprogress.ui.screens.FoodScannerScreen
import com.example.gymprogress.ui.screens.MealHistoryScreen
import com.example.gymprogress.ui.screens.ExerciseSelectorScreen
import com.example.gymprogress.ui.screens.GoalsScreen
import com.example.gymprogress.ui.screens.HistoryScreen
import com.example.gymprogress.ui.screens.NewSessionScreen
import com.example.gymprogress.ui.screens.PrDetailScreen
import com.example.gymprogress.ui.screens.PrScreen
import com.example.gymprogress.ui.screens.ProfileScreen
import com.example.gymprogress.ui.screens.ProgressScreen
import com.example.gymprogress.ui.screens.RestTimerScreen
import com.example.gymprogress.ui.screens.RmScreen
import com.example.gymprogress.ui.screens.SessionDetailScreen
import com.example.gymprogress.ui.screens.SessionReadOnlyDetailScreen
import com.example.gymprogress.ui.screens.StepsScreen
import com.example.gymprogress.ui.screens.UnitConverterScreen
import com.example.gymprogress.ui.screens.GenerateRoutineScreen

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun Navigation() {
    val navController = rememberNavController()

    val screensWithBottomNav = listOf(
        Screen.Dashboard.route,
        Screen.NewSession.route,
        Screen.History.route,
        Screen.StepsScreen.route
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            if (currentRoute != null && currentRoute in screensWithBottomNav) {
                AppBottomNavigationBar(navController = navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(route = Screen.Dashboard.route) {
                DashboardScreen(navController = navController)
            }
            composable(
                // Actualizamos la ruta para aceptar AMBOS parámetros opcionales
                route = "new_session_screen?sourceSessionId={sourceSessionId}&initialNotes={initialNotes}",
                arguments = listOf(
                    navArgument("sourceSessionId") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("initialNotes") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) { entry ->
                val sourceId = entry.arguments?.getString("sourceSessionId")
                val initialNotes = entry.arguments?.getString("initialNotes")

                NewSessionScreen(
                    navController = navController,
                    sourceSessionId = sourceId,
                    initialNotes = initialNotes // <--- Pasamos las notas
                )
            }
            composable(
                route = Screen.ExerciseDetail.route,
                arguments = listOf(
                    navArgument(Screen.ExerciseDetail.SESSION_ID_ARG) { type = NavType.StringType },
                    navArgument(Screen.ExerciseDetail.EXERCISE_ID_ARG) { type = NavType.StringType }
                )
            ) {
                ExerciseDetailScreen(navController = navController)
            }
            composable(route = Screen.History.route) {
                HistoryScreen(navController = navController)
            }
            composable(route = Screen.Progress.route) {
                ProgressScreen(navController = navController)
            }
            composable(route = Screen.Export.route) {
                ExportScreen(navController = navController)
            }
            composable(
                route = Screen.SessionDetail.route,
                arguments = listOf(navArgument(Screen.SessionDetail.SESSION_ID_ARG) {
                    type = NavType.StringType
                })
            ) {
                SessionDetailScreen(navController = navController)
            }
            composable(
                route = Screen.SessionReadOnlyDetail.route,
                arguments = listOf(navArgument(Screen.SessionReadOnlyDetail.SESSION_ID_ARG) {
                    type = NavType.StringType
                })
            ) {
                SessionReadOnlyDetailScreen(navController = navController)
            }
            composable(route = Screen.Profile.route) {
                ProfileScreen(navController = navController)
            }
            composable(route = Screen.UnitConverterTool.route) {
                UnitConverterScreen(navController = navController)
            }
            composable(route = Screen.GoalsScreen.route) {
                GoalsScreen(navController = navController)
            }
            composable(
                route = Screen.AddEditGoalScreen.route,
                arguments = listOf(navArgument(Screen.AddEditGoalScreen.GOAL_ID_ARG) {
                    type = NavType.LongType; defaultValue = -1L
                })
            ) {
                AddEditGoalScreen(navController = navController)
            }
            composable(route = Screen.StepsScreen.route) {
                StepsScreen(navController = navController)
            }
            composable(route = Screen.RMScreen.route) {
                RmScreen(navController = navController)
            }
            composable(route = Screen.PrScreen.route) {
                PrScreen(navController = navController)
            }
            composable(
                route = Screen.PrDetailScreen.route,
                arguments = listOf(navArgument(Screen.PrDetailScreen.SESSION_ID_ARG) {
                    type = NavType.StringType
                })
            ) {
                PrDetailScreen(navController = navController)
            }
            composable(route = Screen.RestTimerScreen.route) {
                RestTimerScreen(navController = navController)
            }
            composable(route = Screen.FoodScannerScreen.route) { // <-- Nueva ruta agregada aquí
                FoodScannerScreen(navController = navController)
            }
            composable(route = Screen.MealHistoryScreen.route) {
                MealHistoryScreen(navController = navController)
            }
            composable(route = Screen.ExerciseSelectorScreen.route) {
                ExerciseSelectorScreen(
                    navController = navController,
                    onExerciseSelected = { name ->
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("selected_exercise_name", name)
                        navController.popBackStack()
                    }
                )
            }
            composable(route = Screen.BasicRoutinesScreen.route) {
                BasicRoutinesScreen(navController = navController)
            }
            composable(route = Screen.GenerateRoutineScreen.route) {
                GenerateRoutineScreen(navController = navController)
            }
        }
    }
}
