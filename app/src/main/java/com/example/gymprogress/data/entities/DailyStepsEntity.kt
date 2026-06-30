package com.example.gymprogress.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_steps")
data class DailyStepsEntity(
    @PrimaryKey
    val date: String, // Formato yyyy-MM-dd
    val steps: Int,
    val timestamp: Long = System.currentTimeMillis()
)
