package com.example.gymprogress.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.graphics.Color
import com.example.gymprogress.ui.components.AnimatedGeminiBackground
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.gymprogress.R
import com.example.gymprogress.data.utils.UnitConverter
import java.text.DecimalFormat

enum class WeightUnit(val displayName: String) {
    KG("Kilogramos"),
    LBS("Libras")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitConverterScreen(navController: NavController) {
    var sourceUnit by remember { mutableStateOf(WeightUnit.KG) }
    var sourceValue by remember { mutableStateOf("") }
    var targetValue by remember { mutableStateOf("") }
    var showRobotDialog by remember { mutableStateOf(false) }
    val decimalFormat = remember { DecimalFormat("#.##") }

    val robotComposition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.robot))
    val robotProgress by animateLottieCompositionAsState(
        composition = robotComposition,
        iterations = LottieConstants.IterateForever,
        speed = 1.0f,
        isPlaying = true
    )

    LaunchedEffect(sourceValue, sourceUnit) {
        val input = sourceValue.toDoubleOrNull()
        targetValue = if (input != null) {
            val result = if (sourceUnit == WeightUnit.KG) {
                UnitConverter.kgToLbs(input)
            } else {
                UnitConverter.lbsToKg(input)
            }
            decimalFormat.format(result)
        } else {
            ""
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedGeminiBackground()

        // El Scaffold siempre debe ser el elemento principal de la UI
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Conversor de Unidades", color = MaterialTheme.colorScheme.onBackground) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                        navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = MaterialTheme.colorScheme.onBackground)
                        }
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
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Conversión de Pesos",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                OutlinedTextField(
                    value = sourceValue,
                    onValueChange = { sourceValue = it },
                    label = { Text(sourceUnit.displayName) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                    suffix = {
                        Text(
                            sourceUnit.name,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        if (sourceValue.isNotEmpty()) {
                            IconButton(onClick = { sourceValue = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                            }
                        }
                    }
                )

                var isRotated by remember { mutableStateOf(false) }
                val rotationAngle by animateFloatAsState(targetValue = if (isRotated) 180f else 0f)
                FilledIconButton(
                    onClick = {
                        isRotated = !isRotated
                        val tempValue = sourceValue
                        sourceValue = targetValue
                        targetValue = tempValue
                        sourceUnit = if (sourceUnit == WeightUnit.KG) WeightUnit.LBS else WeightUnit.KG
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapVert,
                        contentDescription = "Intercambiar Unidades",
                        modifier = Modifier.rotate(rotationAngle)
                    )
                }

                OutlinedTextField(
                    value = targetValue,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(if (sourceUnit == WeightUnit.KG) WeightUnit.LBS.displayName else WeightUnit.KG.displayName) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                    suffix = {
                        Text(
                            if (sourceUnit == WeightUnit.KG) WeightUnit.LBS.name else WeightUnit.KG.name,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledSuffixColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )

                LottieAnimation(
                    composition = robotComposition,
                    progress = { robotProgress },
                    modifier = Modifier
                        .size(200.dp)
                        .clickable { showRobotDialog = true }
                )
            }
        }
    }

    // El AlertDialog se coloca aquí, fuera del Scaffold, para que se muestre encima
    if (showRobotDialog) {
        AlertDialog(
            onDismissRequest = { showRobotDialog = false },
            title = { Text("Consejo del Robot") },
            text = {
                Text("Intenta oprimir el icono de arriba (↕) para cambiar entre libras y kilogramos")
            },
            confirmButton = {
                Button(onClick = { showRobotDialog = false }) {
                    Text("Entendido")
                }
            }
        )
    }
}