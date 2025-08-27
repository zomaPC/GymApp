package com.data.entities


import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.data.utils.DateConverter
import java.util.Date

@Entity(tableName = "goals")
@TypeConverters(DateConverter::class) // Asegúrate de que apunte a tu clase de Converters unificada
data class Goal(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val description: String,
    val targetType: GoalTargetType,

    val exerciseName: String? = null,
    val targetValue: Double,
    val unit: String,

    val initialValue: Double = 0.0,  // <--- CORREGIDO (si quieres consistencia con ViewModel)
    var currentValue: Double = 0.0,

    val startDate: Date,
    val targetDate: Date? = null,     // <--- CORREGIDO
    var period: GoalPeriod? = null,

    var isAchieved: Boolean = false,  // <--- CORREGIDO
    var achievedDate: Date? = null,   // <--- CORREGIDO

    val notes: String? = null
)

