package com.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.data.entities.SessionEntity
import com.example.gymprogress.domain.model.Session
import com.example.gymprogress.domain.model.relations.SessionWithExercisesAndSets
import kotlinx.coroutines.flow.Flow

// SessionDao.kt
@Dao
interface SessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionEntity): Long

    @Transaction // ¡IMPORTANTE!
    @Query("SELECT * FROM sessions ORDER BY date DESC")
    fun getSessionsWithExercisesAndSetsStream(): Flow<List<SessionWithExercisesAndSets>>


    @Query("SELECT * FROM sessions ORDER BY date DESC")
    fun getSessionEntitiesStream(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE id = :sessionId")
    suspend fun getSessionEntityById(sessionId: String): SessionEntity?

    /*@Transaction
    suspend fun insertSessionWithDetails(
        session: SessionEntity,
        exercises: List<ExerciseEntity>,
        sets: List<ExerciseSetEntity>
    ){
        insertSessionWithDetails(session = session)
    }*/


   /* @Query("SELECT * FROM sessions ORDER BY date DESC")
    fun getAllSessionsOrderedByDateStream(): Flow<List<Session>>*/
}