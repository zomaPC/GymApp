package com.data.entities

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
    val weight: Int,
    val reps: Int,
    val exerciseId: String,
    val notes: String = "",
)
fun ExerciseSet.toExerciseSetEntity(exerciseId: String): ExerciseSetEntity {
    return ExerciseSetEntity(
        // id = generado automáticamente o UUID si lo necesitas,
        // si tu ExerciseSetEntity tiene un @PrimaryKey(autoGenerate = true) id: Long = 0, no necesitas pasar id.
        // Si no, asegúrate de cómo se maneja el id de ExerciseSetEntity.
        // Por ahora, asumiré que no tiene un id propio o que se genera.
        id = UUID.randomUUID().toString(),
        exerciseId = exerciseId,
        weight = this.weight,
        reps = this.reps,
        notes = this.notes ?: ""
    )
}