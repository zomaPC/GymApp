package com.example.gymprogress.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.client.generativeai.GenerativeModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.gymprogress.BuildConfig

// ... imports ...

@HiltViewModel
class RoutineViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(RoutineUiState())
    val uiState = _uiState.asStateFlow()

    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = BuildConfig.API_KEY
    )

    fun generateRoutine(type: String, days: Int, goal: String = "Hipertrofia") {
        _uiState.update { it.copy(isLoading = true, routineText = "") }

        viewModelScope.launch(Dispatchers.IO) {
            try {

                // PROMPT OPTIMIZADO: "Directo al grano"
                val prompt = """
                Genera una rutina de gimnasio estricta y técnica.
                - Tipo: $type
                - Frecuencia: $days días/semana
                - Objetivo: $goal
                
                REGLAS DE RESPUESTA (SÍGUELAS ESTRICTAMENTE):
                1. NO incluyas introducciones, saludos, despedidas ni texto motivacional. NADA de "¡Hola!", "Aquí tienes tu rutina", etc.
                2. Empieza directamente con el "Día 1".
                3. Usa exactamente este formato visual limpio para cada día:
                
                ### Día [N]: [Músculos Principales]
                * **[Nombre Ejercicio]** | [Series] x [Reps]
                * **[Nombre Ejercicio]** | [Series] x [Reps]
                
                4. Si hay notas técnicas, sé breve (ej: "Descanso: 90s").
                5. Genera SOLO el contenido de la rutina.
            """.trimIndent()


                val response = generativeModel.generateContent(prompt)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        routineText = response.text ?: "La IA no generó texto. Intenta de nuevo."
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
                val isNetwork = e is java.io.IOException || e.message?.contains("Unable to resolve host") == true
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        routineText = if (isNetwork) "Sin conexión a internet." else "Error al conectar: ${e.message}",
                        isNetworkError = isNetwork
                    )
                }
            }
        }
    }

    fun clearResult() {
        _uiState.update { it.copy(routineText = "", isNetworkError = false) }
    }
}

data class RoutineUiState(
    val isLoading: Boolean = false,
    val routineText: String = "",
    val isNetworkError: Boolean = false
)
