package com.example.gymprogress.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.ui.graphics.vector.ImageVector


data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val screenRoute: String,
    val isEnabled: Boolean = true
)

val bottomNavItemsList = listOf(
    BottomNavItem("Dashboard", Icons.Filled.Home, Screen.Dashboard.route),
    BottomNavItem("Nueva Sesión", Icons.Filled.FitnessCenter, Screen.NewSession.route),
    BottomNavItem("Historial", Icons.Filled.History, Screen.History.route),
    BottomNavItem("Metas", Icons.Filled.EmojiEvents, Screen.GoalsScreen.route),
    /*  BottomNavItem(
          label = "Progreso",
          icon = Icons.AutoMirrored.Filled.TrendingUp,
          screenRoute = Screen.Progress.route,
          isEnabled = false
      )*/
)

