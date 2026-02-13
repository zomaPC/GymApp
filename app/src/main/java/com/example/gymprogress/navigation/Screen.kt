package com.example.gymprogress.navigation

sealed class Screen (val route: String){
    object Dashboard : Screen("dashboard_screen")
    object NewSession : Screen("new_session_screen") {
        const val SOURCE_SESSION_ID_ARG = "sourceSessionId"

        fun createRoute(sourceSessionId: String? = null): String {
            return if (sourceSessionId != null) {
                "new_session_screen?$SOURCE_SESSION_ID_ARG=$sourceSessionId"
            } else {
                "new_session_screen"
            }
        }
    }

    object ExerciseDetail : Screen("exercise_detail_screen/{sessionId}/{exerciseId}") {
        const val SESSION_ID_ARG = "sessionId"
        const val EXERCISE_ID_ARG = "exerciseId"
        fun createRoute(sessionId: String, exerciseId: String) =
            "exercise_detail_screen/$sessionId/$exerciseId"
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
    object Login : Screen("login_screen")
    object UnitConverterTool : Screen("unit_converter_tool")
    object GoalsScreen: Screen("goals_screen")
    object AddEditGoalScreen: Screen("add_edit_goal_screen/{goalId}"){
        const val GOAL_ID_ARG = "goalId"
        fun createRoute(goalId: Long?) = "add_edit_goal_screen/${goalId?: -1L}"
    }
    object StepsScreen : Screen("steps_screen")
    object RMScreen : Screen("rms_screen")
    object PrScreen : Screen("pr_screen")
    object PrDetailScreen : Screen("pr_detail_screen/{sessionId}"){
        const val SESSION_ID_ARG = "sessionId"
        fun createRoute(sessionId: String) = "pr_detail_screen/$sessionId"
    }
    object RestTimerScreen : Screen("rest_timer_screen")
    object FoodScannerScreen : Screen("food_scanner_screen")
    object BasicRoutinesScreen : Screen("basic_routines_screen") // <-- Nueva pantalla
    object GenerateRoutineScreen : Screen("generate_routine_screen")
}
