package com.example.gymprogress.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.gymprogress.navigation.Screen
import com.example.gymprogress.ui.components.DetailedSessionCard
import com.example.gymprogress.ui.components.VolumeComparisonBars
import com.example.gymprogress.ui.components.WeeklyProgressCard
import com.example.gymprogress.ui.theme.DarkBlue
import com.example.gymprogress.ui.theme.MediumBlue
import com.example.gymprogress.ui.viewModel.DashboardViewModel
import kotlinx.coroutines.launch

data class DrawerItem(val label: String, val icon: ImageVector, val screenRoute: String)

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentScreen = navBackStackEntry?.destination?.route

    val drawerItems = remember {
        listOf(
            DrawerItem("Rutinas Básicas",
                Icons.AutoMirrored.Filled.List, Screen.BasicRoutinesScreen.route), // <-- Nueva opción
            DrawerItem("Cálculo de 1RM", Icons.Filled.Calculate, Screen.RMScreen.route),
            DrawerItem("Récords Personales", Icons.Filled.Star, Screen.PrScreen.route),
            DrawerItem("Metas", Icons.Filled.Flag, Screen.GoalsScreen.route),
            DrawerItem("Progreso", Icons.Filled.BarChart, Screen.Progress.route),
            DrawerItem("Conversor de Unidades", Icons.Filled.SyncAlt, Screen.UnitConverterTool.route),
            DrawerItem("Temporizador", Icons.Filled.Timer, Screen.RestTimerScreen.route),
            DrawerItem("Generar con IA", Icons.Filled.AutoAwesome, Screen.GenerateRoutineScreen.route),
            DrawerItem("Escanear Comida", Icons.Filled.CameraAlt, Screen.FoodScannerScreen.route),
            DrawerItem("Historial de Comidas", Icons.Filled.Restaurant, Screen.MealHistoryScreen.route)
        )
    }

    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MediumBlue)
        }
        return
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Herramientas", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
                }
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))
                drawerItems.forEach { item ->
                    NavigationDrawerItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = item.screenRoute == currentScreen,
                        onClick = {
                            scope.launch {
                                drawerState.close()
                                navController.navigate(item.screenRoute)
                            }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Fondo animado estilo Gemini
            com.example.gymprogress.ui.components.AnimatedGeminiBackground()

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent, // Hacemos el Scaffold transparente
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                "Mi Progreso",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = {
                                scope.launch { drawerState.open() }
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = "Menu",
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent, // TopAppBar transparente
                            titleContentColor = MaterialTheme.colorScheme.onBackground,
                            navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                            actionIconContentColor = MaterialTheme.colorScheme.onBackground
                        ),
                        actions = {
                            IconButton(
                                onClick = { navController.navigate(Screen.Profile.route) },
                                modifier = Modifier.padding(end = 20.dp)
                            ) {
                                val imageUriString = uiState.profileImageUri
                                val showImage = imageUriString != null
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (showImage) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(LocalContext.current)
                                                .data(imageUriString).crossfade(true).build(),
                                            contentDescription = "Perfil",
                                            modifier = Modifier.fillMaxSize()
                                                .border(1.dp, MaterialTheme.colorScheme.onBackground, CircleShape),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Icon(
                                            Icons.Filled.AccountCircle,
                                            contentDescription = "Perfil",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }
                        }
                    )
                }
            ) { paddingValues ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        WeeklyProgressCard(
                            userName = uiState.userName,
                            currentWeekVolume = uiState.currentWeekVolume,
                            lastWeekVolume = uiState.lastWeekVolume,
                            progressPercentage = uiState.progressPercentage
                        )
                    }

                    item {
                        VolumeComparisonBars(
                            currentVolume = uiState.currentWeekVolume,
                            lastVolume = uiState.lastWeekVolume,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (uiState.recentSessions.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Últimas sesiones",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        color = MaterialTheme.colorScheme.onBackground,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                TextButton(onClick = { navController.navigate(Screen.History.route) }) {
                                    Text("Ver todo", color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }

                        items(uiState.recentSessions, key = { it.id }) { sessionData ->
                            DetailedSessionCard(
                                session = sessionData,
                                onClick = {
                                    navController.navigate(
                                        Screen.SessionDetail.createRoute(
                                            sessionData.id
                                        )
                                    )
                                },
                                showExercisePhotos = false,
                                showExerciseDetails = false
                            )
                        }
                    } else if (uiState.errorMessage == null) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "No hay sesiones recientes",
                                    style = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                )
                            }
                        }
                    }

                    if (uiState.errorMessage != null) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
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
                                    ) { Text("Reintentar") }
                                }
                            }
                        }
                    }
                }

                // Globito de Onboarding (Guía)
                if (uiState.showOnboarding) {
                    com.example.gymprogress.ui.components.OnboardingTooltip(
                        text = "¡Empieza aquí! Crea tu sesión del día.",
                        onDismiss = { viewModel.dismissOnboarding() },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 16.dp)
                            .fillMaxWidth(0.5f) // Centrado aproximadamente sobre el botón "Sesión"
                            .offset(x = (-30).dp) // Ajuste manual para que coincida con el 2do icono (Sesión)
                    )
                }
            }
        }
    }
}
