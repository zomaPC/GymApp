package com.example.gymprogress.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.gymprogress.ui.components.AnimatedGeminiBackground
import androidx.compose.ui.graphics.Color

data class RoutineDay(
    val dayName: String,
    val exercises: List<String>
)

data class Routine(
    val title: String,
    val description: String,
    val frequency: String,
    val schedule: List<RoutineDay>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasicRoutinesScreen(
    navController: NavController
) {
    val routines = remember { getBasicRoutines() }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedGeminiBackground()

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Rutinas Básicas", color = Color.White) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White
                    ),
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Color.White)
                        }
                    }
                )
            }
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "Selecciona una estructura para ver el detalle",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                items(routines) { routine ->
                    RoutineCard(routine = routine)
                }
            }
        }
    }
}

@Composable
fun RoutineCard(routine: Routine) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
        )
    ) {
        Column(
            modifier = Modifier
                .clickable { expanded = !expanded }
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = routine.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = routine.frequency,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Colapsar" else "Expandir",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = routine.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                routine.schedule.forEach { day ->
                    Text(
                        text = day.dayName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.padding(start = 8.dp, bottom = 8.dp, top = 4.dp)) {
                        day.exercises.forEach { exercise ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.FitnessCenter,
                                    contentDescription = null,
                                    modifier = Modifier.size(12.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = exercise,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun getBasicRoutines(): List<Routine> {
    return listOf(
        Routine(
            title = "Full Body (Cuerpo Completo)",
            description = "Ideal para principiantes o personas con poco tiempo. Entrenas todo el cuerpo en cada sesión.",
            frequency = "2 - 3 Días por semana",
            schedule = listOf(
                RoutineDay(
                    "Día A",
                    listOf("Sentadilla Goblet o Barra", "Press Banca Plano", "Remo con Barra", "Press Militar", "Plancha Abdominal")
                ),
                RoutineDay(
                    "Día B",
                    listOf("Peso Muerto", "Dominadas o Jalón al pecho", "Press Inclinado con mancuernas", "Zancadas", "Elevaciones Laterales")
                )
            )
        ),
        Routine(
            title = "Torso / Pierna",
            description = "Divide el entrenamiento en parte superior e inferior. Permite mayor volumen por grupo muscular.",
            frequency = "4 Días por semana",
            schedule = listOf(
                RoutineDay(
                    "Día 1: Torso (Fuerza)",
                    listOf("Press Banca", "Remo Pendlay", "Press Militar", "Dominadas")
                ),
                RoutineDay(
                    "Día 2: Pierna (Fuerza)",
                    listOf("Sentadilla", "Peso Muerto Rumano", "Prensa de Piernas", "Elevación de Talones")
                ),
                RoutineDay(
                    "Día 3: Torso (Hipertrofia)",
                    listOf("Press Inclinado Mancuernas", "Remo Gironda", "Elevaciones Laterales", "Curl de Bíceps", "Extensión de Tríceps")
                ),
                RoutineDay(
                    "Día 4: Pierna (Hipertrofia)",
                    listOf("Sentadilla Búlgara", "Hip Thrust", "Extensiones de Cuádriceps", "Curl Femoral")
                )
            )
        ),
        Routine(
            title = "Push / Pull / Legs (Empuje / Tracción / Pierna)",
            description = "Frecuencia alta y gran volumen. Ideal para intermedios/avanzados con buena recuperación.",
            frequency = "6 Días por semana",
            schedule = listOf(
                RoutineDay(
                    "Día de Empuje (Push)",
                    listOf("Press Banca", "Press Militar", "Fondos en paralelas", "Aperturas con mancuernas", "Extensiones de Tríceps")
                ),
                RoutineDay(
                    "Día de Tracción (Pull)",
                    listOf("Peso Muerto", "Dominadas", "Remo con Barra", "Curl con Barra", "Face Pulls")
                ),
                RoutineDay(
                    "Día de Pierna (Legs)",
                    listOf("Sentadilla", "Prensa", "Peso Muerto Rumano", "Zancadas", "Gemelos")
                )
            )
        ),
        Routine(
            title = "Híbrida (Full Body + Torso/Pierna)",
            description = "Combina frecuencia con días específicos. Muy flexible.",
            frequency = "3 - 5 Días por semana",
            schedule = listOf(
                RoutineDay(
                    "Día 1: Full Body",
                    listOf("Sentadilla", "Press Banca", "Dominadas")
                ),
                RoutineDay(
                    "Día 2: Torso",
                    listOf("Press Militar", "Remo con Mancuerna", "Press Inclinado", "Bíceps/Tríceps")
                ),
                RoutineDay(
                    "Día 3: Pierna",
                    listOf("Peso Muerto", "Prensa", "Curl Femoral", "Gemelos")
                )
            )
        )
    )
}
