package com.example.gymprogress.ui.state


data class SessionViewData(
    val id: String,
    val day: String,
    val date: String,
    val exerciseNames: List<String>,
    val totalVolume: Int
)
