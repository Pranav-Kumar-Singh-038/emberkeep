package com.habitrpg.android.emberkeep.interactors

import android.content.Context
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.habitrpg.android.emberkeep.emberkeepBaseApplication
import com.habitrpg.android.emberkeep.R
import com.habitrpg.android.emberkeep.data.InventoryRepository
import com.habitrpg.android.emberkeep.databinding.MountImageviewBinding
import com.habitrpg.android.emberkeep.models.inventory.Egg
import com.habitrpg.android.emberkeep.models.inventory.Food
import com.habitrpg.android.emberkeep.models.inventory.HatchingPotion
import com.habitrpg.android.emberkeep.models.inventory.Pet
import com.habitrpg.android.emberkeep.ui.views.BackgroundScene
import com.habitrpg.android.emberkeep.ui.views.SnackbarActivity
import com.habitrpg.android.emberkeep.ui.views.dialogs.emberkeepAlertDialog
import com.habitrpg.common.emberkeep.extensions.layoutInflater
import com.habitrpg.common.emberkeep.helpers.launchCatching
import com.habitrpg.common.emberkeep.theme.emberkeepTheme
import com.habitrpg.shared.emberkeep.models.responses.FeedResponse
import kotlinx.coroutines.MainScope
import javax.inject.Inject

class FeedPetUseCase
    @Inject
    constructor(
        private val inventoryRepository: InventoryRepository,
    ) : UseCase<FeedPetUseCase.RequestValues, FeedResponse?>() {
        override suspend fun run(requestValues: RequestValues): FeedResponse? {
            val feedResponse = inventoryRepository.feedPet(requestValues.pet, requestValues.food)
            (requestValues.context as? SnackbarActivity)?.showSnackbar(content = feedResponse?.message)
            if (feedResponse?.value == -1) {
                val mountWrapper = MountImageviewBinding.inflate(requestValues.context.layoutInflater)

                mountWrapper.mountImageview.setMount(requestValues.pet.key)
                val currentActivity =
                    emberkeepBaseApplication.getInstance(requestValues.context)?.currentActivity?.get()
                val dialog = emberkeepAlertDialog(requestValues.context)
                if (currentActivity != null) {
                    mountWrapper.backgroundView.setContent {
                        emberkeepTheme {
                            BackgroundScene(Modifier.clip(emberkeepTheme.shapes.large))
                        }
                    }
                    dialog.window?.let {
                        mountWrapper.root.setViewTreeSavedStateRegistryOwner(currentActivity)
                        it.decorView.setViewTreeSavedStateRegistryOwner(currentActivity)
                        mountWrapper.root.setViewTreeLifecycleOwner(currentActivity)
                        it.decorView.setViewTreeLifecycleOwner(currentActivity)
                    }
                }
                dialog.setTitle(
                    requestValues.context.getString(
                        R.string.evolved_pet_title,
                        "${requestValues.potion.text} ${requestValues.egg.mountText}",
                    ),
                )
                dialog.isCelebratory = true
                dialog.setAdditionalContentView(mountWrapper.root)
                dialog.addButton(R.string.onwards, true)
                dialog.addButton(R.string.share, false) { hatchingDialog, _ ->
                    val message =
                        requestValues.context.getString(
                            R.string.share_raised,
                            "${requestValues.potion.text} ${requestValues.egg.mountText}",
                        )
                    MainScope().launchCatching {
                        ShareMountUseCase().callInteractor(
                            ShareMountUseCase.RequestValues(
                                requestValues.pet.key,
                                message,
                                requestValues.context,
                            ),
                        )
                    }
                    hatchingDialog.dismiss()
                }
                dialog.enqueue()
            }
            return feedResponse
        }

        class RequestValues(
            val pet: Pet,
            val egg: Egg,
            val potion: HatchingPotion,
            val food: Food,
            val context: Context,
        ) : UseCase.RequestValues
    }
