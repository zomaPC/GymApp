package com.example.gymprogress.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column // Importa Column
import androidx.compose.foundation.layout.fillMaxWidth // Para el Divider
import androidx.compose.foundation.layout.height // Lo usaremos con precaución
import androidx.compose.foundation.layout.padding // Para ajustar paddings
import androidx.compose.foundation.layout.size // Para los iconos
import androidx.compose.material3.Divider // Importa Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults // Para el color del Divider
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp // Para el tamaño de la fuente
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.gymprogress.navigation.bottomNavItemsList

@Composable
fun AppBottomNavigationBar(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val screensWithBottomNav = bottomNavItemsList.map { it.screenRoute }

    if (currentRoute in screensWithBottomNav) {
        Column(modifier = modifier.fillMaxWidth()) { // Envuelve en una Column
            HorizontalDivider( // Añade el Divider arriba
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f) // Un color sutil
                // Alternativamente, puedes usar NavigationBarDefaults.containerColor y oscurecerlo/aclararlo
            )
            NavigationBar(
                modifier = Modifier,
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                contentColor = Color.White,

                 tonalElevation = 0.dp // Puedes quitar la elevación si el Divider la reemplaza visualmente
            ) {
                bottomNavItemsList.forEach { item ->
                    val selected = currentRoute == item.screenRoute
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            if (currentRoute != item.screenRoute) {
                                navController.navigate(item.screenRoute) {
                                    navController.graph.startDestinationRoute?.let { route ->
                                        popUpTo(route) { saveState = true }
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
                                // Reduce el tamaño del icono para hacerlo más compacto
                                modifier = Modifier.size(22.dp) // El estándar es 24.dp, prueba con 22.dp o 20.dp
                            )
                        },
                        label = {
                            Text(
                                item.label,
                                // Reduce el tamaño de la fuente de la etiqueta
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                // maxLines = 1 // Asegúrate de que no se envuelva si el texto es largo
                            )
                        },
                        alwaysShowLabel = true, // Considera `false` si quieres más compacidad
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                        ),
                        // El padding interno de NavigationBarItem es un poco más difícil de controlar
                        // directamente sin crear un componente personalizado.
                        // El objetivo es que al reducir el tamaño del icono y la fuente,
                        // el NavigationBarItem naturalmente ocupe menos espacio vertical.
                    )
                }
            }
        }
    }
}
