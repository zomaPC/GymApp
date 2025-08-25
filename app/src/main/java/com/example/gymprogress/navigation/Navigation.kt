package com.example.gymprogress.navigation

import android.os.Build
import androidx.annotation.RequiresApi
<<<<<<< Updated upstream
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
=======
>>>>>>> Stashed changes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gymprogress.ui.components.AppBottomNavigationBar
import com.example.gymprogress.ui.screens.UnitConverterScreen
import com.example.gymprogress.ui.screens.DashboardScreen
import com.example.gymprogress.ui.screens.ExerciseDetailScreen
import com.example.gymprogress.ui.screens.ExportScreen
import com.example.gymprogress.ui.screens.HistoryScreen
import com.example.gymprogress.ui.screens.NewSessionScreen
import com.example.gymprogress.ui.screens.ProfileScreen
import com.example.gymprogress.ui.screens.ProgressScreen
import com.example.gymprogress.ui.screens.SessionDetailScreen
import com.example.gymprogress.ui.screens.SessionReadOnlyDetailScreen
<<<<<<< Updated upstream
import com.example.gymprogress.ui.screens.SplashScreen
import com.example.gymprogress.ui.screens.AddEditGoalScreen
import com.example.gymprogress.ui.screens.GoalsScreen
=======
import com.example.gymprogress.ui.screens.StepsScreen
>>>>>>> Stashed changes

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun Navigation() {
    val navController = rememberNavController()

    // Lista de pantallas que muestran la barra de navegación inferior
    val screensWithBottomNav = listOf(
        Screen.Dashboard.route,
        Screen.NewSession.route,
        Screen.History.route,
        Screen.GoalsScreen.route, // Añadido GoalsScreen
        Screen.Progress.route    // Si ProgressScreen también usa BottomNav
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            // Mostrar la barra de navegación inferior solo en las pantallas especificadas
            if (currentRoute != null && currentRoute in screensWithBottomNav) {
                AppBottomNavigationBar(navController = navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route, // O tu pantalla de inicio deseada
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
            composable(
                route = Screen.SessionReadOnlyDetail.route,
                arguments = listOf(navArgument(Screen.SessionReadOnlyDetail.SESSION_ID_ARG) { type = NavType.StringType })
            ) {
                SessionReadOnlyDetailScreen(navController = navController)
            }
            composable(route = Screen.Profile.route) {
                ProfileScreen(navController = navController)
            }
            composable(route = Screen.UnitConverterTool.route) {
                UnitConverterScreen(navController = navController)
            }
            // composable(route = Screen.Splash.route) { SplashScreen(navController = navController) } // Si tienes SplashScreen

            // --- Nuevas Rutas para Metas ---
            composable(route = Screen.GoalsScreen.route) {
                GoalsScreen(navController = navController)
            }
            composable(
                route = Screen.AddEditGoalScreen.route, // Usa la ruta del objeto Screen: "add_edit_goal_screen/{goalId}"
                arguments = listOf(
                    navArgument(Screen.AddEditGoalScreen.GOAL_ID_ARG) { // Usa la constante del objeto Screen
                        type = NavType.LongType // El tipo del argumento debe ser Long
                        defaultValue = -1L      // Valor por defecto para indicar una nueva meta
                    }
                )
            ) {
                // El ViewModel (GoalViewModel) obtendrá el goalId usando SavedStateHandle,
                // por lo que no necesitamos pasar `backStackEntry` o el ID explícitamente aquí.
                AddEditGoalScreen(navController = navController)
            }
        }
<<<<<<< Updated upstream
=======


        composable(
            route = Screen.SessionReadOnlyDetail.route,
            arguments = listOf(navArgument(Screen.SessionReadOnlyDetail.SESSION_ID_ARG) {
                type = NavType.StringType
            })
        ){

            SessionReadOnlyDetailScreen(navController = navController )
        }
        composable(route = Screen.Profile.route){
            ProfileScreen(navController = navController)
        }
        composable(route = Screen.StepsScreen.route){
            StepsScreen(navController = navController)
        }

    }
>>>>>>> Stashed changes
    }
}

