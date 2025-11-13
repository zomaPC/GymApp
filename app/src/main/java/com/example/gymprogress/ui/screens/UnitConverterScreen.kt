package com.example.gymprogress.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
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

    val decimalFormat = remember { DecimalFormat("#.##") }

    // Efecto que recalcula el resultado cuando el valor o la unidad de origen cambian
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Conversor de Unidades") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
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
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Campo de Origen (Editable)
            OutlinedTextField(
                value = sourceValue,
                onValueChange = { sourceValue = it },
                label = { Text(sourceUnit.displayName) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                suffix = { Text(sourceUnit.name, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
                trailingIcon = {
                    if (sourceValue.isNotEmpty()) {
                        IconButton(onClick = { sourceValue = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                        }
                    }
                }
            )

            // Botón de Intercambio Animado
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

            // Campo de Destino (Solo Lectura)
            OutlinedTextField(
                value = targetValue,
                onValueChange = {}, // No se puede cambiar directamente
                readOnly = true,
                label = { Text(if (sourceUnit == WeightUnit.KG) WeightUnit.LBS.displayName else WeightUnit.KG.displayName) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                suffix = { Text(if (sourceUnit == WeightUnit.KG) WeightUnit.LBS.name else WeightUnit.KG.name, fontWeight = FontWeight.Bold) },
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledSuffixColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}