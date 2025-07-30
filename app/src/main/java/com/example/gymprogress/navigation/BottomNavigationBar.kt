package com.example.gymprogress.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.ui.graphics.vector.ImageVector


data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val screenRoute: String
)

val bottomNavItemsList = listOf(
    BottomNavItem("Dashboard", Icons.Filled.Home, Screen.Dashboard.route),
    BottomNavItem("Nueva Sesión", Icons.Filled.FitnessCenter, Screen.NewSession.route), // Icono cambiado
    BottomNavItem("Historial", Icons.Filled.History, Screen.History.route),         // Icono cambiado
    BottomNavItem("Progreso", Icons.AutoMirrored.Filled.TrendingUp, Screen.Progress.route)      // Icono cambiado
)
