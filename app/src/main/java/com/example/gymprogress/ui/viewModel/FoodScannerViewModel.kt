package com.example.gymprogress.ui.viewModel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FoodScannerViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(FoodScannerUiState())
    val uiState = _uiState.asStateFlow()

    // IMPORTANTE: Reemplaza "TODO_TU_API_KEY" con tu API Key real de Google AI Studio
    // Se recomienda ponerla en local.properties o BuildConfig para mayor seguridad.
    private val generativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = "AIzaSyDYxQvUFhwNLAlQhb8oXlAiGzw2K0yuMw8"
    )

    fun onPhotoTaken(bitmap: Bitmap) {
        _uiState.update { it.copy(isLoading = true, error = null, calories = null, foodName = null) }
        
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val prompt = """
                    Analiza esta imagen de comida.
                    Identifica qué es y estima las calorías aproximadas.
                    Responde SOLO en formato JSON con esta estructura:
                    {
                        "foodName": "Nombre del plato",
                        "calories": "Estimación numérica (ej: 450)"
                    }
                    No uses markdown (```json). Solo el texto plano del JSON.
                """.trimIndent()

                val inputContent = content {
                    image(bitmap)
                    text(prompt)
                }
                
                val response = generativeModel.generateContent(inputContent)
                val responseText = response.text?.replace("```json", "")?.replace("```", "")?.trim() ?: "{}"
                
                // Parseo manual simple para evitar dependencias extra de JSON por ahora
                // Idealmente usar Moshi/Gson
                val foodName = extractValue(responseText, "foodName")
                val calories = extractValue(responseText, "calories")

                _uiState.update { 
                    it.copy(
                        isLoading = false, 
                        foodName = foodName ?: "Comida detectada",
                        calories = calories ?: "No identificado"
                    ) 
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "Error: ${e.localizedMessage}") }
            }
        }
    }
    
    private fun extractValue(json: String, key: String): String? {
        val pattern = "\"$key\"\\s*:\\s*\"([^\"]+)\"".toRegex()
        return pattern.find(json)?.groupValues?.get(1)
    }

    fun resetState() {
        _uiState.update { FoodScannerUiState() }
    }
}

data class FoodScannerUiState(
    val isLoading: Boolean = false,
    val foodName: String? = null,
    val calories: String? = null,
    val error: String? = null
)
