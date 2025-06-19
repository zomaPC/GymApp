package com.di

import com.example.gymprogress.domain.repository.SessionRepository
import com.example.gymprogress.domain.repository.SessionRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton // Puedes anotar con @Singleton aquí para asegurar que sea singleton
    abstract fun bindSessionRepository(
        sessionRepositoryImpl: SessionRepositoryImpl // Hilt sabrá cómo crear esto porque tiene @Inject constructor
    ): SessionRepository

    // Aquí también podrías añadir bindings para ExerciseRepository si lo tienes
    // @Binds
    // @Singleton
    // abstract fun bindExerciseRepository(
    //     exerciseRepositoryImpl: ExerciseRepositoryImpl
    // ): ExerciseRepository
}