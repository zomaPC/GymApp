package com.example.gymprogress.ui.state

data class ProfileUiState(
    val currentUserName: String = "",
    val profileImageUri: String? = null, // <--- NUEVO
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val saveSuccess: Boolean = false,

)
