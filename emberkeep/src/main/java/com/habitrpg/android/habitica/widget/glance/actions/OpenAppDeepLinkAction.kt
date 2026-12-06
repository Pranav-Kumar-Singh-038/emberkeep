package com.habitrpg.android.emberkeep.widget.glance.actions

import android.content.Intent
import android.net.Uri
import androidx.glance.action.Action
import androidx.glance.appwidget.action.actionStartActivity
import com.habitrpg.android.emberkeep.ui.activities.MainActivity

fun openAppAction(deepLink: String? = null): Action {
    val intent = Intent(Intent.ACTION_VIEW)
    intent.setClassName("com.habitrpg.android.emberkeep", MainActivity::class.java.name)
    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    if (!deepLink.isNullOrEmpty()) {
        intent.data = Uri.parse(deepLink)
    }
    return actionStartActivity(intent)
}
