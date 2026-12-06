package com.habitrpg.android.emberkeep.widget

import androidx.glance.appwidget.GlanceAppWidget
import com.habitrpg.android.emberkeep.widget.glance.widgets.AvatarStatsGlanceWidget

class AvatarStatsWidgetProvider : HydratingGlanceReceiver() {
    override val glanceAppWidget: GlanceAppWidget = AvatarStatsGlanceWidget()
}
