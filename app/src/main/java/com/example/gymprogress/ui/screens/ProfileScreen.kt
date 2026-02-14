package com.example.gymprogress.ui.screens

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.gymprogress.ui.components.MetricCard
import com.example.gymprogress.ui.viewModel.ProfileViewModel
import com.example.gymprogress.ui.utils.PdfPrinter
import com.example.gymprogress.ui.utils.ProfileHtmlFormatter
import java.text.SimpleDateFormat
import java.util.Locale

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val latestMeasurement by viewModel.latestBodyMeasurement.collectAsState()
    val context = LocalContext.current

    // Estados para los campos de texto del perfil
    var newNameState by remember(uiState.currentUserName) {
        mutableStateOf(uiState.currentUserName ?: "")
    }
    var weightState by remember(uiState.weight) {
        mutableStateOf(uiState.weight?.toString() ?: "")
    }
    var heightState by remember(uiState.height) {
        mutableStateOf(uiState.height?.toString() ?: "")
    }
    var ageState by remember(uiState.age) {
        mutableStateOf(uiState.age?.toString() ?: "")
    }
    var genderState by remember(uiState.gender) {
        mutableStateOf(uiState.gender ?: "No especificado")
    }
    var selectedImageUri by remember { mutableStateOf<String?>(null) }

    // Estados para los nuevos campos de BodyMeasurement
    var armState by remember(latestMeasurement) {
        mutableStateOf(latestMeasurement?.armCircumference?.toString() ?: "")
    }
    var chestState by remember(latestMeasurement) {
        mutableStateOf(latestMeasurement?.chestCircumference?.toString() ?: "")
    }
    var waistState by remember(latestMeasurement) {
        mutableStateOf(latestMeasurement?.waistCircumference?.toString() ?: "")
    }
    var hipState by remember(latestMeasurement) {
        mutableStateOf(latestMeasurement?.hipCircumference?.toString() ?: "")
    }
    var thighState by remember(latestMeasurement) {
        mutableStateOf(latestMeasurement?.thighCircumference?.toString() ?: "")
    }
    var calfState by remember(latestMeasurement) {
        mutableStateOf(latestMeasurement?.calfCircumference?.toString() ?: "")
    }
    var bodyFatState by remember(latestMeasurement) {
        mutableStateOf(latestMeasurement?.bodyFatPercentage?.toString() ?: "")
    }

    val pickMedia = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri.toString()
            viewModel.handleSelectedImage(uri)
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.saveSuccess, uiState.errorMessage) {
        when {
            uiState.saveSuccess -> {
                snackbarHostState.showSnackbar(
                    message = "Cambios guardados correctamente",
                    duration = SnackbarDuration.Short
                )
                viewModel.resetSaveSuccess()
            }
            uiState.errorMessage != null -> {
                snackbarHostState.showSnackbar(
                    message = "Error: ${uiState.errorMessage}",
                    duration = SnackbarDuration.Short
                )
                viewModel.resetErrorMessage()
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Mi Perfil",
                        color = MaterialTheme.colorScheme.onBackground,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    // BOTÓN DE IMPRESIÓN PDF
                    IconButton(
                        onClick = {
                            // 1. Calcular BMI para el reporte
                            val bmiString = viewModel.calculateBmi(uiState.weight, uiState.height)
                            val bmiValue = bmiString?.toDoubleOrNull() ?: 0.0
                            val bmiLabel = interpretBmi(bmiValue).first

                            // 2. Generar HTML
                            val htmlContent = ProfileHtmlFormatter.generateHtml(
                                userState = uiState,
                                latestMeasurement = latestMeasurement,
                                bmiValue = bmiValue,
                                bmiLabel = bmiLabel
                            )

                            // 3. Imprimir
                            PdfPrinter.printHtml(
                                context = context,
                                htmlContent = htmlContent,
                                jobName = "Reporte_Perfil_${uiState.currentUserName ?: "Usuario"}"
                            )
                        },
                        enabled = uiState.weight != null && uiState.height != null
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Print,
                            contentDescription = "Exportar a PDF",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            ProfileImageSection(
                selectedImageUri = selectedImageUri,
                profileImageUri = uiState.profileImageUri,
                onImageSelected = {
                    pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.size(150.dp)
            )

            // SECCIÓN INFORMACIÓN PERSONAL
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Información personal",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = newNameState,
                    onValueChange = { newNameState = it },
                    label = { Text("Nombre de usuario") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                OutlinedTextField(
                    value = weightState,
                    onValueChange = { weightState = it },
                    label = { Text("Peso (KG)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                OutlinedTextField(
                    value = heightState,
                    onValueChange = { heightState = it },
                    label = { Text("Altura (cm)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                OutlinedTextField(
                    value = ageState,
                    onValueChange = { ageState = it },
                    label = { Text("Edad") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                var expanded by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = genderState,
                        onValueChange = { /* ReadOnly */ },
                        label = { Text("Género") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expanded = !expanded },
                        readOnly = true,
                        trailingIcon = {
                            Icon(
                                Icons.Filled.ArrowDropDown,
                                "Desplegar",
                                Modifier.clickable { expanded = !expanded }
                            )
                        },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            disabledTextColor = MaterialTheme.colorScheme.onSurface,
                            disabledBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        listOf("Masculino", "Femenino", "No especificado").forEach { gender ->
                            DropdownMenuItem(
                                text = { Text(gender) },
                                onClick = {
                                    genderState = gender
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            // SECCIÓN MEDICIONES CORPORALES
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Mediciones Corporales (Opcional)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp)
                )

                OutlinedTextField(
                    value = armState,
                    onValueChange = { armState = it },
                    label = { Text("Brazo (cm)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                OutlinedTextField(
                    value = chestState,
                    onValueChange = { chestState = it },
                    label = { Text("Pecho (cm)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                OutlinedTextField(
                    value = waistState,
                    onValueChange = { waistState = it },
                    label = { Text("Cintura (cm)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                OutlinedTextField(
                    value = hipState,
                    onValueChange = { hipState = it },
                    label = { Text("Cadera (cm)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                OutlinedTextField(
                    value = thighState,
                    onValueChange = { thighState = it },
                    label = { Text("Muslo (cm)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                OutlinedTextField(
                    value = calfState,
                    onValueChange = { calfState = it },
                    label = { Text("Pantorrilla (cm)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                OutlinedTextField(
                    value = bodyFatState,
                    onValueChange = { bodyFatState = it },
                    label = { Text("% Grasa Corporal") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
            }

            Button(
                onClick = {
                    if (newNameState != (uiState.currentUserName ?: "")) viewModel.updateUserName(newNameState)
                    if (weightState != (uiState.weight?.toString() ?: "") ||
                        heightState != (uiState.height?.toString() ?: "") ||
                        ageState != (uiState.age?.toString() ?: "") ||
                        genderState != (uiState.gender ?: "No especificado")
                    ) {
                        viewModel.updateProfileDetails(
                            weightState.toDoubleOrNull(),
                            heightState.toDoubleOrNull(),
                            ageState.toIntOrNull(),
                            if (genderState == "No especificado") null else genderState
                        )
                    }

                    if (armState.isNotBlank() || chestState.isNotBlank() || waistState.isNotBlank() ||
                        hipState.isNotBlank() || thighState.isNotBlank() || calfState.isNotBlank() ||
                        bodyFatState.isNotBlank() ||
                        (latestMeasurement != null && (
                                (latestMeasurement?.armCircumference != null && armState.isBlank()) ||
                                        (latestMeasurement?.chestCircumference != null && chestState.isBlank()) ||
                                        (latestMeasurement?.waistCircumference != null && waistState.isBlank()) ||
                                        (latestMeasurement?.hipCircumference != null && hipState.isBlank()) ||
                                        (latestMeasurement?.thighCircumference != null && thighState.isBlank()) ||
                                        (latestMeasurement?.calfCircumference != null && calfState.isBlank()) ||
                                        (latestMeasurement?.bodyFatPercentage != null && bodyFatState.isBlank())
                                ))
                    ) {
                        viewModel.saveNewBodyMeasurement(
                            armState, chestState, waistState, hipState,
                            thighState, calfState, bodyFatState
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Guardar cambios", style = MaterialTheme.typography.labelLarge)
                }
            }

            // SECCIÓN DE ESTADÍSTICAS
            if (uiState.weight != null && uiState.height != null && uiState.height!! > 0) {
                val bmiValueString = viewModel.calculateBmi(uiState.weight, uiState.height)
                val bmiValue = bmiValueString?.toDoubleOrNull() ?: 0.0
                val bmiInterpretation = interpretBmi(bmiValue)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Tus estadísticas",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    BmiCard(bmiValue, bmiInterpretation)

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        MetricCard("Peso", "${uiState.weight} kg", Modifier.weight(1f))
                        MetricCard("Altura", "${uiState.height} cm", Modifier.weight(1f))
                    }

                    uiState.age?.let {
                        MetricCard("Edad", "$it años", Modifier.fillMaxWidth())
                    }

                    latestMeasurement?.let { measurement ->
                        Text(
                            "Última Medición Corporal (${measurement.date.toFormattedString()})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                        )

                        measurement.armCircumference?.let {
                            MetricCard("Brazo", "$it cm", Modifier.fillMaxWidth().padding(vertical = 4.dp))
                        }
                        measurement.chestCircumference?.let {
                            MetricCard("Pecho", "$it cm", Modifier.fillMaxWidth().padding(vertical = 4.dp))
                        }
                        measurement.waistCircumference?.let {
                            MetricCard("Cintura", "$it cm", Modifier.fillMaxWidth().padding(vertical = 4.dp))
                        }
                        measurement.hipCircumference?.let {
                            MetricCard("Cadera", "$it cm", Modifier.fillMaxWidth().padding(vertical = 4.dp))
                        }
                        measurement.thighCircumference?.let {
                            MetricCard("Muslo", "$it cm", Modifier.fillMaxWidth().padding(vertical = 4.dp))
                        }
                        measurement.calfCircumference?.let {
                            MetricCard("Pantorrilla", "$it cm", Modifier.fillMaxWidth().padding(vertical = 4.dp))
                        }
                        measurement.bodyFatPercentage?.let {
                            MetricCard("% Grasa", "$it %", Modifier.fillMaxWidth().padding(vertical = 4.dp))
                        }
                    }

                    Text(
                        "Recuerda: El IMC es una guía general. Consulta a un profesional para una evaluación completa.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}

fun interpretBmi(bmiValue: Double): Pair<String, Color> {
    return when {
        bmiValue < 18.5 -> Pair("Podría ser un poco bajo", Color(0xFF2196F3))
        bmiValue < 25 -> Pair("Peso saludable", Color(0xFF4CAF50))
        bmiValue < 30 -> Pair("Podrías estar en el rango de sobrepeso", Color(0xFFFFC107))
        bmiValue < 35 -> Pair("Nivel de obesidad I", Color(0xFFFF9800))
        bmiValue < 40 -> Pair("Nivel de obesidad II", Color(0xFFF44336))
        else -> Pair("Nivel de obesidad III", Color(0xFFD32F2F))
    }
}

fun java.util.Date.toFormattedString(): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return sdf.format(this)
}

@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
fun BmiScaleBar(bmiValue: Double) {
    val density = LocalDensity.current
    val screenWidthPx = with(density) { LocalConfiguration.current.screenWidthDp.dp.toPx() }
    val cardInternalHorizontalPadding = 16.dp * 2
    val availableWidthPx = screenWidthPx - with(density) { (24.dp * 2).toPx() + cardInternalHorizontalPadding.toPx() }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
                    .align(Alignment.Center)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF2196F3), Color(0xFF4CAF50), Color(0xFFFFC107),
                                Color(0xFFFF9800), Color(0xFFF44336)
                            )
                        ),
                        shape = MaterialTheme.shapes.small
                    )
            )

            val normalizedBmi = bmiValue.coerceIn(15.0, 40.0)
            val positionFraction = ((normalizedBmi - 15.0) / (40.0 - 15.0)).toFloat()
            val indicatorOffsetPx = (availableWidthPx * positionFraction)
                .coerceIn(0f, availableWidthPx - with(density) { 2.dp.toPx() })

            Canvas(
                modifier = Modifier
                    .fillMaxHeight()
                    .align(Alignment.CenterStart)
                    .offset(x = with(density) { indicatorOffsetPx.toDp() })
            ) {
                drawLine(
                    color = Color.Black,
                    start = Offset(0f, (size.height - 20.dp.toPx()) / 2),
                    end = Offset(0f, (size.height + 20.dp.toPx()) / 2),
                    strokeWidth = 2.dp.toPx()
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("15", style = MaterialTheme.typography.labelSmall)
            Text("18.5", style = MaterialTheme.typography.labelSmall)
            Text("25", style = MaterialTheme.typography.labelSmall)
            Text("30", style = MaterialTheme.typography.labelSmall)
            Text("40+", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BmiCard(bmiValue: Double, interpretation: Pair<String, Color>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Índice de Masa Corporal (IMC)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Text(
                String.format("%.1f", bmiValue),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                interpretation.first,
                style = MaterialTheme.typography.bodyLarge,
                color = interpretation.second,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(12.dp))
            BmiScaleBar(bmiValue)
            Spacer(Modifier.height(12.dp))
            Text(
                "Ten en cuenta que el IMC no considera la masa muscular y es solo una estimación.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ProfileImageSection(
    selectedImageUri: String?,
    profileImageUri: String?,
    onImageSelected: () -> Unit,
    modifier: Modifier = Modifier
) {
    val imageUriToDisplay = selectedImageUri ?: profileImageUri

    Box(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onImageSelected)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (imageUriToDisplay != null) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(Uri.parse(imageUriToDisplay))
                    .crossfade(true)
                    .build(),
                contentDescription = "Imagen de perfil",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = "Cambiar imagen",
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                    .padding(6.dp)
                    .size(20.dp)
            )
        } else {
            Icon(
                imageVector = Icons.Default.AddAPhoto,
                contentDescription = "Añadir foto de perfil",
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}