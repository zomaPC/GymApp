package com.example.gymprogress.domain.repository

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.room.withTransaction
import com.example.gymprogress.data.AppDatabase
import com.example.gymprogress.data.dao.ExerciseDao
import com.example.gymprogress.data.dao.SessionDao
import com.example.gymprogress.data.entities.ExerciseEntity
import com.example.gymprogress.data.entities.ExerciseSetEntity
import com.example.gymprogress.data.entities.toExerciseEntity
import com.example.gymprogress.data.entities.toExerciseSetEntity
import com.example.gymprogress.data.entities.toSessionEntity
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

                    null // O manejar el error de otra forma
                }
            }.filterNotNull()
        }
    }

    override fun getSessionsHistoryStream(): Flow<List<Session>> {
        return sessionDao.getSessionsWithExercisesAndSetsStream()
            .map { listSessionWithExercisesAndSetsPojo ->
                listSessionWithExercisesAndSetsPojo.mapNotNull { pojo ->
                    try {
                        pojo.toDomainModel()
                    } catch (e: Exception) {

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

                        null
                    }
                }
            }
    }


    override fun getSessionById(sessionId: String): Flow<Session?> { // <--- CAMBIO AQUÍ

        return sessionDao.getSessionWithExercisesAndSetsByIdStream(sessionId)
            .map { sessionPojo ->

                try {
                    sessionPojo?.toDomainModel()
                } catch (e: Exception) {

                    null
                }
            }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun updateSession(session: Session) {

        val sessionEntity = session.toSessionEntity()


        val newExerciseEntities = mutableListOf<ExerciseEntity>()
        val newExerciseSetEntities = mutableListOf<ExerciseSetEntity>()

        session.exercises.forEach { domainExercise ->
            val exerciseEntity = domainExercise.toExerciseEntity(sessionEntity.id)
            newExerciseEntities.add(exerciseEntity)
            domainExercise.sets.forEach { domainSet ->
                val setEntity = domainSet.toExerciseSetEntity(exerciseEntity.id)
                newExerciseSetEntities.add(setEntity)
            }
        }

        try {
            appDatabase.withTransaction {

                sessionDao.updateSession(sessionEntity)


                exerciseDao.deleteExercisesForSession(sessionEntity.id)

                if (newExerciseEntities.isNotEmpty()) {

                    exerciseDao.insertAllExercises(newExerciseEntities)
                }
                if (newExerciseSetEntities.isNotEmpty()) {

                    exerciseDao.insertAllExerciseSets(newExerciseSetEntities)
                }

            }

        } catch (e: Exception) {

            throw e
        }
    }

    override suspend fun deleteSessionById(sessionId: String) {

        try{

            sessionDao.deleteSessionById(sessionId)

        } catch (e: Exception) {

            throw e
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun insertSession(session: Session) {
        val sessionEntity = session.toSessionEntity()

        val exerciseEntitiesToInsert = mutableListOf<ExerciseEntity>()
        val exerciseSetEntitiesToInsert = mutableListOf<ExerciseSetEntity>()

        session.exercises.forEach { domainExercise ->
            val exerciseEntity = domainExercise.toExerciseEntity(sessionEntity.id)
            exerciseEntitiesToInsert.add(exerciseEntity)
            domainExercise.sets.forEach { domainSet ->
                val setEntity = domainSet.toExerciseSetEntity(exerciseEntity.id)
                exerciseSetEntitiesToInsert.add(setEntity)
            }
        }
        try {
            sessionDao.insertSessionWithExercisesAndSets(
                sessionEntity,
                exerciseEntitiesToInsert,
                exerciseSetEntitiesToInsert
            )

        } catch (e: Exception) {

            throw e
        }
    }
}