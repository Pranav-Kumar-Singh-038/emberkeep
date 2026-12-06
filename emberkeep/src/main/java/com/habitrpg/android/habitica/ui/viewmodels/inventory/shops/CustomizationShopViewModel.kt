package com.habitrpg.android.emberkeep.ui.viewmodels.inventory.shops

import com.habitrpg.android.emberkeep.data.InventoryRepository
import com.habitrpg.android.emberkeep.data.UserRepository
import com.habitrpg.android.emberkeep.helpers.AppConfigManager
import com.habitrpg.android.emberkeep.ui.viewmodels.MainUserViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class CustomizationShopViewModel @Inject constructor(
    inventoryRepository: InventoryRepository,
    configManager: AppConfigManager,
    userRepository: UserRepository,
    userViewModel: MainUserViewModel
) : ShopViewModel(inventoryRepository, configManager, userRepository, userViewModel) {
}

