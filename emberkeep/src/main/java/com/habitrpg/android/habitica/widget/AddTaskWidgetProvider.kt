package com.habitrpg.android.emberkeep.widget

import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import com.habitrpg.android.emberkeep.widget.glance.widgets.AddTaskSingleGlanceWidget

class AddTaskWidgetProvider : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = AddTaskSingleGlanceWidget()
}
