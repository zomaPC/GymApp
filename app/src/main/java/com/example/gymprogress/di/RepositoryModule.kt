package com.example.gymprogress.di

import com.example.gymprogress.domain.repository.GoalRepository
import com.example.gymprogress.domain.repository.GoalRepositoryImpl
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
    @Singleton
    abstract fun bindSessionRepository(
        sessionRepositoryImpl: SessionRepositoryImpl
    ): SessionRepository

    @Binds
    @Singleton
    abstract fun bindGoalRepository(
        goalRepositoryImpl: GoalRepositoryImpl
    ): GoalRepository

    @Binds
    @Singleton
    abstract fun bindMealRepository(
        mealRepositoryImpl: com.example.gymprogress.domain.repository.MealRepositoryImpl
    ): com.example.gymprogress.domain.repository.MealRepository

    @Binds
    @Singleton
    abstract fun bindStepsRepository(
        stepsRepositoryImpl: com.example.gymprogress.domain.repository.StepsRepositoryImpl
    ): com.example.gymprogress.domain.repository.StepsRepository

    @Binds
    @Singleton
    abstract fun bindExerciseCatalogRepository(
        exerciseCatalogRepositoryImpl: com.example.gymprogress.data.repository.ExerciseCatalogRepositoryImpl
    ): com.example.gymprogress.domain.repository.ExerciseCatalogRepository
}
