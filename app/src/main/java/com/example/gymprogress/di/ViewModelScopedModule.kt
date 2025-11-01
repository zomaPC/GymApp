package com.example.gymprogress.di


import com.example.gymprogress.domain.usecase.CalculateOneRmUseCase
import com.example.gymprogress.domain.usecase.RmCalculationUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped
import javax.inject.Singleton

@Module
@InstallIn(ViewModelComponent::class)
object ViewModelScopedModule {

    @Provides
    fun provideRmCalculationUseCase(): RmCalculationUseCase = RmCalculationUseCase()

    @Provides
    @ViewModelScoped
    fun provideCalculateOneRmUseCase(): CalculateOneRmUseCase = CalculateOneRmUseCase()
}



