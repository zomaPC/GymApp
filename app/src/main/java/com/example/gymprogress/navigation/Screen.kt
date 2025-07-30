package com.example.gymprogress.navigation



sealed class Screen (val route: String){
    object Dashboard : Screen("dashboard_screen")
    object NewSession : Screen("new_session_screen")

    object ExerciseDetail : Screen("exercise_detail_screen/{}") { // CAMBIO AQUÍ
        const val SESSION_ID_ARG = "sessionId_arg" // AÑADIDO
        const val EXERCISE_ID_ARG = "exerciseId_arg" // Renombrado para consistencia

        // Función para crear la ruta con ambos argumentos
        fun createRoute(sessionId: String, exerciseId: String) = "exercise_detail_screen/$sessionId/$exerciseId"
    }
    object History : Screen("history_screen")
    object Progress : Screen("progress_screen")
    object Export: Screen("export_screen")
    object SessionDetail : Screen("session_detail_screen/{sessionId}"){
        const val SESSION_ID_ARG = "sessionId"

        fun createRoute(sessionId: String) = "session_detail_screen/$sessionId"
    }
    object SessionReadOnlyDetail : Screen("session_read_only_detail_screen/{sessionId}") {
        const val SESSION_ID_ARG = "sessionId"
        fun createRoute(sessionId: String) = "session_read_only_detail_screen/$sessionId"
    }
    object Profile : Screen("profile_screen")
    object Splash : Screen("splash_screen")
}