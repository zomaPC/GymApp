package com.example.gymprogress.ui.screens

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.gymprogress.navigation.Screen
import com.example.gymprogress.ui.components.DateFilterChip
import com.example.gymprogress.ui.components.SessionHistoryCard
import com.example.gymprogress.ui.events.HistoryEvent
import com.example.gymprogress.ui.state.DateFilter
import com.example.gymprogress.ui.theme.LightBlue
import com.example.gymprogress.ui.theme.MediumBlue
import com.example.gymprogress.ui.viewModel.HistoryViewModel



@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    navController: NavController,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val uiState = viewModel.uiState.collectAsState()

    Scaffold(
        modifier = Modifier
        .background(MaterialTheme.colorScheme.background),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Historial",
                        style = MaterialTheme.typography.titleLarge.copy(

                        )
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground
                ),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            "Volver",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            // Filtros
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.background)
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DateFilterChip(
                        text = "Todos",
                        selected = uiState.value.selectedFilter == DateFilter.ALL,
                        onClick = { viewModel.onEvent(HistoryEvent.FilerSessions(DateFilter.ALL)) },
                        enabled = !uiState.value.isLoading,

                    )
                    DateFilterChip(
                        text = "Esta Semana",
                        selected = uiState.value.selectedFilter == DateFilter.THIS_WEEK,
                        onClick = { viewModel.onEvent(HistoryEvent.FilerSessions(DateFilter.THIS_WEEK)) },
                        enabled = !uiState.value.isLoading,

                    )
                    DateFilterChip(
                        text = "Este Mes",
                        selected = uiState.value.selectedFilter == DateFilter.THIS_MONTH,
                        onClick = { viewModel.onEvent(HistoryEvent.FilerSessions(DateFilter.THIS_MONTH)) },
                        enabled = !uiState.value.isLoading,

                    )
                }
            }

            // Contenido principal
            if (uiState.value.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MediumBlue)
                }
            } else if (uiState.value.errorMesaage != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = uiState.value.errorMesaage ?: "Error desconocido",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            } else if (uiState.value.sessions.isEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No hay sesiones registradas que coincidan con el filtro.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.Gray
                            )
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp)),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        uiState.value.sessions,
                        key = { session -> session.id }
                    ) { session ->
                        SessionHistoryCard(
                            session = session,
                            onClick = {
                                Log.d("HISTORY_NAV", "Navegando a SessionReadOnlyDetail con ID: ${session.id}")
                                Log.d("HISTORY_NAV", "Ruta generada: ${Screen.SessionReadOnlyDetail.createRoute(session.id)}")
                                navController.navigate(Screen.SessionReadOnlyDetail.createRoute(session.id))
                            },
onDelete = {
    viewModel.onEvent(HistoryEvent.DeleteSession(session.id))
}
                        )
                    }
                }
            }
        }
    }
}