package com.di

import android.content.Context
import androidx.room.Room
import com.data.AppDatabase
import com.data.dao.ExerciseDao
import com.data.dao.SessionDao
import com.example.gymprogress.domain.repository.SessionRepository
import com.example.gymprogress.domain.repository.SessionRepositoryImpl
import dagger.Binds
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
    @Singleton // Asegura una única instancia de la base de datos
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "gym_progress_db" // Nombre de tu base de datos
        ).build()
    }

    @Provides
    @Singleton // Los DAOs generalmente son singletons si la DB lo es
    fun provideSessionDao(appDatabase: AppDatabase): SessionDao {
        return appDatabase.sessionDao()
    }

    @Provides
    @Singleton
    fun provideExerciseDao(appDatabase: AppDatabase): ExerciseDao {
        return appDatabase.exerciseDao()
    }
}

/*    @Module
    @InstallIn(SingletonComponent::class)
    abstract class RepositoryModule { // Usa 'abstract class' para métodos @Binds



        @Binds
        @Singleton // Opcional aquí si SessionRepositoryImpl ya es Singleton o sus dependencias lo son
        abstract fun bindSessionRepository(
            sessionRepositoryImpl: SessionRepositoryImpl
        ): SessionRepository

*/



