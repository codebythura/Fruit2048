package com.codebythura.fruit2048.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import com.codebythura.fruit2048.repository.GameDataRepository
import com.codebythura.fruit2048.repository.GameDataRepositoryImpl

@Module
@InstallIn(SingletonComponent::class)
abstract class GameDataRepoModule {
    @Binds
    @Singleton
    abstract fun bindDataStoreRepository(impl: GameDataRepositoryImpl): GameDataRepository
}