package com.habitrpg.android.emberkeep.data.local

import com.habitrpg.android.emberkeep.models.TutorialStep
import kotlinx.coroutines.flow.Flow

interface TutorialLocalRepository : BaseLocalRepository {
    fun getTutorialStep(key: String): Flow<TutorialStep>

    fun getTutorialSteps(keys: List<String>): Flow<List<TutorialStep>>
}
