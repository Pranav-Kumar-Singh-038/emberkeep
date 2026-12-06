package com.habitrpg.android.emberkeep.widget

import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import com.habitrpg.android.emberkeep.widget.glance.widgets.HabitButtonGlanceWidget

class HabitButtonWidgetProvider : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = HabitButtonGlanceWidget()
}
