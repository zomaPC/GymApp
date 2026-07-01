package com.example.gymprogress.domain.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ExerciseCatalogItem(
    val name: String,
    val category: String
)
