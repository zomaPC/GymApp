package com.example.gymprogress.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.example.gymprogress.domain.model.ExerciseSet
import java.util.UUID


@Entity(
    tableName = "exercise_sets",
    foreignKeys = [ForeignKey(
        entity = ExerciseEntity::class,
        parentColumns = ["id"],
        childColumns = ["exerciseId"],
        onDelete = ForeignKey.CASCADE
    )]
)

data class ExerciseSetEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val weight: Double,
    val reps: Int,
    val exerciseId: String,
    val notes: String = "",
)
fun ExerciseSet.toExerciseSetEntity(exerciseId: String): ExerciseSetEntity {
    return ExerciseSetEntity(

        id = UUID.randomUUID().toString(),
        exerciseId = exerciseId,
        weight = this.weight,
        reps = this.reps,
        sessionId = this.sessionId,
        notes = this.notes ?: ""
    )
}