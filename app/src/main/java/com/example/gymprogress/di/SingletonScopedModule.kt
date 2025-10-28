package com.example.gymprogress.di

import com.example.gymprogress.domain.usecase.RmCalculationUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SingletonScopedModule {

    @Provides
    @Singleton
    fun provideRmCalculationUseCase(): RmCalculationUseCase = RmCalculationUseCase()

}