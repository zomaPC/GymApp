package com.example.gymprogress.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.example.gymprogress.domain.model.Exercise

@Entity(
    tableName = "exercises",
    foreignKeys = [ForeignKey(
        entity = SessionEntity::class,
        parentColumns = ["id"],
        childColumns = ["sessionId"],
        onDelete = ForeignKey.CASCADE
    )]
)

data class ExerciseEntity(
    @PrimaryKey val id: String,
    val name: String,
    val notes: String = "",
    val sessionId: String,
    val equipmentPhoto: String?
)

fun Exercise.toExerciseEntity(sessionId: String): ExerciseEntity {
    return ExerciseEntity(
        id = this.id,
        sessionId = sessionId,
        name = this.name,
        equipmentPhoto = this.equipmentPhoto,
        notes = this.notes ?: "",

    )
}
