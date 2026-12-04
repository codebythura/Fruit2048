package com.codebythura.fruit2048.repository

import androidx.datastore.core.DataStore
import com.codebythura.fruit2048.AppData
import com.codebythura.fruit2048.copy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class GameData(
    val bestScore: Int = 0,
    val showPlayGuide: Boolean = false,
)

interface GameDataRepository {
    val appDataStoreFlow: Flow<GameData>
    suspend fun markAsPlayGuideShown()
    suspend fun updateBestScore(newScore: Int): Boolean
}

class DataStoreRepositoryImpl @Inject constructor(private val datastore: DataStore<AppData>) : GameDataRepository {

    override val appDataStoreFlow: Flow<GameData> = datastore.data
        .map {
            GameData(
                bestScore = it.bestScore,
                showPlayGuide = !it.hasSeenPlayGuide,
            )
        }
        .flowOn(Dispatchers.IO)

    override suspend fun markAsPlayGuideShown() {
        withContext(Dispatchers.IO) {
            datastore.updateData { currentData ->
                currentData.copy {
                    this.hasSeenPlayGuide = true
                }
            }
        }
    }

    override suspend fun updateBestScore(newScore: Int): Boolean =
        withContext(Dispatchers.IO) {
            var updated = false
            datastore.updateData { currentData ->
                currentData.copy {
                    if (newScore > bestScore) {
                        bestScore = newScore
                        updated = true
                    }
                }
            }
            return@withContext updated
        }


}