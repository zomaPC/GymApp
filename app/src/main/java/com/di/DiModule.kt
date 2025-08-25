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
        ).fallbackToDestructiveMigration()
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
    fun provideGoalDao(appDatabase: AppDatabase): GoalDao {
        return appDatabase.goalDao()
    }
}

