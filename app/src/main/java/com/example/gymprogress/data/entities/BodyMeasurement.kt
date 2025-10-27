package com.example.gymprogress.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date


@Entity(
    tableName = "body_measurements",
    foreignKeys = [
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["profileId", "date"])]
)
data class BodyMeasurement(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val profileId: Int,
    val date: Date,

    val armCircumference: Double? = null,
    val chestCircumference: Double? = null,
    val waistCircumference: Double? = null,
    val hipCircumference: Double? = null,
    val thighCircumference: Double? = null,
    val calfCircumference: Double? = null,
    val bodyFatPercentage: Double? = null
)