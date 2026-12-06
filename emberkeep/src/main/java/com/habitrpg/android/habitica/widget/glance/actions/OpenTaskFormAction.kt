package com.habitrpg.android.emberkeep.widget.glance.actions

import android.content.Intent
import androidx.glance.action.Action
import androidx.glance.appwidget.action.actionStartActivity
import com.habitrpg.android.emberkeep.ui.activities.MainActivity

fun openTaskFormAction(taskType: String): Action {
    val intent = Intent(Intent.ACTION_VIEW)
    intent.setClassName("com.habitrpg.android.emberkeep", MainActivity::class.java.name)
    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    intent.putExtra(MainActivity.OPEN_TASK_FORM_TYPE, taskType)
    return actionStartActivity(intent)
}
