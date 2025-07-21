package com.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.data.entities.ExerciseEntity
import com.data.entities.ExerciseSetEntity
import com.data.entities.SessionEntity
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

    @Query("DELETE FROM sessions WHERE id = :sessionId") // 'sessions' es el nombre de tu tabla de sesiones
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

    // Este método se puede mantener si lo usas para alguna operación rápida y puntual
    // pero para la UI que necesita reaccionar a cambios, preferiremos el Flow.
    @Query("SELECT * FROM sessions WHERE id = :sessionId")
    suspend fun getSessionEntityById(sessionId: String): SessionEntity?

    @Transaction
    @Query("SELECT * FROM sessions ORDER BY date DESC LIMIT :limit")
    fun getRecentSessionsWithExercisesAndSetsStream(limit: Int): Flow<List<SessionWithExercisesAndSets>>

    @Transaction
    @Query("SELECT * FROM sessions WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getSessionsWithExercisesAndSetsStreamBetweenDates(startDate: LocalDate, endDate: LocalDate): Flow<List<SessionWithExercisesAndSets>>

    // Este es el que usaremos para obtener una sesión por ID y que reaccione a cambios.
    @Transaction
    @Query("SELECT * FROM sessions WHERE id = :sessionId")
    fun getSessionWithExercisesAndSetsByIdStream(sessionId: String): Flow<SessionWithExercisesAndSets?> // <--- CAMBIO AQUÍ

    // Mantenemos el suspend fun si lo necesitas para operaciones de una sola vez no reactivas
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