package com.example.gymprogress.ui.state

data class Exercise(
    val name: String,
    val volume: Int// por ejercicio
)

data class DashboardGymSessions(
    val id: String,
    val day: String,
    val date: String,
    val exercises: List<Exercise>, // Lista de nombres de ejercicios
    val totalVolume: Int // Volumen total de la sesión
)


data class  DashboardUiState(
    val userName: String = "User",
    val currentWeekVolume: Int = 0,
    val lastWeekVolume: Int = 0,
    val recentSessions: List<DashboardGymSessions> = emptyList(),
    val errorMessage: String? = null
){
    val progressPercentage: Float
        get(){
            if(lastWeekVolume == 0) return 0f
            return ((currentWeekVolume - lastWeekVolume) / lastWeekVolume.toFloat())*100
        }
}