package com.example.gymprogress.ui.events

import com.example.gymprogress.domain.model.ExerciseSet

sealed interface ExerciseDetailEvent {
    data class LoadExerciseDetails(val exerciseId: String) : ExerciseDetailEvent
    data class OnWeightChanged(val weight: String) : ExerciseDetailEvent
    data class OnRepsChanged(val reps: String) : ExerciseDetailEvent
    object OnAddSet : ExerciseDetailEvent
    data class OnRemoveSet(val set: ExerciseSet) : ExerciseDetailEvent
    data class OnNotesChanged(val notes: String) : ExerciseDetailEvent
    data class OnEquipmentPhotoAdded(val photoUri: String) : ExerciseDetailEvent // URI de la foto
    object OnSaveExerciseDetails : ExerciseDetailEvent
    object ResetSaveSuccess : ExerciseDetailEvent //reseteo
}