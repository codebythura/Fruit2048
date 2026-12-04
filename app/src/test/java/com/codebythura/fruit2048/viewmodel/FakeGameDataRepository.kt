package com.codebythura.fruit2048.viewmodel

import com.codebythura.fruit2048.di.GameDataRepoModule
import com.codebythura.fruit2048.repository.GameData
import com.codebythura.fruit2048.repository.GameDataRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton


@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [GameDataRepoModule::class]
)
abstract class FakeGameDataRepoModule {
    @Binds
    @Singleton
    abstract fun provideFakeDataStore(fake: FakeGameDataRepository) : GameDataRepository
}

@Singleton
class FakeGameDataRepository @Inject constructor() : GameDataRepository {

    private val _appDataStoreFlow = MutableStateFlow(GameData())
    override val appDataStoreFlow: Flow<GameData> = _appDataStoreFlow

    override suspend fun markAsPlayGuideShown() {
        _appDataStoreFlow.update { it.copy(showPlayGuide = false) }
    }

    override suspend fun updateBestScore(newScore: Int): Boolean {
        if (newScore > _appDataStoreFlow.value.bestScore) {
            _appDataStoreFlow.update { it.copy(bestScore = newScore) }
            return true
        }
        return false
    }

    fun showPlayGuide() {
        _appDataStoreFlow.update { it.copy(showPlayGuide = true) }
    }

    fun setBestScore(newScore : Int) {
        _appDataStoreFlow.update { it.copy(bestScore = newScore) }
    }

    fun resetBestScore() {
        _appDataStoreFlow.update { it.copy(bestScore = 0) }
    }

}