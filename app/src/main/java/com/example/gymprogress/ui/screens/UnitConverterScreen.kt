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
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Conversor de Unidades",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MediumBlue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }
                }
            )
        },
        containerColor = LightBlue
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Conversión de Pesos",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = DarkBlue,
                            fontWeight = FontWeight.Bold
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        "Introduce un valor en KG o Libras para convertir",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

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
                                "Kilogramos",
                                style = MaterialTheme.typography.bodyMedium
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
                                    color = DarkBlue // Usa tu color DarkBlue
                                ),
                                modifier = Modifier.padding(start = 8.dp, end = 4.dp)
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MediumBlue,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Flecha decorativa
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(AccentBlue.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "⇅",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    color = DarkBlue // Usa tu DarkBlue
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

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
                                "Libras",
                                style = MaterialTheme.typography.bodyMedium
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
                                    color = DarkBlue // Usa tu DarkBlue
                                ),
                                modifier = Modifier.padding(start = 8.dp, end = 4.dp)
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MediumBlue,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        )
                    )

                    Spacer(modifier = Modifier.height(24.dp))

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
                            containerColor = AccentBlue,
                            contentColor = Color.White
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
