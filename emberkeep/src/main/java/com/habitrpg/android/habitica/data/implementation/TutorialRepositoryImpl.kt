package com.habitrpg.android.emberkeep.data.implementation

import com.habitrpg.android.emberkeep.data.ApiClient
import com.habitrpg.android.emberkeep.data.TutorialRepository
import com.habitrpg.android.emberkeep.data.local.TutorialLocalRepository
import com.habitrpg.android.emberkeep.models.TutorialStep
import com.habitrpg.android.emberkeep.modules.AuthenticationHandler
import kotlinx.coroutines.flow.Flow

class TutorialRepositoryImpl(
    localRepository: TutorialLocalRepository,
    apiClient: ApiClient,
    authenticationHandler: AuthenticationHandler,
) : BaseRepositoryImpl<TutorialLocalRepository>(localRepository, apiClient, authenticationHandler),
    TutorialRepository {
    override fun getTutorialStep(key: String): Flow<TutorialStep> = localRepository.getTutorialStep(key)

    override fun getTutorialSteps(keys: List<String>): Flow<List<TutorialStep>> = localRepository.getTutorialSteps(keys)
}
