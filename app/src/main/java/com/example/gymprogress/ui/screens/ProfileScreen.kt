package com.example.gymprogress.ui.screens

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CameraAlt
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.gymprogress.ui.components.SpacerHorizontal
import com.example.gymprogress.ui.viewModel.ProfileViewModel


@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsState()
    var newNameState by remember(uiState.currentUserName) {
        mutableStateOf(uiState.currentUserName) }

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
    val pickMedia = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri.toString()
            viewModel.handleSelectedImage(uri)
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }

    // Efectos para mostrar mensajes
    LaunchedEffect(uiState.saveSuccess, uiState.errorMessage) {
        when {
            uiState.saveSuccess -> {
                snackbarHostState.showSnackbar(
                    message = "Cambios guardados correctamente",
                    duration = SnackbarDuration.Short
                )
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
        modifier = Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
        ,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Mi Perfil",
                        color = MaterialTheme.colorScheme.onBackground,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Medium
                        )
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
                .padding(horizontal = 24.dp)
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {

            SpacerHorizontal(16.dp)

            // Sección de imagen de perfil
            ProfileImageSection(
                selectedImageUri = selectedImageUri,
                profileImageUri = uiState.profileImageUri,
                onImageSelected = { pickMedia.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier.size(150.dp)
            )
SpacerHorizontal(24.dp)
            // Sección de información del usuario
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Información personal",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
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
    shape = MaterialTheme.shapes.medium ,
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
                        onValueChange = { genderState = it },
                        label = { Text("Género") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expanded = !expanded },
                        readOnly = true,
                        trailingIcon = {
                            Icon(
                                Icons.Filled.ArrowDropDown,
                                contentDescription = "Icono de flecha",
                                modifier = Modifier.clickable { expanded = !expanded }
                            )
                        },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    DropdownMenu(
                      expanded = expanded,
                      onDismissRequest = { expanded = false }
                    ){
                        listOf("Masculino", "Femenino","No especificado").forEach { gender ->
                            DropdownMenuItem(
                                text = { Text(text = gender) },
                                onClick = {
                                    genderState = gender
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
            SpacerHorizontal(24.dp)
            // Botón de guardar
            Button(
                onClick = {
             viewModel.updateUserName(newNameState)
                    viewModel.updateProfileDetails(
                        weight = weightState.toDoubleOrNull(),
                        height = heightState.toDoubleOrNull(),
                        age = ageState.toIntOrNull(),
                        gender = genderState.ifEmpty{null}
                    )
                },
                modifier = Modifier.fillMaxWidth(),

            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        "Guardar cambios",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            SpacerHorizontal(16.dp)
            // SECCIÓN DE ESTADÍSTICAS
            if (uiState.weight != null && uiState.height != null) {
                val bmiValue = uiState.weight!! / ((uiState.height!! / 100) * (uiState.height!! / 100))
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

                    // Tarjeta de IMC
                    BmiCard(
                        bmiValue = bmiValue,
                        interpretation = bmiInterpretation
                    )

                    // Otras métricas
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        MetricCard(
                            title = "Peso",
                            value = "${uiState.weight} kg",
                            modifier = Modifier.weight(1f)
                        )

                        MetricCard(
                            title = "Altura",
                            value = "${uiState.height} cm",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (uiState.age != null) {
                        MetricCard(
                            title = "Edad",
                            value = "${uiState.age} años",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Text(
                        text = "Recuerda: El IMC es una guía general. Consulta a un profesional para una evaluación completa.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// Función para interpretar el IMC
private fun interpretBmi(bmiValue: Double): Pair<String, Color> {
    return when {
        bmiValue < 18.5 -> Pair("Bajo peso", Color(0xFF2196F3)) // Azul
        bmiValue < 25 -> Pair("Peso normal", Color(0xFF4CAF50)) // Verde
        bmiValue < 30 -> Pair("Sobrepeso", Color(0xFFFFC107)) // Amarillo
        bmiValue < 35 -> Pair("Obesidad grado I", Color(0xFFFF9800)) // Naranja
        bmiValue < 40 -> Pair("Obesidad grado II", Color(0xFFF44336)) // Rojo
        else -> Pair("Obesidad grado III", Color(0xFFD32F2F)) // Rojo oscuro
    }
}

// Componente para mostrar la tarjeta de IMC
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

            SpacerHorizontal(8.dp)

            Text(
                text = String.format("%.1f", bmiValue),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold
            )

            SpacerHorizontal(4.dp)

            Text(
                text = interpretation.first,
                style = MaterialTheme.typography.bodyLarge,
                color = interpretation.second,
                fontWeight = FontWeight.Medium
            )

            SpacerHorizontal(12.dp)

            // Barra visual de IMC
            BmiScaleBar(bmiValue)
        }
    }
}

// Componente para la barra visual de IMC
@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
fun BmiScaleBar(bmiValue: Double) {
    val ranges = listOf(
        Triple(0.0, 18.5, "Bajo peso"),
        Triple(18.5, 25.0, "Normal"),
        Triple(25.0, 30.0, "Sobrepeso"),
        Triple(30.0, 40.0, "Obesidad"),
        Triple(40.0, 50.0, "Obesidad severa")
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF2196F3), // Azul (bajo peso)
                        Color(0xFF4CAF50), // Verde (normal)
                        Color(0xFFFFC107), // Amarillo (sobrepeso)
                        Color(0xFFFF9800), // Naranja (obesidad I)
                        Color(0xFFF44336)  // Rojo (obesidad II+)
                    )
                ),
                shape = MaterialTheme.shapes.small
            )
    ) {
        // Indicador de posición actual
        val position = ((bmiValue.coerceIn(15.0, 40.0) - 15.0) / 25.0).coerceIn(0.0, 1.0)

        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = (position * LocalConfiguration.current.screenWidthDp.dp * 0.8f))
                .size(4.dp, 30.dp)
                .background(Color.Black, CircleShape)
        )


        Text(
            text = String.format("%.1f", bmiValue),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-20).dp)
        )
    }

    // Etiquetas de los rangos
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("15", style = MaterialTheme.typography.labelSmall)
        Text("25", style = MaterialTheme.typography.labelSmall)
        Text("30", style = MaterialTheme.typography.labelSmall)
        Text("40", style = MaterialTheme.typography.labelSmall)
    }
}

// Componente para métricas individuales
@Composable
fun MetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SpacerHorizontal(4.dp)
            Text(
                value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ProfileImageSection(
    selectedImageUri: String?,
    profileImageUri: String?,
    onImageSelected: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentImageUriToDisplay = selectedImageUri?.let { Uri.parse(it) }
        ?: profileImageUri?.let { Uri.parse(it) }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onImageSelected)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (currentImageUriToDisplay != null) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(currentImageUriToDisplay)
                    .crossfade(true)
                    .build(),
                contentDescription = "Imagen de perfil",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                Icons.Filled.AccountCircle,
                contentDescription = "Imagen de perfil por defecto",
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Icono de cámara superpuesto
        Icon(
            imageVector = Icons.Filled.CameraAlt,
            contentDescription = "Cambiar imagen",
            tint = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .background(
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                    CircleShape
                )
                .padding(8.dp)
                .size(24.dp)
        )
    }
}