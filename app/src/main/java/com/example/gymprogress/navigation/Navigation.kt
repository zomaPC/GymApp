package com.example.gymprogress.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.gymprogress.ui.screens.DashboardScreen
import com.example.gymprogress.ui.screens.ExerciseDetailScreen
import com.example.gymprogress.ui.screens.ExportScreen
import com.example.gymprogress.ui.screens.HistoryScreen
import com.example.gymprogress.ui.screens.NewSessionScreen
import com.example.gymprogress.ui.screens.ProgressScreen

@Composable
fun Navigation(){

    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route
    ){
        composable (route = Screen.Dashboard.route){ DashboardScreen(navController = navController) }
        composable (route = Screen.NewSession.route){ NewSessionScreen(navController = navController) }
        composable (route = Screen.ExerciseDetail.route){ ExerciseDetailScreen(navController = navController) }
        composable (route = Screen.History.route){ HistoryScreen(navController = navController) }
        composable (route = Screen.Progress.route){ ProgressScreen(navController = navController) }
        composable (route = Screen.Export.route){ ExportScreen(navController = navController) }
    }

}

