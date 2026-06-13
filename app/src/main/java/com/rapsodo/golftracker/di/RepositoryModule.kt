package com.rapsodo.golftracker.di

import com.rapsodo.golftracker.data.repository.GolfRepositoryImpl
import com.rapsodo.golftracker.domain.repository.GolfRepository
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
    abstract fun bindGolfRepository(
        impl: GolfRepositoryImpl
    ): GolfRepository
}