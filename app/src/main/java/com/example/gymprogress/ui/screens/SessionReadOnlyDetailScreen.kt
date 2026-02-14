package com.example.gymprogress.ui.screens

import android.content.Intent
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Repeat // Cambiado a Repeat para mejor semántica
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.gymprogress.domain.model.Session
import com.example.gymprogress.navigation.Screen // IMPORTANTE: Importar Screen para usar createRoute
import com.example.gymprogress.ui.components.ErrorCard
import com.example.gymprogress.ui.components.ExerciseCard
import com.example.gymprogress.ui.components.ExpandableImageCard
import com.example.gymprogress.ui.components.SectionCard
import com.example.gymprogress.ui.viewModel.SessionReadOnlyDetailViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import com.example.gymprogress.ui.utils.PdfPrinter
import com.example.gymprogress.ui.utils.SessionHtmlFormatter
import androidx.compose.material.icons.filled.Print

@RequiresApi(Build.VERSION_CODES.O)
private fun formatSessionDetailsAsText(session: Session, defaultWeightUnit: String = "kg"): String {
    val builder = StringBuilder()
    val dateFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)

    builder.append("Detalles de la Sesión:\n")
    builder.append("----------------------\n")
    builder.append("Fecha: ${LocalDate.parse(session.date).format(dateFormatter)}\n")
    builder.append("Día: ${session.day}\n")

    if (!session.notes.isNullOrBlank()) {
        builder.append("\nNotas de la Sesión:\n")
        builder.append("${session.notes}\n")
    }

    if (session.exercises.isNotEmpty()) {
        builder.append("\nEjercicios Realizados:\n")
        builder.append("----------------------\n")
        session.exercises.forEachIndexed { exerciseIndex, exercise ->
            builder.append("\n${exerciseIndex + 1}. ${exercise.name.uppercase()}:\n")
            if (!exercise.notes.isNullOrBlank()) {
                builder.append("   Notas del Ejercicio: ${exercise.notes}\n")
            }

            exercise.sets.forEachIndexed { setIndex, currentSet ->
                builder.append("   - Set ${setIndex + 1}: ")
                builder.append("${currentSet.reps} reps")

                if (currentSet.weight > 0) {
                    builder.append(" con ${currentSet.weight} $defaultWeightUnit")
                }

                if (currentSet.restTime != null) {
                    builder.append(" (Descanso: ${currentSet.restTime}s)")
                }
                builder.append("\n")
            }
        }
    } else {
        builder.append("\nNo se registraron ejercicios para esta sesión.\n")
    }
    builder.append("\n--- Fin de la Sesión ---")
    return builder.toString()
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionReadOnlyDetailScreen(
    navController: NavController,
    viewModel: SessionReadOnlyDetailViewModel = hiltViewModel()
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
                title = { Text("Detalles de la Sesión", style = MaterialTheme.typography.titleLarge) },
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
                    if (uiState.session != null) {
                        val sessionText = remember(uiState.session) {
                            formatSessionDetailsAsText(uiState.session!!)
                        }

                        // Botón Copiar
                        IconButton(onClick = {
                            clipboardManager.setText(AnnotatedString(sessionText))
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    message = "Detalles copiados al portapapeles",
                                    duration = SnackbarDuration.Short
                                )
                            }
                        }) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copiar Detalles")
                        }

                        // Botón Compartir
                        IconButton(onClick = {
                            val sendIntent: Intent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, sessionText)
                                putExtra(Intent.EXTRA_SUBJECT, "Detalles de mi Sesión de Gimnasio")
                                type = "text/plain"
                            }
                            val shareIntent = Intent.createChooser(sendIntent, "Compartir Sesión Vía")
                            context.startActivity(shareIntent)
                        }) {
                            Icon(Icons.Filled.Share, contentDescription = "Compartir Detalles")
                        }
                        IconButton(onClick = {
                            // Generamos el HTML bonito
                            val htmlContent = SessionHtmlFormatter.generateHtml(uiState.session!!)

                            // Llamamos al impresor
                            PdfPrinter.printHtml(
                                context = context,
                                htmlContent = htmlContent,
                                jobName = "Entrenamiento_${uiState.session!!.date}"
                            )
                        }) {
                            Icon(
                                Icons.Filled.Print, // Usa Print o PictureAsPdf
                                contentDescription = "Exportar a PDF"
                            )
                        }

                        // BOTÓN NUEVO: REPETIR RUTINA
                        IconButton(
                            onClick = {
                                // Navegamos a Nueva Sesión pero enviando el ID de ESTA sesión como plantilla
                                val route = Screen.NewSession.createRoute(sourceSessionId = uiState.session!!.id)
                                navController.navigate(route)
                            }
                        ) {
                            Icon(
                                Icons.Filled.Repeat, // Usando Repeat para mejor semántica
                                contentDescription = "Repetir esta rutina"
                            )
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
                uiState.session != null -> SessionContent(
                    session = uiState.session!!,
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
private fun SessionContent(
    session: Session,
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
                            if (isImageExpanded) {
                                Modifier.fillMaxHeight()
                            } else {
                                Modifier.height(160.dp)
                            }
                        )
                )
            }
        }

        // Fecha y Día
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

        // Notas de la Sesión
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

        // Ejercicios
        if (session.exercises.isNotEmpty()) {
            item {
                Text(
                    text = "Ejercicios",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            }

            items(session.exercises) { exercise ->
                ExerciseCard(
                    exercise = exercise,
                    isImageExpanded = isImageExpanded,
                    onImageExpandChange = onImageExpandChange
                )
            }
        }
    }
}