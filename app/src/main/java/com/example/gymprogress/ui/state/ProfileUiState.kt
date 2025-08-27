package com.example.gymprogress.ui.state

data class ProfileUiState(
    val currentUserName: String = "",
    val profileImageUri: String? = null,
    val weight: Double? = null,
    val height: Double? = null,
    val age: Int? = null,
    val gender: String? = null,
    val isLoading: Boolean = false,
    val saveSuccess: Boolean = false,
    val errorMessage: String? = null

)
