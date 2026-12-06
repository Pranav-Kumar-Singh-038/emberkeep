package com.habitrpg.common.emberkeep.views

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.habitrpg.common.emberkeep.helpers.AppConfigManager
import com.habitrpg.shared.emberkeep.models.Avatar

@Composable
fun ComposableAvatarView(
    avatar: Avatar?,
    configManager: AppConfigManager?,
    modifier: Modifier = Modifier,
    showBackground: Boolean = true,
    showPet: Boolean = true,
    showMount: Boolean = true,
    showSleeping: Boolean = true,
) {
    AndroidView(
        modifier = modifier, // Occupy the max size in the Compose UI tree
        factory = { context ->
            val view = AvatarView(context, showBackground, showPet, showMount, showSleeping)
            view.configManager = configManager
            return@AndroidView view
        },
        update = { view ->
            if (avatar != null) {
                view.setAvatar(avatar)
            }
        },
    )
}
