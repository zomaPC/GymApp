package com.example.gymprogress.domain.repository

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.room.withTransaction
import com.data.AppDatabase
import com.data.dao.ExerciseDao
import com.data.dao.SessionDao
import com.data.entities.ExerciseEntity
import com.data.entities.ExerciseSetEntity
import com.data.entities.toExerciseEntity
import com.data.entities.toExerciseSetEntity
import com.data.entities.toSessionEntity
import com.example.gymprogress.domain.model.Session
import com.example.gymprogress.domain.model.relations.toDomainModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject


class SessionRepositoryImpl @Inject constructor(
    private val sessionDao: SessionDao,
    private val exerciseDao: ExerciseDao,
    private val db: AppDatabase

) : SessionRepository {

    override fun getAllSessionsStream(): Flow<List<Session>> {
        return sessionDao.getSessionsWithExercisesAndSetsStream().map { listPojo ->
            listPojo.map { pojo ->
                pojo.toDomainModel()
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun insertSession(session: Session) {
        val sessionEntity = session.toSessionEntity()
        val exerciseEntities  = mutableListOf<ExerciseEntity>()
        val exerciseSetEntities = mutableListOf<ExerciseSetEntity>()

        session.exercises.forEach { domainExercise ->
            val exerciseEntity = domainExercise.toExerciseEntity(sessionEntity.id)
            exerciseEntities.add(exerciseEntity)

            domainExercise.sets.forEach { domainSet ->
                val setEntity = domainSet.toExerciseSetEntity(exerciseEntity.id)
                exerciseSetEntities.add(setEntity)

            }
        }

        try {
            db.withTransaction {
                sessionDao.insertSession(sessionEntity)
            }
            sessionDao.insertSession(sessionEntity) // Asume que este es insertSessionOnly
            if (exerciseEntities.isNotEmpty()) {
                exerciseDao.insertAllExercises(exerciseEntities)
            }
            if (exerciseSetEntities.isNotEmpty()) {
                exerciseDao.insertAllExerciseSets(exerciseSetEntities)
            }
        } catch (e: Exception) {
            // Manejar error de inserción, posiblemente revertir si es posible (Room no lo hace fácil sin @Transaction)
            throw e // Relanzar para que el ViewModel lo maneje
        }
    }
      //  sessionDao.insertSession(sessionEntity)
        //exerciseDao.insertAllExercises(exerciseEntities) // Asumiendo que insertAllExercises existe y es lo que quieres
        //exerciseDao.insertAllExerciseSets(exerciseSetEntities)
    }


