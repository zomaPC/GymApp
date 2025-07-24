package com.example.gymprogress.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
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
  //  var genderSate by remember(uiState.gender) { mutableStateOf(uiState.gender ?: "") }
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

    // Correcto: se actualiza si uiState.gender cambia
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
                //viewModel.resetErrorMessage()
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Mi Perfil",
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
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Espacio superior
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
                        modifier = Modifier.fillMaxWidth()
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
        }
        if (uiState.weight != null && uiState.height != null) {
            Column (
                modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
            ){
                Text(
                    "Estadisticas",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                //calculo de IMC
                val bmi = uiState.weight?.let { weight ->
                    uiState.height?.let { height ->
                        if (height > 0) {
                            String.format("%.1f", weight / ((height / 100) * (height / 100)))
                        } else null
                    }
                }
                if(bmi != null){
                    Row(modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                        ){
                        Text("IMC (recuerda que es un aproximado y cada cuerpo es distinto)")
                        Text(bmi, fontWeight = FontWeight.Bold)
                    }

                }
            }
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