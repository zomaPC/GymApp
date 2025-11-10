package com.example.gymprogress.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.gymprogress.ui.components.VolumeComparisonBars
import com.example.gymprogress.ui.components.WeeklyProgressCard
import com.example.gymprogress.ui.theme.DarkBlue
import com.example.gymprogress.ui.theme.MediumBlue
import com.example.gymprogress.ui.viewModel.DashboardViewModel
import kotlinx.coroutines.launch


@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: DashboardViewModel = hiltViewModel()


) {

    val uiState = viewModel.uiState.collectAsState().value
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()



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
                Spacer(modifier = Modifier.height(12.dp))
                NavigationDrawerItem(
                    label = { Text("1 RM") },
                    selected = false,
                    onClick = { navController.navigate(Screen.RMScreen.route) }
                )
                NavigationDrawerItem(
                    label = { Text("PR") },
                    selected = false,
                    onClick = { navController.navigate(Screen.PrScreen.route) }
                )
                NavigationDrawerItem(
                    label = { Text("Conversor") },
                    selected = false,
                    onClick = { navController.navigate(Screen.UnitConverterTool.route) }
                )
                NavigationDrawerItem(
                    label = { Text("Metas") },
                    selected = false,
                    onClick = { navController.navigate(Screen.GoalsScreen.route) }
                )
                ///BottomNavItem("Metas", Icons.Filled.Flag, Screen.GoalsScreen.route), // Ícono de Bandera para Metas
            }
        }
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                //.navigationBarsPadding()
                .background(MaterialTheme.colorScheme.background),

            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "Mi Progreso",
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            scope.launch {
                                drawerState.apply {
                                    if (isClosed) open() else close()
                                }
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menu"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                        navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                        actionIconContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    actions = {
                        IconButton(onClick = { navController.navigate(Screen.Profile.route) },
                            modifier = Modifier.padding(end = 20.dp)
                            ) {
                            val imageUriString = uiState.profileImageUri
                            val showImage = imageUriString != null

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, MaterialTheme.colorScheme.onPrimary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (showImage) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(imageUriString)
                                            .crossfade(true)
                                            .placeholder(drawableResId = android.R.drawable.ic_menu_camera)
                                            .error(drawableResId = android.R.drawable.ic_menu_camera)
                                            .build(),
                                        contentDescription = "Perfil",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .border(1.dp, Color.White, CircleShape),
                                        contentScale = ContentScale.Crop
                                    )

                                } else {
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
            },

            ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                WeeklyProgressCard(
                    userName = uiState.userName,
                    currentWeekVolume = uiState.currentWeekVolume,
                    lastWeekVolume = uiState.lastWeekVolume,
                    progressPercentage = uiState.progressPercentage
                )

                Spacer(modifier = Modifier.height(8.dp))
                VolumeComparisonBars(
                    currentVolume = uiState.currentWeekVolume,
                    lastVolume = uiState.lastWeekVolume,
                    modifier = Modifier.fillMaxWidth()
                )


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

                        ) {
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
}
