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
import com.example.gymprogress.ui.screens.SessionReadOnlyDetailScreen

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
            route = Screen.SessionDetail.route,
            arguments = listOf(navArgument(Screen.SessionDetail.SESSION_ID_ARG) {
                type = NavType.StringType
            })
        ) {

            SessionDetailScreen(navController = navController)
        }

        composable (
            route = Screen.ExerciseDetail.route,
            arguments = listOf(navArgument(Screen.ExerciseDetail.EXERCISE_ID_ARG){
                type = NavType.StringType
            })
        ){

            ExerciseDetailScreen(navController = navController)
        }
        composable(
            route = Screen.SessionReadOnlyDetail.route,
            arguments = listOf(navArgument(Screen.SessionReadOnlyDetail.SESSION_ID_ARG) {
                type = NavType.StringType
            })
        ){

            SessionReadOnlyDetailScreen(navController = navController )
        }

    }
    }



