package com.example.gymprogress.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox

import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import com.example.gymprogress.navigation.Screen

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val screenRoute: String
)

@Composable
fun AppBottomNavigationBar(navController: NavController) {
    val items = listOf(
        BottomNavItem("Dashboard", Icons.Filled.Home, Screen.Dashboard.route),
        BottomNavItem("Nueva Sesión", Icons.Filled.AccountBox, Screen.NewSession.route), // O un FAB
        BottomNavItem("Historial", Icons.Filled.Info, Screen.History.route),
        BottomNavItem("Progreso", Icons.Filled.Person, Screen.Progress.route)
    )
}