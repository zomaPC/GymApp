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
    private val appDatabase: AppDatabase,
    private val sessionDao: SessionDao,
    private val exerciseDao: ExerciseDao,

) : SessionRepository {

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun getSessionsForWeek(dateInWeek: LocalDate): Flow<List<Session>> {
        val firstDayOfWeek =
            dateInWeek.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
        val lastDayOfWeek =
            dateInWeek.with(java.time.temporal.TemporalAdjusters.nextOrSame(java.time.DayOfWeek.SUNDAY))

        return sessionDao.getSessionsWithExercisesAndSetsStreamBetweenDates(
            firstDayOfWeek,
            lastDayOfWeek
        ).map { listPojo ->
            listPojo.map { pojo ->
                try {
                    pojo.toDomainModel()
                } catch (e: Exception) {
                    Log.e("SessionRepo", "Error mapeando SessionWithExercisesAndSets a Session en getSessionsForWeek para pojo: ${pojo.session.id}", e)
                    null // O manejar el error de otra forma
                }
            }.filterNotNull()
        }
    }

    override fun getSessionsHistoryStream(): Flow<List<Session>> {
        return sessionDao.getSessionsWithExercisesAndSetsStream()
            .map { listSessionWithExercisesAndSetsPojo ->
                listSessionWithExercisesAndSetsPojo.mapNotNull { pojo -> // Usar mapNotNull para simplificar
                    try {
                        pojo.toDomainModel()
                    } catch (e: Exception) {
                        Log.e("HistoryStreamMap", "Error al mapear POJO a Session: ${pojo.session.id}", e)
                        null
                    }
                }
            }
    }

    override fun getRecentSessions(count: Int): Flow<List<Session>> {
        return sessionDao.getRecentSessionsWithExercisesAndSetsStream(count).map { listPojo ->
            listPojo.mapNotNull { pojo ->
                try {
                    pojo.toDomainModel()
                } catch (e: Exception) {
                    Log.e("SessionRepo", "Error mapeando SessionWithExercisesAndSets a Session en getRecentSessions para pojo: ${pojo.session.id}", e)
                    null
                }
            }
        }
    }

    override fun getSessionsBetweenDates(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<Session>> {
        return sessionDao.getSessionsWithExercisesAndSetsStreamBetweenDates(startDate, endDate)
            .map { listPojo ->
                listPojo.mapNotNull { pojo ->
                    try {
                        pojo.toDomainModel()
                    } catch (e: Exception) {
                        Log.e("SessionRepo", "Error mapeando SessionWithExercisesAndSets a Session en getSessionsBetweenDates para pojo: ${pojo.session.id}", e)
                        null
                    }
                }
            }
    }

    // Implementación del nuevo getSessionById que devuelve Flow
    override fun getSessionById(sessionId: String): Flow<Session?> { // <--- CAMBIO AQUÍ
        Log.d("SessionRepo", "getSessionById FLOW para sessionId: $sessionId")
        return sessionDao.getSessionWithExercisesAndSetsByIdStream(sessionId) // Usa el nuevo método del DAO
            .map { sessionPojo ->
                Log.d("SessionRepo", "FLOW EMITTED from DAO for getSessionById. SessionPojo ID: ${sessionPojo?.session?.id}, ImagePath: ${sessionPojo?.session?.sessionImageFilePath}")
                try {
                    sessionPojo?.toDomainModel() // Asegúrate que toDomainModel() en SessionWithExercisesAndSets mapea sessionImageFilePath
                } catch (e: Exception) {
                    Log.e("SessionRepo", "Error mapeando SessionWithExercisesAndSets a Session en getSessionById para pojo: ${sessionPojo?.session?.id}", e)
                    null
                }
            }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun updateSession(session: Session) {
        Log.d("SessionRepo", "updateSession - Recibido: id=${session.id}, imagePath='${session.sessionImageFilePath}'")
        val sessionEntity = session.toSessionEntity()
        Log.d("SessionRepo", "Entidad preparada para update: id=${sessionEntity.id}, imagePath='${sessionEntity.sessionImageFilePath}'")

        val newExerciseEntities = mutableListOf<com.data.entities.ExerciseEntity>()
        val newExerciseSetEntities = mutableListOf<com.data.entities.ExerciseSetEntity>()

        session.exercises.forEach { domainExercise ->
            val exerciseEntity = domainExercise.toExerciseEntity(sessionEntity.id)
            newExerciseEntities.add(exerciseEntity)
            domainExercise.sets.forEach { domainSet ->
                val setEntity = domainSet.toExerciseSetEntity(exerciseEntity.id) // Asume que exerciseId es el ID del ExerciseEntity
                newExerciseSetEntities.add(setEntity)
            }
        }

        try {
            appDatabase.withTransaction {
                Log.d("SessionRepo", "Transacción update: ACTUALIZANDO SessionEntity.")
                sessionDao.updateSession(sessionEntity)

                Log.d("SessionRepo", "Transacción update: BORRANDO ejercicios antiguos para la sesión ${sessionEntity.id}.")
                exerciseDao.deleteExercisesForSession(sessionEntity.id) // Asume que esto borra también las series por CASCADE

                if (newExerciseEntities.isNotEmpty()) {
                    Log.d("SessionRepo", "Transacción update: INSERTANDO ${newExerciseEntities.size} nuevos ejercicios.")
                    exerciseDao.insertAllExercises(newExerciseEntities)
                }
                if (newExerciseSetEntities.isNotEmpty()) {
                    Log.d("SessionRepo", "Transacción update: INSERTANDO ${newExerciseSetEntities.size} nuevas series.")
                    exerciseDao.insertAllExerciseSets(newExerciseSetEntities)
                }
                Log.d("SessionRepo", "Transacción update: Operaciones completadas.")
            }
            Log.d("SessionRepo", "Transacción de actualización completada con éxito para session ID: ${session.id}.")
        } catch (e: Exception) {
            Log.e("SessionRepo", "¡¡ERROR DURANTE LA TRANSACCIÓN DE ACTUALIZACIÓN para session ID: ${session.id}!!", e)
            throw e
        }
    }

    override suspend fun deleteSessionById(sessionId: String) {
        Log.d("SessionRepo", "Intentando borrar sesión con ID: $sessionId")
        try{

            sessionDao.deleteSessionById(sessionId)
            Log.d("SessionRepo", "Sesión con ID: $sessionId borrada exitosamente (o intento enviado al DAO).")
        } catch (e: Exception) {
            Log.e("SessionRepo", "¡¡ERROR DURANTE LA ELIMINACIÓN para session ID: $sessionId!!", e)
            throw e
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun insertSession(session: Session) {
        val sessionEntity = session.toSessionEntity()
        Log.d(
            "SessionRepo",
            "insertSession - Entidad preparada: id=${sessionEntity.id}, imagePath='${sessionEntity.sessionImageFilePath}'"
        )
        val exerciseEntitiesToInsert = mutableListOf<com.data.entities.ExerciseEntity>()
        val exerciseSetEntitiesToInsert = mutableListOf<com.data.entities.ExerciseSetEntity>()

        session.exercises.forEach { domainExercise ->
            val exerciseEntity = domainExercise.toExerciseEntity(sessionEntity.id)
            exerciseEntitiesToInsert.add(exerciseEntity)
            domainExercise.sets.forEach { domainSet ->
                val setEntity = domainSet.toExerciseSetEntity(exerciseEntity.id) // Asume que exerciseId es el ID del ExerciseEntity
                exerciseSetEntitiesToInsert.add(setEntity)
            }
        }
        try {
            sessionDao.insertSessionWithExercisesAndSets( // Este ya es @Transaction en el DAO
                sessionEntity,
                exerciseEntitiesToInsert,
                exerciseSetEntitiesToInsert
            )
            Log.d("SessionRepo", "insertSessionWithExercisesAndSets completado para session ID: ${session.id}")
        } catch (e: Exception) {
            Log.e("SessionRepo", "¡¡ERROR DURANTE insertSessionWithExercisesAndSets para session ID: ${session.id}!!", e)
            throw e
        }
    }
}