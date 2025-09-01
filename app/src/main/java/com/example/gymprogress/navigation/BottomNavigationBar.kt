package com.example.gymprogress.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState




@Composable
fun AppBottomNavigationBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route


    val items = listOf(
        BottomNavItem("Home", Icons.Filled.Home, Screen.Dashboard.route), // Usando Dashboard como ícono para Home/Dashboard
        BottomNavItem("Sesión", Icons.Filled.FitnessCenter, Screen.NewSession.route),
        BottomNavItem("Historial", Icons.Filled.History, Screen.History.route),
        BottomNavItem("Metas", Icons.Filled.Flag, Screen.GoalsScreen.route), // Ícono de Bandera para Metas
        BottomNavItem("Pasos", Icons.Filled.DirectionsWalk, Screen.StepsScreen.route) // Nuevo ítem de Pasos

    )


    NavigationBar {
        items.forEach { item ->
            if (item.isEnabled) {
                NavigationBarItem(
                    icon = { Icon(item.icon, contentDescription = item.label) },
                    label = { Text(item.label) },
                    selected = currentRoute == item.screenRoute,
                    onClick = {
                        navController.navigate(item.screenRoute) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    }
}
