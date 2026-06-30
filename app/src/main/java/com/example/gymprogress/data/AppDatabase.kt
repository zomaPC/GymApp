package com.example.gymprogress.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

import com.example.gymprogress.data.dao.BodyMeasurementDao
import com.example.gymprogress.data.dao.ExerciseDao
import com.example.gymprogress.data.dao.GoalDao
import com.example.gymprogress.data.dao.ProfileDao
import com.example.gymprogress.data.dao.SessionDao
import com.example.gymprogress.data.dao.MealDao
import com.example.gymprogress.data.dao.StepsDao
import com.example.gymprogress.data.entities.BodyMeasurement
import com.example.gymprogress.data.entities.DailyStepsEntity
import com.example.gymprogress.data.entities.ExerciseEntity
import com.example.gymprogress.data.entities.ExerciseSetEntity
import com.example.gymprogress.data.entities.Goal
import com.example.gymprogress.data.entities.MealEntity
import com.example.gymprogress.data.entities.ProfileEntity
import com.example.gymprogress.data.entities.SessionEntity

@Database(
    entities = [
        SessionEntity::class,
        ExerciseEntity::class,
        ExerciseSetEntity::class,
        ProfileEntity::class,
        Goal::class,
        BodyMeasurement::class,
        MealEntity::class,
        DailyStepsEntity::class
               ],
    version = 11, // Actualizado de 10 a 11 para incluir la tabla de pasos
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase: RoomDatabase(){
    abstract fun sessionDao(): SessionDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun profileDao(): ProfileDao
    abstract fun goalDao(): GoalDao
    abstract fun bodyMeasurementDao(): BodyMeasurementDao
    abstract fun mealDao(): MealDao
    abstract fun stepsDao(): StepsDao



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