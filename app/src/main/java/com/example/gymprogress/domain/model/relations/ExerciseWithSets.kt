package com.example.gymprogress.domain.model.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.data.entities.ExerciseEntity
import com.data.entities.ExerciseSetEntity

data class ExerciseWithSets(
    @Embedded val exercise: ExerciseEntity,
    @Relation(
        parentColumn = "id", // de ExerciseEntity
        entityColumn = "exerciseId" // de ExerciseSetEntity
    )
    val sets: List<ExerciseSetEntity>
)