package com.habitrpg.android.emberkeep.data.implementation

import com.habitrpg.android.emberkeep.data.ApiClient
import com.habitrpg.android.emberkeep.data.CustomizationRepository
import com.habitrpg.android.emberkeep.data.local.CustomizationLocalRepository
import com.habitrpg.android.emberkeep.models.inventory.Customization
import com.habitrpg.android.emberkeep.modules.AuthenticationHandler
import kotlinx.coroutines.flow.Flow

class CustomizationRepositoryImpl(
    localRepository: CustomizationLocalRepository,
    apiClient: ApiClient,
    authenticationHandler: AuthenticationHandler,
) : BaseRepositoryImpl<CustomizationLocalRepository>(
        localRepository,
        apiClient,
        authenticationHandler,
    ),
    CustomizationRepository {
    override fun getCustomizations(
        type: String,
        category: String?,
        onlyAvailable: Boolean,
    ): Flow<List<Customization>> = localRepository.getCustomizations(type, category, onlyAvailable)
}
