package com.example.gymprogress.ui.screens

import android.R
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.gymprogress.navigation.Screen
import com.example.gymprogress.ui.components.DetailedSessionCard
import com.example.gymprogress.ui.theme.DarkBlue
import com.example.gymprogress.ui.theme.LightBlue
import com.example.gymprogress.ui.theme.MediumBlue
import com.example.gymprogress.ui.viewModel.DashboardViewModel
import kotlin.math.abs
import com.example.gymprogress.ui.components.ProfileImageIndicator
import com.example.gymprogress.ui.viewModel.ProfileViewModel


@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: DashboardViewModel = hiltViewModel()

) {
    val uiState = viewModel.uiState.collectAsState().value
    val progressPercentage = uiState.progressPercentage



    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MediumBlue)
        }
        return
    }

    Scaffold(
        containerColor = LightBlue,
        topBar = {
            TopAppBar(modifier = Modifier.fillMaxHeight(fraction = 0.1f),
                title = { Text("Mi Progreso", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MediumBlue,
                    titleContentColor = Color.White,
                ),
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.Profile.route) }) {
                        val imageUriString = uiState.profileImageUri
                        val showImage = imageUriString != null
                     //   ProfileImageIndicator(imageUri = imageUriString)
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape),
                            contentAlignment = Alignment.Center
                        ){
                            if (showImage) {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(imageUriString)
                                        .crossfade(true)
                                        .placeholder(drawableResId = R.drawable.ic_menu_camera)
                                        .error(drawableResId = R.drawable.ic_menu_camera)
                                        .build(),
                                    contentDescription = "Perfil",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .border(1.dp, Color.White,CircleShape),
                                    contentScale = ContentScale.Crop
                                )

                            }else{
                                Icon(
                                    Icons.Filled.AccountCircle,
                                    contentDescription = "Perfil",
                                    tint = Color.White,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                    }
                }
            )
        },  /*      floatingActionButton = {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ExtendedFloatingActionButton(
                    onClick = { navController.navigate(Screen.NewSession.route) },
                    containerColor = Color(DarkBlue.value),
                    contentColor = Color.White,
                    icon = { Icon(Icons.Default.Add, "Nueva sesión") },
                    text = { Text("Nueva sesión") }
                )

                ExtendedFloatingActionButton(
                    onClick = { navController.navigate(Screen.History.route) },
                    containerColor = DarkBlue,
                    contentColor = Color.White,
                    icon = { Icon(Icons.Default.DateRange, "Historial") },
                    text = { Text("Historial") }
                )
            }
        }*/

    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(LightBlue)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tarjeta de progreso semanal
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(8.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Esta semana",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = DarkBlue,
                                fontWeight = FontWeight.Bold
                            )
                        )

                        Text(
                            "Hola, ${uiState.userName}",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.Gray
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        "${uiState.currentWeekVolume} kg",
                        style = MaterialTheme.typography.displaySmall.copy(
                            color = MediumBlue,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val progressPercentage = uiState.progressPercentage
                        Icon(
                            if (progressPercentage > 0) Icons.Default.KeyboardArrowUp else Icons.Default.ArrowDropDown,
                            contentDescription = "Tendencia",
                            tint = if (progressPercentage > 0) Color.Green else Color.Red,
                            modifier = Modifier.size(24.dp)
                        )

                        Spacer(modifier = Modifier.width(4.dp))

                        Text(
                            "${abs(progressPercentage)}% vs semana pasada",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.Gray
                            )
                        )
                    }
                }
            }

            // Sección de últimas sesiones
            if (uiState.recentSessions.isNotEmpty()) {
                Text(
                    text = "Últimas sesiones",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = DarkBlue,
                        fontWeight = FontWeight.Bold
                    )
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(uiState.recentSessions, key = { it.id }) { sessionData ->
                        DetailedSessionCard(
                            session = sessionData,
                            onClick = {
                                navController.navigate(Screen.SessionDetail.createRoute(sessionData.id))
                            },
                            showExercisePhotos = false,
                            showExerciseDetails = false
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No hay sesiones recientes",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = Color.Gray
                        )
                    )
                }
            }

            if (uiState.errorMessage != null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "Error: ${uiState.errorMessage}",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { viewModel.loadWeeklyProgressData() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MediumBlue,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Reintentar")
                        }
                    }
                }
            }
        }
    }
}