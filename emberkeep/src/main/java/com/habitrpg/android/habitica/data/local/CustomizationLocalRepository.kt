package com.habitrpg.android.emberkeep.data.local

import com.habitrpg.android.emberkeep.models.inventory.Customization
import kotlinx.coroutines.flow.Flow

interface CustomizationLocalRepository : ContentLocalRepository {
    fun getCustomizations(
        type: String,
        category: String?,
        onlyAvailable: Boolean,
    ): Flow<List<Customization>>
}
