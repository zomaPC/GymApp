package com.example.gymprogress.domain.model.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.example.gymprogress.data.entities.ExerciseEntity
import com.example.gymprogress.data.entities.ExerciseSetEntity
import com.example.gymprogress.data.entities.SessionEntity
import com.example.gymprogress.domain.model.Exercise
import com.example.gymprogress.domain.model.ExerciseSet
import com.example.gymprogress.domain.model.Session

data class SessionWithExercisesAndSets(
    @Embedded val session: SessionEntity,
    @Relation(
        entity = ExerciseEntity::class,
        parentColumn = "id",
        entityColumn = "sessionId"
    )
    val exercisesWithSets: List<ExerciseWithSets>
)
fun ExerciseSetEntity.toDomainModel(): ExerciseSet{
    return ExerciseSet(
        weight = this.weight,
        reps = this.reps,
        sessionId = this.sessionId,
        notes = this.notes,
        equipmentPhotoUri = null
    )
}
fun ExerciseWithSets.toDomainModel(): Exercise {
    return Exercise(
        id = this.exercise.id,
        name = this.exercise.name,

        sets = this.sets.map { it.toDomainModel() },
        notes = this.exercise.notes,
        equipmentPhoto = this.exercise.equipmentPhoto
    )
}

fun SessionWithExercisesAndSets.toDomainModel(): Session {
    return Session(
        id = this.session.id,
        day = this.session.day,
        date = this.session.date.toString(),
        exercises = this.exercisesWithSets.map { it.toDomainModel() },
        notes = this.session.notes ?: "",
sessionImageFilePath = this.session.sessionImageFilePath
    )

}