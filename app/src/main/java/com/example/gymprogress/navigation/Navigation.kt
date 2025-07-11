package com.example.gymprogress.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gymprogress.ui.screens.DashboardScreen
import com.example.gymprogress.ui.screens.ExerciseDetailScreen
import com.example.gymprogress.ui.screens.ExportScreen
import com.example.gymprogress.ui.screens.HistoryScreen
import com.example.gymprogress.ui.screens.NewSessionScreen
import com.example.gymprogress.ui.screens.ProgressScreen
import com.example.gymprogress.ui.screens.SessionDetailScreen
import com.example.gymprogress.ui.screens.SessionReadOnlyDetailScreen // <--- IMPORTANTE

@Composable
fun Navigation(){

    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route
    ){
        composable (route = Screen.Dashboard.route){ DashboardScreen(navController = navController) }
        composable (route = Screen.NewSession.route){ NewSessionScreen(navController = navController) }
        composable (route = Screen.ExerciseDetail.route,
            arguments = listOf(navArgument (Screen.ExerciseDetail.EXERCISE_ID_ARG){
                type = NavType.StringType
            })

        ){ ExerciseDetailScreen(navController = navController) }
        composable (route = Screen.History.route){ HistoryScreen(navController = navController) }
        composable (route = Screen.Progress.route){ ProgressScreen(navController = navController) }
        composable (route = Screen.Export.route){ ExportScreen(navController = navController) }

        composable(
            route = Screen.SessionDetail.route, // Debería ser "session_detail_screen/{sessionId}"
            arguments = listOf(navArgument(Screen.SessionDetail.SESSION_ID_ARG) { // Usando la constante
                type = NavType.StringType
            })
        ) {
            // Aquí llamas a tu SessionDetailScreen existente
            SessionDetailScreen(navController = navController /* viewModel = hiltViewModel() ya está ahí */)
        }

        composable (
            route = Screen.ExerciseDetail.route, // "exercise_detail_screen/{exerciseId}"
            arguments = listOf(navArgument(Screen.ExerciseDetail.EXERCISE_ID_ARG){
                type = NavType.StringType
            })
        ){
            // Esta pantalla sigue siendo para un ejercicio individual
            ExerciseDetailScreen(navController = navController)
        }
        composable(
            route = Screen.SessionReadOnlyDetail.route, // Debería ser "session_read_only_detail_screen/{sessionId}"
            arguments = listOf(navArgument(Screen.SessionReadOnlyDetail.SESSION_ID_ARG) { // Usando la constante
                type = NavType.StringType
            })
        ){
            // Aquí llamas a tu SessionDetailScreen existente
            SessionReadOnlyDetailScreen(navController = navController /* viewModel = hiltViewModel() ya está ahí */)
        }

    }
    }



