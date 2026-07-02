package com.example.gymprogress.ui.viewModel

import android.graphics.Bitmap


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import com.example.gymprogress.data.entities.MealEntity
import com.example.gymprogress.domain.repository.MealRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class FoodScannerViewModel @Inject constructor(
    private val mealRepository: MealRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FoodScannerUiState())
    val uiState = _uiState.asStateFlow()

    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = BuildConfig.API_KEY,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
        }
    )

    fun onPhotoTaken(bitmap: Bitmap) {
        if (BuildConfig.API_KEY.isEmpty() || BuildConfig.API_KEY == "null") {
            _uiState.update { it.copy(isLoading = false, error = "API Key no encontrada. Agrégala en local.properties como apiKey=TU_LLAVE") }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null, calories = null, foodName = null) }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val resizedBitmap = scaleBitmapDown(bitmap, 1024)

                val prompt = """
                    Eres un experto en nutrición y análisis de alimentos. 
                    Analiza cuidadosamente esta imagen de comida:
                    1. Identifica el nombre del plato principal y sus acompañamientos.
                    2. Estima el tamaño de la porción.
                    3. Calcula las calorías totales, proteínas, carbohidratos y grasas aproximadas (en gramos) basándote en los ingredientes visibles.
                    
                    Si el objeto en la imagen no es comida, responde con 'No identificado' y '0' en todos los valores nutricionales.
                    
                    Responde ÚNICAMENTE con el siguiente formato JSON:
                    {
                        "foodName": "Nombre detallado del plato",
                        "calories": "valor",
                        "protein": "valor en gramos",
                        "carbs": "valor en gramos",
                        "fats": "valor en gramos"
                    }
                """.trimIndent()

                val inputContent = content {
                    image(resizedBitmap)
                   // image(bitmap)
                    text(prompt)
                }

                val response = generativeModel.generateContent(inputContent)


                val responseText = response.text ?: "{}"

                val foodName = extractValue(responseText, "foodName")
                val calories = extractValue(responseText, "calories")
                val protein = extractValue(responseText, "protein")
                val carbs = extractValue(responseText, "carbs")
                val fats = extractValue(responseText, "fats")

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        foodName = foodName ?: "No identificado",
                        calories = calories ?: "0",
                        protein = protein ?: "0",
                        carbs = carbs ?: "0",
                        fats = fats ?: "0"
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
                val isNetwork = e is java.io.IOException || e.message?.contains("Unable to resolve host") == true
                
                val errorMessage = when {
                    isNetwork -> "Sin conexión a internet. Verifica tu red."
                    e.message?.contains("MissingFieldException") == true -> 
                        "Error de configuración en la API de Gemini. Verifica tu API Key y el modelo."
                    else -> e.localizedMessage ?: "Error desconocido al analizar la imagen"
                }
                
                _uiState.update { it.copy(
                    isLoading = false, 
                    error = errorMessage,
                    isNetworkError = isNetwork
                ) }
            }
        }
    }
    
    private fun extractValue(json: String, key: String): String? {
        val pattern = "\"$key\"\\s*:\\s*\"?([^\"}]+)\"?".toRegex()
        return pattern.find(json)?.groupValues?.get(1)
    }

    fun saveMeal() {
        val currentState = _uiState.value
        if (currentState.foodName != null && currentState.foodName != "No identificado") {
            viewModelScope.launch(Dispatchers.IO) {
                val meal = MealEntity(
                    name = currentState.foodName,
                    calories = currentState.calories?.toDoubleOrNull() ?: 0.0,
                    protein = currentState.protein?.toDoubleOrNull() ?: 0.0,
                    carbs = currentState.carbs?.toDoubleOrNull() ?: 0.0,
                    fats = currentState.fats?.toDoubleOrNull() ?: 0.0,
                    date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                )
                mealRepository.insertMeal(meal)
                _uiState.update { it.copy(isSaved = true) }
            }
        }
    }

    fun resetState() {
        _uiState.update { FoodScannerUiState() }
    }
}

data class FoodScannerUiState(
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val foodName: String? = null,
    val calories: String? = null,
    val protein: String? = null,
    val carbs: String? = null,
    val fats: String? = null,
    val error: String? = null,
    val isNetworkError: Boolean = false
)
private fun scaleBitmapDown(bitmap: Bitmap, maxDimension: Int): Bitmap {
    val originalWidth = bitmap.width
    val originalHeight = bitmap.height
    var resizedWidth = originalWidth
    var resizedHeight = originalHeight


    if (originalHeight > originalWidth) {
        resizedHeight = maxDimension
        resizedWidth = (resizedHeight * originalWidth.toFloat() / originalHeight).toInt()
    } else if (originalWidth > originalHeight) {
        resizedWidth = maxDimension
        resizedHeight = (resizedWidth * originalHeight.toFloat() / originalWidth).toInt()
    } else if (originalHeight == originalWidth) {
        resizedHeight = maxDimension
        resizedWidth = maxDimension
    }


    return Bitmap.createScaledBitmap(bitmap, resizedWidth, resizedHeight, false)
}