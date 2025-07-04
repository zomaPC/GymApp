package com.di

import android.content.Context
import androidx.room.Room
import com.data.AppDatabase
import com.data.dao.ExerciseDao
import com.data.dao.SessionDao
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
        ).fallbackToDestructiveMigration() // AÑADE ESTO DURANTE EL DESARROLLO
            .build()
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

    // ELIMINA COMPLETAMENTE EL RepositoryModule ANIDADO DE AQUÍ
    /*
    @Module
    @InstallIn(ViewModelComponent::class)
    abstract class RepositoryModule {
        @Binds
        abstract fun bindSessionRepository(
            sessionRepositoryImpl: SessionRepositorympl
        ): SessionRepository
    }
    */

}

