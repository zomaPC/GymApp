package com.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.data.entities.SessionEntity
import com.example.gymprogress.domain.model.Session
import com.example.gymprogress.domain.model.relations.SessionWithExercisesAndSets
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

// SessionDao.kt
@Dao
interface SessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionEntity): Long

    @Update // <-- AÑADE ESTA ANOTACIÓN Y EL MÉTODO
    suspend fun updateSession(session: SessionEntity)

    @Transaction // ¡IMPORTANTE!
    @Query("SELECT * FROM sessions ORDER BY date DESC")
    fun getSessionsWithExercisesAndSetsStream(): Flow<List<SessionWithExercisesAndSets>>


    @Query("SELECT * FROM sessions ORDER BY date DESC")
    fun getSessionEntitiesStream(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE id = :sessionId")
    suspend fun getSessionEntityById(sessionId: String): SessionEntity?

    // Para getRecentSessionsStream
    @Transaction
    @Query("SELECT * FROM sessions ORDER BY date DESC LIMIT :limit") // 'date' debe ser comparable (e.g., Long timestamp o YYYY-MM-DD string)
    fun getRecentSessionsWithExercisesAndSetsStream(limit: Int): Flow<List<SessionWithExercisesAndSets>>

    // Para getSessionsStreamBetweenDates
    @Transaction
    @Query("SELECT * FROM sessions WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getSessionsWithExercisesAndSetsStreamBetweenDates(startDate: LocalDate, endDate: LocalDate): Flow<List<SessionWithExercisesAndSets>>

    // Para getSessionById
    @Transaction
    @Query("SELECT * FROM sessions WHERE id = :sessionId")
    suspend fun getSessionWithExercisesAndSetsById(sessionId: String): SessionWithExercisesAndSets?

    @Query("SELECT * FROM sessions WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
     fun getSessionsBetweenDates(startDate: LocalDate, endDate: LocalDate): Flow<List<SessionEntity>>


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