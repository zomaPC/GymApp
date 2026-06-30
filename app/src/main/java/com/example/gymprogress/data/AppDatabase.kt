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
import com.example.gymprogress.data.entities.BodyMeasurement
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
        MealEntity::class
               ],
    version = 10, // Actualizado de 9 a 10 para incluir la tabla de comidas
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