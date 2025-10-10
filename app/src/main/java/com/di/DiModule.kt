package com.di

import android.content.Context
import androidx.room.Room
import com.data.AppDatabase
import com.data.dao.ExerciseDao
import com.data.dao.GoalDao
import com.data.dao.SessionDao
import com.example.gymprogress.domain.repository.GoalRepository
import com.example.gymprogress.domain.repository.GoalRepositoryImpl
import com.example.gymprogress.domain.repository.UserPreferencesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import com.data.dao.BodyMeasurementDao
import com.data.entities.BodyMeasurement
import com.di.migration.MIGRATION_7_8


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
            .addMigrations(MIGRATION_7_8)
            .build()
    }
    @Provides
    @Singleton
    fun provideProfileDao(appDatabase: AppDatabase): com.data.dao.ProfileDao {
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
}

