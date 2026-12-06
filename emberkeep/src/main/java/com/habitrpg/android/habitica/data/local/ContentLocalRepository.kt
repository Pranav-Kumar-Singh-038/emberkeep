package com.habitrpg.android.emberkeep.data.local

import com.habitrpg.android.emberkeep.models.ContentResult
import com.habitrpg.android.emberkeep.models.WorldState
import kotlinx.coroutines.flow.Flow

interface ContentLocalRepository : BaseLocalRepository {
    fun saveContent(contentResult: ContentResult)

    fun saveWorldState(worldState: WorldState)

    fun getWorldState(): Flow<WorldState>
}
