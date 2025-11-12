package com.example.gymprogress.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.gymprogress.data.entities.ExerciseEntity
import com.example.gymprogress.data.entities.ExerciseSetEntity
import com.example.gymprogress.domain.model.relations.ExerciseWithSets
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: ExerciseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)

    suspend fun insertAllExercises(exercises: List<ExerciseEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExerciseSet(exerciseSet: ExerciseSetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllExerciseSets(sets: List<ExerciseSetEntity>)


    @Update
    suspend fun updateExercise(exercise: ExerciseEntity)

    @Transaction
    @Query("SELECT * FROM exercises WHERE sessionId = :sessionId ORDER BY name ASC")
    fun getExercisesWithSetsForSession(sessionId: String): Flow<List<ExerciseWithSets>>

    @Transaction
    @Query("SELECT * FROM exercises WHERE id = :exerciseId ")
    fun getExerciseWithSetsById(exerciseId: String): Flow<ExerciseWithSets?>


    @Query("DELETE FROM exercises WHERE id = :exerciseId")
    suspend fun deleteExerciseById(exerciseId: String)

    @Query("DELETE FROM exercises WHERE sessionId = :sessionId ")
    suspend fun deleteExercisesForSession(sessionId: String)

    @Query("SELECT * FROM exercises WHERE sessionId = :sessionId ORDER BY name ASC")
    fun getExerciseEntitiesForSession(sessionId: String): Flow<List<ExerciseEntity>>
}