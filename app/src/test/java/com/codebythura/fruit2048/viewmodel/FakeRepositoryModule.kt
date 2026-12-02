package com.codebythura.fruit2048.viewmodel

import com.codebythura.fruit2048.di.RepositoryModule
import com.codebythura.fruit2048.repository.DataStoreRepository
import com.codebythura.fruit2048.repository.GameStateRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton


@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [RepositoryModule::class]
)
abstract class FakeRepositoryModule {

    @Binds
    @Singleton
    abstract fun provideFakeDataStore(fake: FakeDataStoreRepository) : DataStoreRepository

    @Binds
    @Singleton
    abstract fun provideFakeGameStateRepo(repo: FakeGameStateRepository) : GameStateRepository



}