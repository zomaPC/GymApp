package com.example.gymprogress.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.gymprogress.navigation.Screen
import com.example.gymprogress.ui.components.SessionCard
import com.example.gymprogress.ui.components.SpacerHorizontal
import com.example.gymprogress.ui.viewModel.DashboardViewModel
import kotlin.math.abs
import androidx.compose.foundation.lazy.items

@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: DashboardViewModel = viewModel ()

) {
    val uiState =  viewModel.uiState.collectAsState().value
    val progressPercentage = uiState.progressPercentage

    Column(
        modifier = Modifier.fillMaxSize()
            .padding(16.dp)
        ,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row (
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ){
            Text("Mi Porgreso", style = MaterialTheme.typography.bodyMedium)
            IconButton(onClick = {"debo ir al perfil"}) {
                Icon(Icons.Default.AccountCircle, contentDescription = "Perfil")
            }
        }
        SpacerHorizontal(16.dp )

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(4.dp)
        ){
            Column (
                modifier = Modifier.padding(16.dp )
            ){
                Text("Esta semana", style = MaterialTheme.typography.bodyLarge)
                SpacerHorizontal(8.dp)

                Text("${uiState.currentWeekVolume} kg", style = MaterialTheme.typography.bodySmall)
                Row(verticalAlignment = Alignment.CenterVertically){
                    Icon(
                        if(progressPercentage > 0) Icons.Default.KeyboardArrowUp else Icons.Default.ArrowDropDown,
                        contentDescription = "Tendencia a",
                        tint = if(progressPercentage > 0) Color.Green else Color.Red
                    )
                    Text("${abs(progressPercentage)}% vs semana pasada")
                }
            }
        }
        SpacerHorizontal(16.dp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ExtendedFloatingActionButton(
                onClick = { navController.navigate(Screen.NewSession.route) },
                modifier = Modifier.weight(1f),
                icon = { Icon(Icons.Default.Add, "Nueva sesión") },
                text = { Text("Nueva sesión") }
            )
ExtendedFloatingActionButton(
    onClick = {navController.navigate(Screen.History.route)},
    modifier = Modifier.weight(1f),
    icon = {Icon(Icons.Default.DateRange, "Historial")},
    text = {Text("Historial")}
)
            SpacerHorizontal(24.dp)
        }
        Text(text = "Últimas sesiones", style = MaterialTheme.typography.bodyMedium)
        LazyColumn (
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ){
            items (uiState.recentSessions){ session ->
                SessionCard(
                    day = session.day,
                    date = session.date,
                    exercises = session.exercises,
                    totalVolume = session.totalVolume,
                    onClick = {  }
                )
            }
        }

    }
}
