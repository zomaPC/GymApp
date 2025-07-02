package com.example.gymprogress.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: DashboardViewModel = hiltViewModel()

) {
    val uiState =  viewModel.uiState.collectAsState().value
    val progressPercentage = uiState.progressPercentage
    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    if (uiState.errorMessage != null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "Error: ${uiState.errorMessage}",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { viewModel.loadDashboardData() }) {
                    Text("Reintentar")
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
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
            Text("Mi Porgreso (${uiState.userName}", style = MaterialTheme.typography.bodyMedium)
            IconButton(onClick = {navController.navigate(Screen.NewSession.route)}) {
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
                    val progressPercentage = uiState.progressPercentage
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
       if(uiState.recentSessions.isNotEmpty()){
           Text(text = "Ultimas sessiones", style = MaterialTheme.typography.titleMedium)
           SpacerHorizontal(8.dp)
           LazyColumn(
               verticalArrangement = Arrangement.spacedBy(8.dp)
           ) {
               items(uiState.recentSessions, key = {it.id}) {sessiondata ->
                   SessionCard(
                       session = sessiondata,
                       onClick = {
                           println("Clicked session: ${sessiondata.id}")
                       }
                   )
               }
           }
       } else{
           Text("No hay sessioness", style = MaterialTheme.typography.bodyMedium)
       }

    }
}
