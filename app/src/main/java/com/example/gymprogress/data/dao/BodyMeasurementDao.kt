package com.example.gymprogress.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.gymprogress.data.entities.BodyMeasurement
import kotlinx.coroutines.flow.Flow

@Dao
interface BodyMeasurementDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeasurement(measurement: BodyMeasurement): Long
    @Update
    suspend fun updateMeasurement(measurement: BodyMeasurement)
    @Query("SELECT * FROM body_measurements WHERE profileId = :profileId ORDER BY date DESC")
    fun getAllMeasurementsForProfile(profileId: Int): Flow<List<BodyMeasurement>>
    @Query("SELECT * FROM body_measurements WHERE profileId = :profileId ORDER BY date DESC LIMIT 1")
    fun getLatestMeasurementForProfile(profileId: Int): Flow<BodyMeasurement?>
    @Query("SELECT * FROM body_measurements WHERE id = :measurementId")
    suspend fun getMeasurementById(measurementId: Long): BodyMeasurement?
    // @Query("SELECT * FROM body_measurements WHERE profileId = :profileId AND date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    // fun getMeasurementsInDateRange(profileId: Int, startDate: Date, endDate: Date): Flow<List<BodyMeasurement>> // <--- CAMBIO AQUÍ

    @Query("DELETE FROM body_measurements WHERE id = :measurementId")
    suspend fun deleteMeasurementById(measurementId: Long)

}