package com.example.gymprogress.data.entities


import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.gymprogress.data.utils.DateConverter
import java.util.Date

@Entity(tableName = "goals")
@TypeConverters(DateConverter::class)
data class Goal(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val description: String,
    val targetType: GoalTargetType,

    val exerciseName: String? = null,
    val targetValue: Double,
    val unit: String,

    val initialValue: Double = 0.0,
    var currentValue: Double = 0.0,

    val startDate: Date,
    val targetDate: Date? = null,
    var period: GoalPeriod? = null,

    var isAchieved: Boolean = false,
    var achievedDate: Date? = null,

    val notes: String? = null
)

