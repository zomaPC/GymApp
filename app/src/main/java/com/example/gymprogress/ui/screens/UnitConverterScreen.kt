package com.example.gymprogress.ui.screens // Asegúrate que el package sea correcto

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.data.utils.UnitConverter
import com.example.gymprogress.ui.theme.AccentBlue
import com.example.gymprogress.ui.theme.DarkBlue
import com.example.gymprogress.ui.theme.LightBlue
import com.example.gymprogress.ui.theme.MediumBlue
import java.text.DecimalFormat
import kotlin.text.format

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitConverterScreen(navController: NavController) {
    var kgValue by remember { mutableStateOf("") }
    var lbsValue by remember { mutableStateOf("") }
    val decimalFormat = remember { DecimalFormat("#.##") }

    // Usamos las funciones de  UnitConverter.kt
    fun updateKgFromLbs() {
        val lbs = lbsValue.toDoubleOrNull()
        if (lbs != null) {
            kgValue = decimalFormat.format(UnitConverter.lbsToKg(lbs)) // Desde  Utils
        } else if (lbsValue.isEmpty()) {
            kgValue = ""
        }
    }

    fun updateLbsFromKg() {
        val kg = kgValue.toDoubleOrNull()
        if (kg != null) {
            lbsValue = decimalFormat.format(UnitConverter.kgToLbs(kg)) // Desde  Utils
        } else if (kgValue.isEmpty()) {
            lbsValue = ""
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            //.navigationBarsPadding()
            .background(MaterialTheme.colorScheme.background),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Conversor de Unidades",
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground
                ),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            // El tint se tomará de navigationIconContentColor
                        )
                    }
                }
            )
        },
        // Usa un color del tema para el fondo del Scaffold
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp), // Reducido un poco el padding general
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp) // Reducido el espaciado
        ) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                // Card usará por defecto MaterialTheme.colorScheme.surface como fondo
                // y MaterialTheme.colorScheme.onSurface para el contenido.
                // Si quieres un fondo explícito, usa un color del tema:
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp) // Reducido padding interno de la Card
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp) // Espaciado interno
                ) {
                    Text(
                        "Conversión de Pesos",
                        style = MaterialTheme.typography.titleLarge.copy(
                            // Usa un color del tema que contraste con surfaceVariant
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        ),
                        textAlign = TextAlign.Center
                    )

                    // No necesitas este Spacer si usas Arrangement.spacedBy en la Column

                    Text(
                        "Introduce un valor en KG o Libras para convertir",
                        style = MaterialTheme.typography.bodyMedium,
                        // Usa un color del tema que contraste con surfaceVariant
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    // No necesitas este Spacer

                    // Campo de kilogramos
                    OutlinedTextField(
                        value = kgValue,
                        onValueChange = {
                            kgValue = it
                            if (it.endsWith(".") || it.isEmpty() || it.toDoubleOrNull() != null) {
                                updateLbsFromKg()
                            }
                        },
                        label = {
                            Text(
                                "Kilogramos"
                                // El estilo y color del label se tomarán del tema
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Text(
                                "KG",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    // Usa un color del tema para el ícono
                                    color = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.padding(start = 12.dp, end = 4.dp) // Ajustado padding
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            // Color del texto que el usuario escribe
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            // Color del label
                            focusedLabelColor = MaterialTheme.colorScheme.primary,
                            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            // Color del borde
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            // Color del cursor
                            cursorColor = MaterialTheme.colorScheme.primary,
                            // Color del leading icon
                            focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
                            unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )

                    // No necesitas este Spacer

                    // Flecha decorativa
                    Box( // Cambiado Row a Box para simplificar si solo es un elemento centrado
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            // Usa un color del tema para el fondo del círculo
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "⇅",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                // Usa un color del tema que contraste con secondaryContainer
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        )
                    }

                    // No necesitas este Spacer

                    // Campo de libras
                    OutlinedTextField(
                        value = lbsValue,
                        onValueChange = {
                            lbsValue = it
                            if (it.endsWith(".") || it.isEmpty() || it.toDoubleOrNull() != null) {
                                updateKgFromLbs()
                            }
                        },
                        label = {
                            Text(
                                "Libras"
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Text(
                                "LBS",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.padding(start = 12.dp, end = 4.dp)
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedLabelColor = MaterialTheme.colorScheme.primary,
                            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            cursorColor = MaterialTheme.colorScheme.primary,
                            focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
                            unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )

                    // No necesitas este Spacer

                    // Botón de limpiar
                    Button(
                        onClick = {
                            kgValue = ""
                            lbsValue = ""
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            // Usa colores del tema para el botón
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) {
                        Text(
                            "Limpiar Todo",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }


           /* Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                 /*   Text(
                        "Fórmulas de Conversión Usadas:",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = DarkBlue, // Usa tu DarkBlue
                            fontWeight = FontWeight.Bold
                        )
                    )*/


              /*      Text(
                        "• Kilogramos a Libras: lbs = kg × ${UnitConverter.kgToLbs(1.0).let { decimalFormat.format(it) }}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )*/

               /*     Text(
                        "• Libras a Kilogramos: kg = lbs × ${UnitConverter.lbsToKg(1.0).let { decimalFormat.format(it) }}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )*/
                }
            }*/
        }
    }
}
