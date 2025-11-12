package com.example.gymprogress.domain.usecase

import com.example.gymprogress.data.repository.ExerciseRepository
import com.example.gymprogress.domain.model.relations.ExerciseWithSets
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetSessionPrsUseCase @Inject constructor(
    private val exerciseRepository: ExerciseRepository
) {
    operator fun invoke(sessionId: String): Flow<List<ExerciseWithSets>> {
        return exerciseRepository.getExercisesForSessionStream(sessionId).map {
            it.map {
                val heaviestSet = it.sets.maxByOrNull { set -> set.weight } 
                it.copy(sets = if (heaviestSet != null) listOf(heaviestSet) else emptyList())
            }
        }
    }
}
