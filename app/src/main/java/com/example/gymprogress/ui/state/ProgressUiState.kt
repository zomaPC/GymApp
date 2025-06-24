package com.example.gymprogress.ui.state

data class ProgressUiState(
    val isLoading: Boolean = false,
    val weeklyVolumeData: List<Pair<String, Int>> = emptyList(),
    // Podrías añadir más campos para otras estadísticas:
    // val maxBenchPress: Int = 0,
    // val totalSessions: Int = 0,
    // val averageVolumePerSession: Double = 0.0,
    val errorMessage: String? = null
)