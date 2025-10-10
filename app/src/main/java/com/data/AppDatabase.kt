package com.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.data.dao.ExerciseDao
import com.data.dao.SessionDao
import com.data.entities.ExerciseEntity
import com.data.entities.ExerciseSetEntity
import com.data.entities.SessionEntity
import com.data.Converters
import com.data.dao.BodyMeasurementDao
import com.data.dao.GoalDao
import com.data.dao.ProfileDao
import com.data.entities.BodyMeasurement
import com.data.entities.Goal
import com.data.entities.ProfileEntity

@Database(
    entities = [
        SessionEntity::class,
        ExerciseEntity::class,
        ExerciseSetEntity::class,
        ProfileEntity::class,
        Goal::class,
    BodyMeasurement::class
               ],
    version = 8, // antes era la 7
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase: RoomDatabase(){
    abstract fun sessionDao(): SessionDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun profileDao(): ProfileDao
    abstract fun goalDao(): GoalDao
    abstract fun bodyMeasurementDao(): BodyMeasurementDao



    companion object{
        private var INSTANCE: AppDatabase? = null

        fun getDataBase(context: Context): AppDatabase{
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gym_progress_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}