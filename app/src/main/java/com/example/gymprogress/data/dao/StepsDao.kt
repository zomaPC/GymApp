package com.example.gymprogress.data.dao

import androidx.room.*
import com.example.gymprogress.data.entities.DailyStepsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StepsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSteps(dailySteps: DailyStepsEntity)

    @Query("SELECT * FROM daily_steps WHERE date = :date")
    suspend fun getStepsByDate(date: String): DailyStepsEntity?

    @Query("SELECT * FROM daily_steps ORDER BY date DESC")
    fun getAllSteps(): Flow<List<DailyStepsEntity>>

    @Delete
    suspend fun deleteSteps(dailySteps: DailyStepsEntity)
}
