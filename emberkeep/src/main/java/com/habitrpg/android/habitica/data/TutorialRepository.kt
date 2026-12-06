package com.habitrpg.android.emberkeep.data

import com.habitrpg.android.emberkeep.models.TutorialStep
import kotlinx.coroutines.flow.Flow

interface TutorialRepository : BaseRepository {
    fun getTutorialStep(key: String): Flow<TutorialStep>

    fun getTutorialSteps(keys: List<String>): Flow<out List<TutorialStep>>
}
