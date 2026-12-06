package com.habitrpg.android.emberkeep.interactors

import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import com.habitrpg.android.emberkeep.R
import com.habitrpg.android.emberkeep.helpers.SoundManager
import com.habitrpg.android.emberkeep.ui.views.emberkeepSnackbar
import com.habitrpg.shared.emberkeep.models.responses.TaskScoringResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

class DisplayItemDropUseCase
    @Inject
    constructor(
        private val soundManager: SoundManager,
    ) : UseCase<DisplayItemDropUseCase.RequestValues, Unit>() {
        override suspend fun run(requestValues: RequestValues) {
            val data = requestValues.data
            val snackbarText = StringBuilder(data?.drop?.dialog ?: "")

            if ((data?.questItemsFound ?: 0) > 0 && requestValues.showQuestItems) {
                if (snackbarText.isNotEmpty()) {
                    snackbarText.append('\n')
                }
                snackbarText.append(
                    requestValues.context.getString(
                        R.string.quest_items_found,
                        data!!.questItemsFound,
                    ),
                )
            }

            if (snackbarText.isNotEmpty()) {
                withContext(Dispatchers.Main) {
                    delay(3.seconds)
                    emberkeepSnackbar.showSnackbar(
                        requestValues.snackbarTargetView,
                        snackbarText,
                        emberkeepSnackbar.SnackbarDisplayType.DROP,
                        true,
                    )
                    soundManager.loadAndPlayAudio(SoundManager.SOUND_ITEM_DROP)
                }
            }
            return
        }

        class RequestValues(
            val data: TaskScoringResult?,
            val context: AppCompatActivity,
            val snackbarTargetView: ViewGroup,
            val showQuestItems: Boolean,
        ) : UseCase.RequestValues
    }
