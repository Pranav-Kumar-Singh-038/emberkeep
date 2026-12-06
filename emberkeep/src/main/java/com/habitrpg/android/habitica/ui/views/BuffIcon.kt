package com.habitrpg.android.emberkeep.ui.views

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap

@Composable
fun BuffIcon(
    buffed: Boolean?,
    modifier: Modifier = Modifier,
) {
    if (buffed == true) {
        Image(emberkeepIconsHelper.imageOfBuffIcon().asImageBitmap(), null, modifier = modifier)
    }
}
