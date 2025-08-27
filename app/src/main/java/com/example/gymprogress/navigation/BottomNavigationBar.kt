package com.example.gymprogress.navigation // O el paquete correcto donde esté este archivo

import androidx.compose.material.icons.Icons
// Importaciones de 'Updated upstream' que queremos conservar y añadir la de Pasos
import androidx.compose.material.icons.filled.Dashboard // Asumiendo que Home es Dashboard
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Flag // Usando Flag para Metas como discutimos
import androidx.compose.material.icons.filled.DirectionsWalk // Para Pasos
import androidx.compose.material.icons.filled.Home
// Otras importaciones que puedas necesitar para NavigationBar/BottomNavigation, etc.
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar // O androidx.compose.material.BottomNavigation si usas M2
import androidx.compose.material3.NavigationBarItem // O androidx.compose.material.BottomNavigationItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavGraph.Companion.findStartDestination // Para la lógica de navegación del BottomBar



// Ya no necesitamos 'bottomNavItemsList' aquí si definimos los items dentro de AppBottomNavigationBar

@Composable
fun AppBottomNavigationBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Lista de ítems DEFINITIVA con los íconos correctos y "Pasos"
    val items = listOf(
        BottomNavItem("Home", Icons.Filled.Home, Screen.Dashboard.route), // Usando Dashboard como ícono para Home/Dashboard
        BottomNavItem("Sesión", Icons.Filled.FitnessCenter, Screen.NewSession.route),
        BottomNavItem("Historial", Icons.Filled.History, Screen.History.route),
        BottomNavItem("Metas", Icons.Filled.Flag, Screen.GoalsScreen.route), // Ícono de Bandera para Metas
        BottomNavItem("Pasos", Icons.Filled.DirectionsWalk, Screen.StepsScreen.route) // Nuevo ítem de Pasos
        // Si tienes "Progreso" y quieres mantenerlo:
        // BottomNavItem("Progreso", Icons.AutoMirrored.Filled.TrendingUp, Screen.Progress.route),
    )

    // Asumiendo que estás usando Material 3 NavigationBar
    NavigationBar {
        items.forEach { item ->
            if (item.isEnabled) { // Solo mostrar si está habilitado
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
