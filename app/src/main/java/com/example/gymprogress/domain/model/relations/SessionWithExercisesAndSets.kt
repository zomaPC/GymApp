package com.example.gymprogress.domain.model.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.data.entities.ExerciseEntity
import com.data.entities.ExerciseSetEntity
import com.data.entities.SessionEntity
import com.example.gymprogress.domain.model.Exercise
import com.example.gymprogress.domain.model.ExerciseSet
import com.example.gymprogress.domain.model.Session

data class SessionWithExercisesAndSets(
    @Embedded val session: SessionEntity,
    @Relation(
        entity = ExerciseEntity::class, // Especifica la entidad hija si es necesario
        parentColumn = "id", // de SessionEntity
        entityColumn = "sessionId" // de ExerciseEntity
    )
    val exercisesWithSets: List<ExerciseWithSets> // Lista de POJOs ExerciseWithSets
)
fun ExerciseSetEntity.toDomainModel(): ExerciseSet{
    return ExerciseSet(
        weight = this.weight,
        reps = this.reps
    )
}
fun ExerciseWithSets.toDomainModel(): Exercise {
    return Exercise(
        id = this.exercise.id,
        name = this.exercise.name,

        sets = this.sets.map { it.toDomainModel() },
        notes = this.exercise.notes
    )
}

fun SessionWithExercisesAndSets.toDomainModel(): Session {
    return Session(
        id = this.session.id,
        day = this.session.day,
        date = this.session.date.toString(), // Convierte LocalDate a String para tu modelo de dominio Session
        exercises = this.exercisesWithSets.map { it.toDomainModel() },
        notes = this.session.notes ?: ""
    )
}