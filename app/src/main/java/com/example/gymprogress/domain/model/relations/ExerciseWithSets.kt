package com.example.gymprogress.domain.model.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.example.gymprogress.data.entities.ExerciseEntity
import com.example.gymprogress.data.entities.ExerciseSetEntity

data class ExerciseWithSets(
    @Embedded val exercise: ExerciseEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "exerciseId"
    )
    val sets: List<ExerciseSetEntity>
)