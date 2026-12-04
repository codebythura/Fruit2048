package com.codebythura.fruit2048.viewmodel

import com.codebythura.fruit2048.database.GameStateEntity
import com.codebythura.fruit2048.di.GameStateRepoModule
import com.codebythura.fruit2048.repository.GameStateRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton


@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [GameStateRepoModule::class]
)
abstract class FakeGameStateRepoModule {
    @Binds
    @Singleton
    abstract fun bindGameStateRepository(impl: FakeGameStateRepository): GameStateRepository
}

class FakeGameStateRepository @Inject constructor() : GameStateRepository {

    private val states = mutableListOf<GameStateEntity>()
    private val statesFlow = MutableStateFlow(states.toList())

    override suspend fun getRowCount(): Int = states.size

    override fun observeRowCount(): Flow<Int> = statesFlow.map { it.size }

    override suspend fun onUndo(): GameStateEntity? {
        if (states.isEmpty()) return null
        states.removeAt(states.lastIndex)
        emitSnapshot()
        return states.lastOrNull()
    }

    override suspend fun onResume(): GameStateEntity? = states.lastOrNull()

    override suspend fun saveState(state: GameStateEntity) {
        states.add(state)
        emitSnapshot()
    }

    override suspend fun deleteAllStates() {
        states.clear()
        emitSnapshot()
    }

    private fun emitSnapshot() {
        statesFlow.value = states.toList()
    }

}