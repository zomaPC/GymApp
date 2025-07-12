package com.example.gymprogress.domain.repository

import android.os.Build
import android.util.Log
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

class SessionRepositoryImpl @Inject constructor(
    private val appDatabase: AppDatabase, // <--- INYECTA AppDatabase
    private val sessionDao: SessionDao,
    private val exerciseDao: ExerciseDao   // <--- INYECTA ExerciseDao
) : SessionRepository { // Esto ahora estará bien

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
    override fun getSessionsHistoryStream(): Flow<List<Session>> {
        return sessionDao.getSessionsWithExercisesAndSetsStream() // Asume que este método existe en tu SessionDao y devuelve Flow<List<SessionWithExercisesAndSetsPojo>>
            .map { listSessionWithExercisesAndSetsPojo ->
                listSessionWithExercisesAndSetsPojo.map { pojo ->
                    try {
                        pojo.toDomainModel() // Tu función de extensión para mapear el Pojo de Room al modelo de dominio
                    } catch (e: Exception) {
                        // Loguea el error específico del POJO problemático
                        Log.e("HistoryStreamMap", "Error al mapear POJO a Session: $pojo", e)
                        // Decide cómo manejar esto:
                        // Opción 1: Re-lanzar para que el error se propague (puede crashear si no se maneja arriba)
                        // throw e
                        // Opción 2: Devolver null y filtrar más tarde (si tu lista puede tener nulos)
                        // null
                        // Opción 3: Devolver una sesión por defecto o vacía (menos ideal)
                        // Session(id = "error", day = "Error", date = LocalDate.now(), exercises = emptyList(), notes = "Error al cargar")
                        // Por ahora, para depurar, es mejor que se vea el error o se filtre.
                        // Si filtras, la sesión problemática no aparecerá.
                        Log.w("HistoryStreamMap", "Omitiendo sesión debido a error de mapeo: ${pojo.session.id}")
                        null // Ejemplo: devolver null para ser filtrado después
                    }
                }
            }
            .map { it.filterNotNull() } // Filtra cualquier sesión que haya resultado en null debido a un error de mapeo
    }


    // Ya tenías getRecentSessions, getSessionsBetweenDates, getSessionById bien en Impl
    // Asegúrate de que tengan 'override'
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
        Log.d(
            "DB_GET_BY_ID",
            "DAO getSessionWithExercisesAndSetsById($sessionId) devolvió SessionEntity con ImagePath: ${sessionPojo?.session?.sessionImageFilePath}"
        )

        return sessionPojo?.toDomainModel()
    }

    // Mueve getSessionsHistoryStream aquí también si no estaba.
    // Si ya lo tenías, asegúrate de que tiene 'override'.
    // Si no está aquí, y está en la interfaz, debes implementarlo.
    // Asumo que lo tenías en la clase que ahora es la interfaz.
    // Por ahora lo comentaré, ya que no estaba en tu Impl original.
    // Si necesitas getSessionsHistoryStream, descomenta y usa el código que tenías
    // en la clase SessionRepository original.
    /*
    override fun getSessionsHistoryStream(): Flow<List<Session>> {
         return sessionDao.getSessionsWithExercisesAndSetsStream()
             .map { listSessionWithExercisesAndSets ->
                 listSessionWithExercisesAndSets.map { sessionWithDetails ->
                     sessionWithDetails.toDomainModel()
                 }
             }
    }
    */


    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun updateSession(session: Session) {
        val sessionEntity = session.toSessionEntity()
        Log.d(
            "DB_UPDATE",
            "Antes de llamar a updateSession. SessionEntity ID: ${sessionEntity.id}, ImagePath: ${sessionEntity.sessionImageFilePath}"
        )
        val newExerciseEntities = mutableListOf<com.data.entities.ExerciseEntity>()
        val newExerciseSetEntities = mutableListOf<com.data.entities.ExerciseSetEntity>()

        session.exercises.forEach { domainExercise ->
            val exerciseEntity = domainExercise.toExerciseEntity(sessionEntity.id)
            newExerciseEntities.add(exerciseEntity)
            domainExercise.sets.forEach { domainSet ->
                val setEntity = domainSet.toExerciseSetEntity(exerciseEntity.id)
                newExerciseSetEntities.add(setEntity)
            }
        }

        // Usa la appDatabase inyectada para la transacción
        appDatabase.withTransaction {
            sessionDao.updateSession(sessionEntity) // Asume que este método existe y solo actualiza SessionEntity
            Log.d("DB_UPDATE", "Después de llamar a updateSession.")

            // Lógica de borrado (necesitarás métodos en ExerciseDao)
            // Ejemplo: exerciseDao.deleteExercisesForSession(sessionEntity.id)
            // Esto es una simplificación, la actualización completa es más compleja.
            // Por ahora, para que compile, comentaré las partes que dependen de métodos DAO no mostrados:
            // exerciseDao.deleteExerciseById(sessionEntity.id) // Necesitas este método en ExerciseDao
            // exerciseDao.deleteExercisesForSession(sessionEntity.id) // Necesitas este método en ExerciseDao


            if (newExerciseEntities.isNotEmpty()) {
                exerciseDao.insertAllExercises(newExerciseEntities)
            }
            if (newExerciseSetEntities.isNotEmpty()) {
                 exerciseDao.insertAllExerciseSets(newExerciseSetEntities)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun insertSession(session: Session) {
        val sessionEntity = session.toSessionEntity()
        Log.d(
            "DB_INSERT",
            "Antes de llamar a insertSession. SessionEntity ID: ${sessionEntity.id}, ImagePath: ${sessionEntity.sessionImageFilePath}"
        )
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

        sessionDao.insertSessionWithExercisesAndSets(sessionEntity, exerciseEntitiesToInsert, exerciseSetEntitiesToInsert)
        Log.d("DB_INSERT", "Después de llamar a insertSession.")
    }
}