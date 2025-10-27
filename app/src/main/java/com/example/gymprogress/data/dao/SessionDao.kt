package com.example.gymprogress.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.gymprogress.data.entities.ExerciseEntity
import com.example.gymprogress.data.entities.ExerciseSetEntity
import com.example.gymprogress.data.entities.SessionEntity
import com.example.gymprogress.domain.model.relations.SessionWithExercisesAndSets
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

// SessionDao.kt
@Dao
interface SessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionEntity): Long

    @Update
    suspend fun updateSession(session: SessionEntity)

    @Query("DELETE FROM sessions WHERE id = :sessionId") //Nombre de la tabla de Sesiones
    suspend fun deleteSessionById(sessionId: String)

    @Transaction
    @Query("SELECT * FROM sessions ORDER BY date DESC")
    fun getSessionsWithExercisesAndSetsStream(): Flow<List<SessionWithExercisesAndSets>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExerciseEntities(exercises: List<ExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExerciseSetEntities(sets: List<ExerciseSetEntity>)

    @Query("SELECT * FROM sessions ORDER BY date DESC")
    fun getSessionEntitiesStream(): Flow<List<SessionEntity>>



    @Query("SELECT * FROM sessions WHERE id = :sessionId")
    suspend fun getSessionEntityById(sessionId: String): SessionEntity?

    @Transaction
    @Query("SELECT * FROM sessions ORDER BY date DESC LIMIT :limit")
    fun getRecentSessionsWithExercisesAndSetsStream(limit: Int): Flow<List<SessionWithExercisesAndSets>>

    @Transaction
    @Query("SELECT * FROM sessions WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getSessionsWithExercisesAndSetsStreamBetweenDates(startDate: LocalDate, endDate: LocalDate): Flow<List<SessionWithExercisesAndSets>>


    @Transaction
    @Query("SELECT * FROM sessions WHERE id = :sessionId")
    fun getSessionWithExercisesAndSetsByIdStream(sessionId: String): Flow<SessionWithExercisesAndSets?>


    @Transaction
    @Query("SELECT * FROM sessions WHERE id = :sessionId")
    suspend fun getSessionWithExercisesAndSetsById(sessionId: String): SessionWithExercisesAndSets?


    @Query("SELECT * FROM sessions WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getSessionsBetweenDates(startDate: LocalDate, endDate: LocalDate): Flow<List<SessionEntity>>

    @Transaction
    suspend fun insertSessionWithExercisesAndSets(
        session: SessionEntity,
        exercises: List<ExerciseEntity>,
        sets: List<ExerciseSetEntity>
    ) {
        insertSession(session)
        if (exercises.isNotEmpty()) {
            insertExerciseEntities(exercises)
        }
        if (sets.isNotEmpty()) {
            insertExerciseSetEntities(sets)
        }
    }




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