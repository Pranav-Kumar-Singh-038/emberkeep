package com.habitrpg.android.emberkeep.widget.glance.theme

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.glance.GlanceTheme

@Composable
fun emberkeepWidgetTheme(content: @Composable () -> Unit) {
    val colors =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            GlanceTheme.colors
        } else {
            emberkeepWidgetColorScheme.colors
        }
    GlanceTheme(colors = colors, content = content)
}
