package com.habitrpg.android.emberkeep.data

import com.habitrpg.android.emberkeep.models.ContentResult
import com.habitrpg.android.emberkeep.models.WorldState
import kotlinx.coroutines.flow.Flow

interface ContentRepository : BaseRepository {
    suspend fun retrieveContent(forced: Boolean = false): ContentResult?

    suspend fun retrieveWorldState(forced: Boolean = false): WorldState?

    fun getWorldState(): Flow<WorldState>
}
