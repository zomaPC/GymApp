package com.example.gymprogress.ui.state
data class DashboardUiState(
    val userName: String = "User",
    val currentWeekVolume: Int = 0,
    val lastWeekVolume: Int = 0,
    val recentSessions: List<SessionViewData> = emptyList(),
    val errorMessage: String? = null,
    val isLoading: Boolean = false
) {
    val progressPercentage: Float
        get() {
            if (lastWeekVolume == 0) return 0f
            return ((currentWeekVolume - lastWeekVolume) / lastWeekVolume.toFloat()) * 100
        }
}