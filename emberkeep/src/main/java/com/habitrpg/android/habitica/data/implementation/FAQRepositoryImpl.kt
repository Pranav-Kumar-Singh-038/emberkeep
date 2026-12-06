package com.habitrpg.android.emberkeep.data.implementation

import com.habitrpg.android.emberkeep.data.ApiClient
import com.habitrpg.android.emberkeep.data.FAQRepository
import com.habitrpg.android.emberkeep.data.local.FAQLocalRepository
import com.habitrpg.android.emberkeep.models.FAQArticle
import com.habitrpg.android.emberkeep.modules.AuthenticationHandler
import kotlinx.coroutines.flow.Flow

class FAQRepositoryImpl(
    localRepository: FAQLocalRepository,
    apiClient: ApiClient,
    authenticationHandler: AuthenticationHandler,
) : BaseRepositoryImpl<FAQLocalRepository>(localRepository, apiClient, authenticationHandler),
    FAQRepository {
    override fun getArticle(position: Int): Flow<FAQArticle> = localRepository.getArticle(position)

    override fun getArticles(): Flow<List<FAQArticle>> = localRepository.articles
}
