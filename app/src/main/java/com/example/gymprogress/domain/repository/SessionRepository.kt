package com.example.gymprogress.domain.repository

import android.os.Build
import androidx.annotation.RequiresApi
import com.data.dao.SessionDao
import com.data.entities.ExerciseEntity // Importa tus entidades
import com.data.entities.ExerciseSetEntity
import com.data.entities.SessionEntity
import com.data.entities.toExerciseEntity // Importa tus funciones de extensión
import com.data.entities.toExerciseSetEntity
import com.data.entities.toSessionEntity
import com.example.gymprogress.domain.model.Exercise
import com.example.gymprogress.domain.model.ExerciseSet
import com.example.gymprogress.domain.model.Session
import com.example.gymprogress.domain.model.relations.SessionWithExercisesAndSets
import com.example.gymprogress.domain.model.relations.toDomainModel // Importa la extensión para SessionWithExercisesAndSets
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

interface SessionRepository {

    fun getSessionsHistoryStream(): Flow<List<Session>>

    fun getRecentSessions(count: Int): Flow<List<Session>>

    fun getSessionsBetweenDates(startDate: LocalDate, endDate: LocalDate): Flow<List<Session>>

    @RequiresApi(Build.VERSION_CODES.O) // Mantén si es parte del contrato
    suspend fun getSessionsForWeek(dateInWeek: LocalDate): Flow<List<Session>> // Añadido desde tu Impl

    suspend fun getSessionById(sessionId: String): Session?

    @RequiresApi(Build.VERSION_CODES.O) // Mantén si es parte del contrato
    suspend fun insertSession(session: Session)

    @RequiresApi(Build.VERSION_CODES.O) // Mantén si es parte del contrato
    suspend fun updateSession(session: Session)

}