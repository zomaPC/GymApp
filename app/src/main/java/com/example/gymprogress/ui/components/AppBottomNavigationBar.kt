package com.example.gymprogress.navigation // O tu paquete

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState

// Data class para los ítems
data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val screenRoute: String,
    val isEnabled: Boolean = true
)

@Composable
fun AppBottomNavigationBar(
    navController: NavController,
    modifier: Modifier = Modifier // Mantén el modifier por si lo necesitas
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Lista de ítems definida localmente
    val items = listOf(
        BottomNavItem("Dashboard", Icons.Filled.Dashboard, Screen.Dashboard.route),
        BottomNavItem("Nueva Sesión", Icons.Filled.FitnessCenter, Screen.NewSession.route),
        BottomNavItem("Historial", Icons.Filled.History, Screen.History.route),
        BottomNavItem("Metas", Icons.Filled.Flag, Screen.GoalsScreen.route),
        BottomNavItem("Pasos", Icons.Filled.DirectionsWalk, Screen.StepsScreen.route)
    )

    // La lógica de si se muestra o no ya está en Navigation.kt,
    // así que este Composable simplemente dibuja la barra.
    Column(modifier = modifier.fillMaxWidth()) { // Usar el modifier aquí
        HorizontalDivider( // Estilo del archivo ui.components
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        )
        NavigationBar(
            // modifier = Modifier, // El modifier principal está en la Column
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f), // Estilo del ui.components
            contentColor = Color.White, // Estilo del ui.components. Considera MaterialTheme.colorScheme.onSecondaryContainer
            tonalElevation = 0.dp // Estilo del ui.components
        ) {
            items.forEach { item ->
                val selected = currentRoute == item.screenRoute
                NavigationBarItem(
                    selected = selected,
                    onClick = {
                        // Añadir la condición de isEnabled y no navegar si ya está seleccionada
                        if (item.isEnabled && currentRoute != item.screenRoute) {
                            navController.navigate(item.screenRoute) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            modifier = Modifier.size(24.dp) // Estilo del ui.components
                        )
                    },
                    label = {
                        Text(
                            item.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp) // Estilo del ui.components
                        )
                    },
                    enabled = item.isEnabled, // Estilo del ui.components
                    alwaysShowLabel = true, // Estilo del ui.components
                    colors = NavigationBarItemDefaults.colors( // Estilo del ui.components
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                    )
                )
            }
        }
    }
}
