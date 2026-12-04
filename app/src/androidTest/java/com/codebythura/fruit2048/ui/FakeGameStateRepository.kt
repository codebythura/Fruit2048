package com.codebythura.fruit2048.ui


import dagger.Binds
import dagger.Module
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import javax.inject.Singleton
import com.codebythura.fruit2048.database.GameStateEntity
import com.codebythura.fruit2048.di.GameStateRepoModule
import com.codebythura.fruit2048.repository.GameStateRepository
import javax.inject.Inject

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

    private val statesFlow = MutableStateFlow<List<GameStateEntity>>(emptyList())

    override fun observeRowCount(): Flow<Int> = statesFlow.map { it.size }

    override suspend fun getRowCount(): Int = statesFlow.value.size

    override suspend fun onUndo(): GameStateEntity? {
        var previousState: GameStateEntity? = null
        statesFlow.update { current ->
            if (current.isEmpty()) {
                previousState = null
                current
            } else {
                // Mirrors deleting the latest state and returning what remains (or null if none)
                val updated = current.dropLast(1)
                previousState = updated.lastOrNull()
                updated
            }
        }
        return previousState
    }

    override suspend fun onResume(): GameStateEntity? = statesFlow.value.lastOrNull()

    override suspend fun saveState(state: GameStateEntity) {
        statesFlow.update { current -> current + state }
    }

    override suspend fun deleteAllStates() {
        statesFlow.value = emptyList()
    }

    fun setState(state : GameStateEntity) {
        statesFlow.update { current -> current + state }
    }

    fun setStates(states: List<GameStateEntity>) {
        statesFlow.value = states
    }


}