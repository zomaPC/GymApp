package com.data

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.room.TypeConverter
import com.data.entities.GoalPeriod
import com.data.entities.GoalTargetType
import java.time.LocalDate
import java.util.Date

class Converters{
    @TypeConverter
    fun fromLocalDate(date: LocalDate?): String? {
        return date?.toString()
    }
    @RequiresApi(Build.VERSION_CODES.O)
    @TypeConverter
    fun toLocalDate(dateString: String?): LocalDate? {
        return dateString?.let { LocalDate.parse(it) }
    }

    // --- TypeConverters para java.util.Date ---
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }

    // --- TypeConverter para GoalTargetType ---
    @TypeConverter
    fun fromGoalTargetType(type: GoalTargetType?): String? {
        return type?.name // Guarda el nombre del enum como String (ej. "STRENGTH_EXERCISE_WEIGHT")
    }

    @TypeConverter
    fun toGoalTargetType(name: String?): GoalTargetType? {
        return name?.let { GoalTargetType.valueOf(it) }
    }

    // --- TypeConverter para GoalPeriod ---
    @TypeConverter
    fun fromGoalPeriod(period: GoalPeriod?): String? {
        return period?.name // Guarda el nombre del enum como String (ej. "CURRENT_WEEK")
    }

    @TypeConverter
    fun toGoalPeriod(name: String?): GoalPeriod? {
        return name?.let { GoalPeriod.valueOf(it) }
    }
}