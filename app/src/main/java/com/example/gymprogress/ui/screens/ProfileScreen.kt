package com.example.gymprogress.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.gymprogress.ui.viewModel.ProfileViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.gymprogress.ui.components.SpacerHorizontal


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var newNameState by remember(uiState.currentUserName) { mutableStateOf(uiState.currentUserName) }
    var selectedImageUri by remember { mutableStateOf<String?>(null) }

    val pickMedia = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri.toString()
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
                viewModel.resetSaveSuccess()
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
            }

            // Botón de guardar
            Button(
                onClick = {
                    if (newNameState.isNotBlank() && newNameState != uiState.currentUserName) {
                        viewModel.updateUserName(newNameState)
                    }
                    if (selectedImageUri != null && selectedImageUri != uiState.profileImageUri) {
                        viewModel.updateProfileImageUri(selectedImageUri)
                    }
                },
                enabled = (newNameState.isNotBlank() && newNameState != uiState.currentUserName) ||
                        (selectedImageUri != null && selectedImageUri != uiState.profileImageUri),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = MaterialTheme.shapes.medium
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