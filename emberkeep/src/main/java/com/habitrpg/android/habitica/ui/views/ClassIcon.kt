package com.habitrpg.android.emberkeep.ui.views

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap

@Composable
fun ClassIcon(
    className: String?,
    hasClass: Boolean,
    modifier: Modifier = Modifier,
) {
    if (hasClass) {
        val icon =
            when (className) {
                "warrior" -> emberkeepIconsHelper.imageOfWarriorLightBg().asImageBitmap()
                "wizard" -> emberkeepIconsHelper.imageOfMageLightBg().asImageBitmap()
                "healer" -> emberkeepIconsHelper.imageOfHealerLightBg().asImageBitmap()
                "rogue" -> emberkeepIconsHelper.imageOfRogueLightBg().asImageBitmap()
                else -> null
            }
        if (icon != null) {
            Image(bitmap = icon, "", modifier = modifier)
        }
    }
}
