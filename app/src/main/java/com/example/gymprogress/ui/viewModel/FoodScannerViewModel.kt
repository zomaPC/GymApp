package com.example.gymprogress.ui.viewModel

import android.graphics.Bitmap


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymprogress.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FoodScannerViewModel @Inject constructor(

) : ViewModel() {

    private val _uiState = MutableStateFlow(FoodScannerUiState())
    val uiState = _uiState.asStateFlow()

    private val generativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey =  BuildConfig.API_KEY,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
        }
    )

    fun onPhotoTaken(bitmap: Bitmap) {
        _uiState.update { it.copy(isLoading = true, error = null, calories = null, foodName = null) }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val resizedBitmap = scaleBitmapDown(bitmap, 1024)

                val prompt = """
                    Analiza esta imagen de comida. Identifica el plato y estima sus calorías.
                    Usa este esquema JSON:
                    {
                        "foodName": "Nombre del plato",
                        "calories": "450"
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

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        foodName = foodName ?: "No identificado",
                        calories = calories ?: "0"
                    )
                }
            } catch (e: Exception) {

                e.printStackTrace()
                _uiState.update { it.copy(isLoading = false, error = e.localizedMessage) }

            }
        }
    }
    
    private fun extractValue(json: String, key: String): String? {
        val pattern = "\"$key\"\\s*:\\s*\"?([^\"}]+)\"?".toRegex()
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