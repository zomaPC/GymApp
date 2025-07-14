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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.gymprogress.ui.viewModel.ProfileViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController, // Mantén NavController si lo necesitas para la TopAppBar u otras acciones
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var newNameState by remember(uiState.currentUserName) { mutableStateOf(uiState.currentUserName) }

    var selectedImageUri by remember { mutableStateOf<String?>(null) }

    val pickMedia = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()){ uri ->
        if(uri != null){
            selectedImageUri = uri.toString()
            viewModel.updateProfileImageUri(selectedImageUri)
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.saveSuccess) {
        if(uiState.saveSuccess) {
            snackbarHostState.showSnackbar("Cambios guardados correctamente",duration = SnackbarDuration.Short)
            viewModel.resetSaveSuccess()
        }
    }
    LaunchedEffect(uiState.errorMessage) {
        if (uiState.errorMessage != null) {
            snackbarHostState.showSnackbar("Error: ${uiState.errorMessage}", duration = SnackbarDuration.Short)
            viewModel.resetSaveSuccess()
        }
    }
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Perfil de Usuario") },
                navigationIcon = {
                    // Si quieres un botón de atrás
                    // IconButton(onClick = { navController.popBackStack() }) {
                    //     Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                    // }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable{
                        pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ){
                // Determinar qué URI mostrar: la recién seleccionada (selectedImageUri)
                // o la que ya está guardada (uiState.profileImageUri)
                val currentImageUriToDisplay = selectedImageUri?.let { Uri.parse(it) }
                    ?: uiState.profileImageUri?.let { Uri.parse(it) }

                if(currentImageUriToDisplay != null){
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(currentImageUriToDisplay) // Usar la variable correcta
                            .crossfade(true)
                            .build(),
                        contentDescription = "Imagen de perfil",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }else{
                    Icon(
                        Icons.Filled.AccountCircle,
                        contentDescription = "Imagen de perfil por defecto",
                        modifier = Modifier.size(80.dp), // Ajusta el tamaño si el AsyncImage no llena el Box
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Icon(
                    imageVector = Icons.Filled.CameraAlt,
                    contentDescription = "Cambiar Imagen",
                    tint = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomCenter) // Corregido
                        .background(
                            Color.Black.copy(alpha = 0.5f),
                            CircleShape
                        )
                        .padding(8.dp)
                        .size(24.dp)
                )
            }
            Text(
                "Edita tu nombre de usuario",
                style = MaterialTheme.typography.headlineSmall
            )

            OutlinedTextField(
                value = newNameState,
                onValueChange = { newNameState = it },
                label = { Text("Nombre de Usuario") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    var nameChanged = false
                    var imageChanged = false

                    if (newNameState.isNotBlank() && newNameState != uiState.currentUserName) {
                        viewModel.updateUserName(newNameState)
                        nameChanged = true
                    }
                    if(selectedImageUri != null  && selectedImageUri.toString() != uiState.profileImageUri){
                        viewModel.updateProfileImageUri(selectedImageUri)
                        imageChanged = true
                    }
                    if(!nameChanged && !imageChanged){
                        //snackbarHostState.showSnackbar("No se han realizado cambios",duration = SnackbarDuration.Short)
                    }
                },
                enabled = newNameState.isNotBlank() && newNameState != uiState.currentUserName && !uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                } else {
                    Text("Guardar Nombre")
                }
            }
        }
    }
}