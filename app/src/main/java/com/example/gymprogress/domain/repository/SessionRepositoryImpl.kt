package com.example.gymprogress.domain.repository

import com.data.dao.ExerciseDao
import com.data.dao.SessionDao
import com.example.gymprogress.domain.model.Session
import com.example.gymprogress.domain.model.relations.toDomainModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject


class SessionRepositoryImpl @Inject constructor(
    private val sessionDao: SessionDao,
    private val exerciseDao: ExerciseDao

) : SessionRepository {

    override fun getAllSessionsStream(): Flow<List<Session>> {
        return sessionDao.getSessionsWithExercisesAndSetsStream().map { listPojo ->
            listPojo.map { pojo ->
                pojo.toDomainModel()
            }
        }
    }
}