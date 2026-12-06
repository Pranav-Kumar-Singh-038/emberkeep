package com.habitrpg.android.emberkeep.widget

import androidx.glance.appwidget.GlanceAppWidget
import com.habitrpg.android.emberkeep.widget.glance.widgets.TodoTaskListGlanceWidget

class TodoListWidgetProvider : HydratingGlanceReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TodoTaskListGlanceWidget()
}
