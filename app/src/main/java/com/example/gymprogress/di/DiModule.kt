package com.example.gymprogress.di

import android.content.Context
import androidx.room.Room
import com.example.gymprogress.data.AppDatabase
import com.example.gymprogress.data.dao.BodyMeasurementDao
import com.example.gymprogress.data.dao.ExerciseDao
import com.example.gymprogress.data.dao.GoalDao
import com.example.gymprogress.data.dao.ProfileDao
import com.example.gymprogress.data.dao.SessionDao
import com.example.gymprogress.data.repository.ExerciseRepository
import com.example.gymprogress.data.repository.ExerciseRepositoryImpl
import com.example.gymprogress.domain.repository.UserPreferencesRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

import com.example.gymprogress.di.migration.MIGRATION_7_8
import com.example.gymprogress.di.migration.MIGRATION_9_10
import com.example.gymprogress.di.migration.MIGRATION_10_11
import com.example.gymprogress.data.dao.MealDao
import com.example.gymprogress.data.dao.StepsDao



@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "gym_progress_db"
        )
            .addMigrations(MIGRATION_7_8, MIGRATION_9_10, MIGRATION_10_11)
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideStepsDao(appDatabase: AppDatabase): StepsDao {
        return appDatabase.stepsDao()
    }

    @Provides
    @Singleton
    fun provideMealDao(appDatabase: AppDatabase): MealDao {
        return appDatabase.mealDao()
    }
    @Provides
    @Singleton
    fun provideProfileDao(appDatabase: AppDatabase): ProfileDao {
        return appDatabase.profileDao()
    }

    @Provides
    @Singleton
    fun provideSessionDao(appDatabase: AppDatabase): SessionDao {
        return appDatabase.sessionDao()
    }

    @Provides
    @Singleton
    fun provideExerciseDao(appDatabase: AppDatabase): ExerciseDao {
        return appDatabase.exerciseDao()
    }
    @Singleton
    @Provides
    fun provideUserPreferencesRepository(@ApplicationContext context: Context): UserPreferencesRepository {
        return UserPreferencesRepository(context)
    }
    @Provides
    @Singleton
    fun provideBodyMeasurementDao(appDatabase: AppDatabase): BodyMeasurementDao {
        return appDatabase.bodyMeasurementDao()
    }
    @Provides
    @Singleton
    fun provideGoalDao(appDatabase: AppDatabase): GoalDao {
        return appDatabase.goalDao()
    }
    @Provides
    @Singleton
    fun provideExerciseRepository(exerciseDao: ExerciseDao): ExerciseRepository {
        return ExerciseRepositoryImpl(exerciseDao)
    }

    @Provides
    @Singleton
    fun provideMoshi(): Moshi {
        return Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }
}