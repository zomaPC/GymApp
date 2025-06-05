package com.example.gymprogress.navigation

sealed class Screen (val route: String){
    object Dashboard : Screen("dashboard_screen")
    object NewSession : Screen("new_session_screen")
    object ExerciseDetail : Screen("exercise_detail_screen")
    object History : Screen("history_screen")
    object Progress : Screen("progress_screen")
    object Export: Screen("export_screen")

}