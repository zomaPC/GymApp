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

                val prompt = """
                    Actúa como un entrenador personal experto certificado.
                    Crea una rutina de gimnasio detallada con el siguiente formato:
                    - Tipo de Rutina: $type
                    - Frecuencia: $days días por semana
                    - Objetivo: $goal
                    
                    Estructura la respuesta claramente:
                    1. Breve introducción motivadora.
                    2. Para cada día, lista: Músculos a trabajar, Ejercicios (Series x Repeticiones), y descansos sugeridos.
                    3. Notas finales sobre progresión.
                    
                    Usa un formato limpio y fácil de leer en un móvil. No uses tablas markdown complejas, mejor listas.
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
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        routineText = "Error al conectar: ${e.message}. Verifica tu conexión."
                    )
                }
            }
        }
    }

    fun clearResult() {
        _uiState.update { it.copy(routineText = "") }
    }
}

data class RoutineUiState(
    val isLoading: Boolean = false,
    val routineText: String = ""
)