package com.example.gymprogress.ui.screens

import android.content.Intent
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.gymprogress.domain.model.Session
import com.example.gymprogress.domain.model.relations.ExerciseWithSets
import com.example.gymprogress.ui.components.ErrorCard
import com.example.gymprogress.ui.components.ExerciseDetailCard
import com.example.gymprogress.ui.components.ExpandableImageCard
import com.example.gymprogress.ui.components.SectionCard
import com.example.gymprogress.ui.viewModel.PrDetailViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrDetailScreen(
    navController: NavController,
    viewModel: PrDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var isImageExpanded by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.background(MaterialTheme.colorScheme.background),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("PRs de la Sesión", style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground
                ),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (uiState.session != null && uiState.exercises.isNotEmpty()) {
                        val sessionText = remember(uiState.session, uiState.exercises) {
                            formatPrSessionAsText(uiState.session!!, uiState.exercises)
                        }

                        IconButton(onClick = {
                            clipboardManager.setText(AnnotatedString(sessionText))
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    message = "Récords copiados al portapapeles",
                                    duration = SnackbarDuration.Short
                                )
                            }
                        }) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copiar PRs")
                        }

                        IconButton(onClick = {
                            val sendIntent: Intent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, sessionText)
                                putExtra(Intent.EXTRA_SUBJECT, "Mis PRs de la Sesión")
                                type = "text/plain"
                            }
                            val shareIntent = Intent.createChooser(sendIntent, "Compartir PRs Vía")
                            context.startActivity(shareIntent)
                        }) {
                            Icon(Icons.Filled.Share, contentDescription = "Compartir PRs")
                        }
                    }
                }
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = if (isImageExpanded) 0.dp else paddingValues.calculateTopPadding(),
                    bottom = paddingValues.calculateBottomPadding()
                )
        ) {
            when {
                uiState.isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                uiState.errorMessage != null -> ErrorCard(message = uiState.errorMessage ?: "Error desconocido")
                uiState.session != null -> PrSessionContent(
                    session = uiState.session!!,
                    exercises = uiState.exercises, // Usamos la lista filtrada
                    isImageExpanded = isImageExpanded,
                    onImageExpandChange = { isImageExpanded = it }
                )
                else -> ErrorCard(message = "Sesión no encontrada")
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun PrSessionContent(
    session: Session,
    exercises: List<ExerciseWithSets>, // Recibimos la lista filtrada
    isImageExpanded: Boolean,
    onImageExpandChange: (Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            if (!session.sessionImageFilePath.isNullOrBlank()) {
                ExpandableImageCard(
                    imagePath = session.sessionImageFilePath,
                    contentDescription = "Imagen de la Sesión",
                    isExpanded = isImageExpanded,
                    onExpandChange = onImageExpandChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (isImageExpanded) Modifier.fillMaxHeight() else Modifier.height(160.dp)
                        )
                )
            }
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = LocalDate.parse(session.date).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Día: ${session.day}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (!session.notes.isNullOrBlank()) {
            item {
                SectionCard(title = "Notas de la Sesión") {
                    Text(
                        text = session.notes!!,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        if (exercises.isNotEmpty()) {
            item {
                Text(
                    text = "Ejercicios (Set más pesado)",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            }
            items(exercises) { exercise -> // Usamos la lista filtrada
                ExerciseDetailCard(exercise = exercise)
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun formatPrSessionAsText(session: Session, exercises: List<ExerciseWithSets>, defaultWeightUnit: String = "kg"): String {
    val builder = StringBuilder()
    val dateFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)
    builder.append("Récords de la Sesión:\n")
    builder.append("----------------------\n")
    builder.append("Fecha: ${LocalDate.parse(session.date).format(dateFormatter)}\n")
    builder.append("Día: ${session.day}\n")
    if (!session.notes.isNullOrBlank()) {
        builder.append("\nNotas: ${session.notes}\n")
    }
    if (exercises.isNotEmpty()) {
        builder.append("\nEjercicios (Set más pesado):\n")
        builder.append("----------------------\n")
        exercises.forEachIndexed { exerciseIndex, exercise ->
            builder.append("\n${exerciseIndex + 1}. ${exercise.exercise.name.uppercase()}:\n")
            exercise.sets.firstOrNull()?.let {
                builder.append("   - ${it.reps} reps con ${it.weight} $defaultWeightUnit\n")
            }
        }
    }
    builder.append("\n--- Fin de los Récords ---")
    return builder.toString()
}