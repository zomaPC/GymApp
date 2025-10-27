package com.example.gymprogress.data

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.room.TypeConverter
import com.example.gymprogress.data.entities.GoalPeriod
import com.example.gymprogress.data.entities.GoalTargetType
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


    @TypeConverter
    fun fromGoalTargetType(type: GoalTargetType?): String? {
        return type?.name
    }

    @TypeConverter
    fun toGoalTargetType(name: String?): GoalTargetType? {
        return name?.let { GoalTargetType.valueOf(it) }
    }


    @TypeConverter
    fun fromGoalPeriod(period: GoalPeriod?): String? {
        return period?.name
    }

    @TypeConverter
    fun toGoalPeriod(name: String?): GoalPeriod? {
        return name?.let { GoalPeriod.valueOf(it) }
    }
}