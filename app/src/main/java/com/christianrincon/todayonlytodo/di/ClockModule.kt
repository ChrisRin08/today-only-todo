package com.christianrincon.todayonlytodo.di

import com.christianrincon.todayonlytodo.domain.ClockProvider
import com.christianrincon.todayonlytodo.domain.SystemClockProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object ClockModule {
    @Provides
    fun provideClockProvider(systemClockProvider: SystemClockProvider): ClockProvider {
        return systemClockProvider
    }
}
