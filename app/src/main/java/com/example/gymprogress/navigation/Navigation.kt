package com.example.gymprogress.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.padding // Conservar esta importación
import androidx.compose.material3.Scaffold // Conservar esta importación
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

// Importaciones de pantallas
import com.example.gymprogress.ui.screens.DashboardScreen
import com.example.gymprogress.ui.screens.NewSessionScreen
import com.example.gymprogress.ui.screens.ExerciseDetailScreen
import com.example.gymprogress.ui.screens.HistoryScreen
import com.example.gymprogress.ui.screens.ProgressScreen
import com.example.gymprogress.ui.screens.ExportScreen
import com.example.gymprogress.ui.screens.SessionDetailScreen
import com.example.gymprogress.ui.screens.SessionReadOnlyDetailScreen
import com.example.gymprogress.ui.screens.ProfileScreen
import com.example.gymprogress.ui.screens.UnitConverterScreen
import com.example.gymprogress.ui.screens.GoalsScreen // Para Metas
import com.example.gymprogress.ui.screens.AddEditGoalScreen // Para Añadir/Editar Metas
import com.example.gymprogress.ui.screens.StepsScreen // Para Pasos
// import com.example.gymprogress.ui.screens.SplashScreen // Si la usas, descomenta

@RequiresApi(Build.VERSION_CODES.O) // Considera si es necesaria en toda la función o en partes específicas
@Composable
fun Navigation() {
    val navController = rememberNavController()

    // Lista de pantallas que muestran la barra de navegación inferior
    val screensWithBottomNav = listOf(
        Screen.Dashboard.route,
        Screen.NewSession.route,
        Screen.History.route,
        Screen.GoalsScreen.route,
        Screen.StepsScreen.route // Añadir StepsScreen aquí si quieres la BottomBar
        // Screen.Progress.route // Si también quieres la BottomBar en Progreso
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
            // Rutas existentes
            composable(route = Screen.Dashboard.route) {
                DashboardScreen(navController = navController)
            }
            composable(route = Screen.NewSession.route) {
                NewSessionScreen(navController = navController)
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
                arguments = listOf(navArgument(Screen.SessionDetail.SESSION_ID_ARG) { type = NavType.StringType })
            ) {
                SessionDetailScreen(navController = navController)
            }
            // Solo una definición para SessionReadOnlyDetail
            composable(
                route = Screen.SessionReadOnlyDetail.route,
                arguments = listOf(navArgument(Screen.SessionReadOnlyDetail.SESSION_ID_ARG) { type = NavType.StringType })
            ) {
                SessionReadOnlyDetailScreen(navController = navController)
            }
            // Solo una definición para Profile
            composable(route = Screen.Profile.route) {
                ProfileScreen(navController = navController)
            }
            composable(route = Screen.UnitConverterTool.route) {
                UnitConverterScreen(navController = navController)
            }
            // composable(route = Screen.Splash.route) { SplashScreen(navController = navController) }

            // --- Rutas para Metas ---
            composable(route = Screen.GoalsScreen.route) {
                GoalsScreen(navController = navController)
            }
            composable(
                route = Screen.AddEditGoalScreen.route,
                arguments = listOf(
                    navArgument(Screen.AddEditGoalScreen.GOAL_ID_ARG) {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) {
                AddEditGoalScreen(navController = navController)
            }

            // --- Ruta para Pasos ---
            composable(route = Screen.StepsScreen.route) {
                StepsScreen(navController = navController)
            }
        }
    }
}
