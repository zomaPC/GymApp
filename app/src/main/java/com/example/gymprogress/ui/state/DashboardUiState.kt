package com.example.gymprogress.ui.state

import com.example.gymprogress.ui.modelsUi.DetailedSessionViewData

data class DashboardUiState(
    val userName: String = "Usuario",
    val currentWeekVolume: Int = 0,
    val lastWeekVolume: Int = 0,
    val recentSessions: List<DetailedSessionViewData> = emptyList(),
    val errorMessage: String? = null,
    val isLoading: Boolean = false,
    val profileImageUri : String? = null,
    val showOnboarding: Boolean = false
) {
    val progressPercentage: Float
        get() {
            if (lastWeekVolume == 0) return 0f
            return ((currentWeekVolume - lastWeekVolume) / lastWeekVolume.toFloat()) * 100
        }
}