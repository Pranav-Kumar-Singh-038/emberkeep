package com.habitrpg.android.emberkeep.data

import com.habitrpg.android.emberkeep.models.inventory.Customization
import kotlinx.coroutines.flow.Flow

interface CustomizationRepository : BaseRepository {
    fun getCustomizations(
        type: String,
        category: String?,
        onlyAvailable: Boolean,
    ): Flow<List<Customization>>
}
