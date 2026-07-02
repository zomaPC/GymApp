package com.example.gymprogress.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun NewSessionStepGuide(
    onFinish: () -> Unit
) {
    var currentStep by remember { mutableIntStateOf(1) }
    
    val steps = listOf(
        OnboardingStep(
            title = "1. Tu Meta",
            description = "Empieza escribiendo qué quieres lograr hoy en 'Objetivo de hoy'. ¡Mantén el enfoque!",
            icon = Icons.Default.ArrowForward
        ),
        OnboardingStep(
            title = "2. Los Ejercicios",
            description = "Toca el buscador para abrir el catálogo. Tenemos más de 200 ejercicios esperándote.",
            icon = Icons.Default.ArrowForward
        ),
        OnboardingStep(
            title = "3. ¡Guarda!",
            description = "Al terminar, no olvides pulsar el botón de 'Guardar Sesión' para registrar tu progreso.",
            icon = Icons.Default.Check
        )
    )

    Dialog(
        onDismissRequest = { /* No permitimos cerrar fuera para asegurar que lea */ },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .wrapContentHeight(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Indicador de progreso
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(3) { index ->
                        Box(
                            modifier = Modifier
                                .size(if (currentStep == index + 1) 24.dp else 12.dp, 6.dp)
                                .padding(horizontal = 2.dp)
                                .background(
                                    if (currentStep == index + 1) MaterialTheme.colorScheme.primary 
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                    RoundedCornerShape(3.dp)
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                val step = steps[currentStep - 1]

                // Contenido animado al cambiar de paso
                AnimatedContent(
                    targetState = step,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                    },
                    label = "stepAnimation"
                ) { targetStep ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = targetStep.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = targetStep.description,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        if (currentStep < 3) {
                            currentStep++
                        } else {
                            onFinish()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (currentStep < 3) "Siguiente" else "¡Entendido, a darle!")
                    if (currentStep < 3) {
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Default.ArrowForward, null, modifier = Modifier.size(16.dp))
                    }
                }
                
                if (currentStep < 3) {
                    TextButton(onClick = onFinish) {
                        Text("Saltar guía", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                    }
                }
            }
        }
    }
}

data class OnboardingStep(
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
