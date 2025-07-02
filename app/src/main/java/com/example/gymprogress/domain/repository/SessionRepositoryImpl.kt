package com.example.gymprogress.domain.repository

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.room.withTransaction
import com.data.AppDatabase
import com.data.dao.ExerciseDao
import com.data.dao.SessionDao
import com.data.entities.toExerciseEntity
import com.data.entities.toExerciseSetEntity
import com.data.entities.toSessionEntity
import com.example.gymprogress.domain.model.Session
import com.example.gymprogress.domain.model.relations.toDomainModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

class SessionRepositorympl @Inject constructor(
    private val sessionDao: SessionDao,
    private val exerciseDao: ExerciseDao,
    private val db: AppDatabase
) : SessionRepository {

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun getSessionsForWeek(dateInWeek: LocalDate): Flow<List<Session>> {
        val firstDayOfWeek = dateInWeek.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
        val lastDayOfWeek = dateInWeek.with(java.time.temporal.TemporalAdjusters.nextOrSame(java.time.DayOfWeek.SUNDAY))

        return sessionDao.getSessionsWithExercisesAndSetsStreamBetweenDates(
            firstDayOfWeek,
            lastDayOfWeek
        ).map { listPojo ->
            listPojo.map { pojo ->
                pojo.toDomainModel()
            }
        }
    }

    override fun getRecentSessions(count: Int): Flow<List<Session>> {
        return sessionDao.getRecentSessionsWithExercisesAndSetsStream(count).map { listPojo ->
            listPojo.map { pojo ->
                pojo.toDomainModel()
            }
        }
    }

    override fun getSessionsBetweenDates(startDate: LocalDate, endDate: LocalDate): Flow<List<Session>> {
        return sessionDao.getSessionsWithExercisesAndSetsStreamBetweenDates(startDate, endDate)
            .map { listPojo ->
                listPojo.map { pojo ->
                    pojo.toDomainModel()
                }
            }
    }

    override suspend fun getSessionById(sessionId: String): Session? {
        val sessionPojo = sessionDao.getSessionWithExercisesAndSetsById(sessionId)
        return sessionPojo?.toDomainModel()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun updateSession(session: Session) {
        val sessionEntity = session.toSessionEntity()

        // Prepara las nuevas listas de ExerciseEntity y ExerciseSetEntity
        val newExerciseEntities = mutableListOf<com.data.entities.ExerciseEntity>()
        val newExerciseSetEntities = mutableListOf<com.data.entities.ExerciseSetEntity>()

        session.exercises.forEach { domainExercise ->
            val exerciseEntity = domainExercise.toExerciseEntity(sessionEntity.id) // Usa el ID de la sesión existente
            newExerciseEntities.add(exerciseEntity)
            domainExercise.sets.forEach { domainSet ->
                val setEntity = domainSet.toExerciseSetEntity(exerciseEntity.id) // Usa el ID del ejercicio
                newExerciseSetEntities.add(setEntity)
            }
        }

        try {
            db.withTransaction {
                // 1. Actualizar la entidad Session
                sessionDao.updateSession(sessionEntity) // Ahora este método existe

                // 2. Borrar los ejercicios y series viejos asociados a esta sesión
                //    Necesitas una forma eficiente de hacer esto en tu ExerciseDao.
                //    Ejemplo:
                exerciseDao.deleteExerciseById(sessionEntity.id) // Asume que tienes este método en ExerciseDao
                exerciseDao.deleteExercisesForSession(sessionEntity.id) // Asume que tienes este método en ExerciseDao

                // 3. Insertar los nuevos ejercicios y series
                if (newExerciseEntities.isNotEmpty()) {
                    exerciseDao.insertAllExercises(newExerciseEntities)
                }
                if (newExerciseSetEntities.isNotEmpty()) {
                    exerciseDao.insertAllExerciseSets(newExerciseSetEntities)
                }
            }
        } catch (e: Exception) {
            // Manejar error de actualización
            throw e
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun insertSession(session: Session) {
        val sessionEntity = session.toSessionEntity()
        val exerciseEntitiesToInsert = mutableListOf<com.data.entities.ExerciseEntity>()
        val exerciseSetEntitiesToInsert = mutableListOf<com.data.entities.ExerciseSetEntity>()

        session.exercises.forEach { domainExercise ->
            val exerciseEntity = domainExercise.toExerciseEntity(sessionEntity.id)
            exerciseEntitiesToInsert.add(exerciseEntity)

            domainExercise.sets.forEach { domainSet ->
                val setEntity = domainSet.toExerciseSetEntity(exerciseEntity.id)
                exerciseSetEntitiesToInsert.add(setEntity)
            }
        }

        try {
            db.withTransaction {
                val sessionId = sessionDao.insertSession(sessionEntity)

                if (exerciseEntitiesToInsert.isNotEmpty()) {
                    exerciseDao.insertAllExercises(exerciseEntitiesToInsert)
                }
                if (exerciseSetEntitiesToInsert.isNotEmpty()) {
                    exerciseDao.insertAllExerciseSets(exerciseSetEntitiesToInsert)
                }
            }
        } catch (e: Exception) {
            throw e
        }
    }
}