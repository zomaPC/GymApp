package com.example.gymprogress.ui.events

import com.example.gymprogress.domain.model.ExerciseSet

// Eventos de la UI
sealed class NewSessionEvent {
    data class OnDaySelected(val day: String) : NewSessionEvent()
    data class OnSessionNotesChanged(val notes: String) : NewSessionEvent()
    data class OnSessionImageSelected(val uri: String) : NewSessionEvent()
    data class OnExerciseNameChanged(val name: String) : NewSessionEvent()
    object OnAddExercise : NewSessionEvent()
    data class OnAddExerciseWithName(val name: String) : NewSessionEvent() // Nuevo evento
    data class OnRemoveExercise(val exerciseId: String) : NewSessionEvent()

    data class OnAddSetToExercise(val exerciseId: String): NewSessionEvent()
    data class OnUpdateSetInExercise(val exerciseId: String, val setIndex: Int, val updatedSet: ExerciseSet) : NewSessionEvent()
    data class OnRemoveSetFromExercise(val exerciseId: String, val setIndex: Int) : NewSessionEvent()

    data class OnExerciseNotesChanged(val exerciseId: String, val notes: String) : NewSessionEvent()
    data class OnExercisePhotoAdded(val exerciseId: String, val uri: String) : NewSessionEvent()

    object OnSaveSession : NewSessionEvent()
}
