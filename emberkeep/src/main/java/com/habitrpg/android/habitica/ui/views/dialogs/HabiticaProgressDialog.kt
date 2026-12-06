package com.habitrpg.android.emberkeep.ui.views.dialogs

import android.content.Context
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.habitrpg.common.emberkeep.extensions.dpToPx
import com.habitrpg.common.emberkeep.theme.emberkeepTheme
import com.habitrpg.common.emberkeep.views.emberkeepCircularProgressView

class emberkeepProgressDialog(
    context: Context,
) : emberkeepAlertDialog(context) {
    companion object {
        fun show(
            context: FragmentActivity,
            titleID: Int,
        ): emberkeepProgressDialog = show(context, context.getString(titleID))

        fun show(
            context: FragmentActivity,
            title: String?,
            dialogWidth: Int = 300,
        ): emberkeepProgressDialog {
            val dialog = emberkeepProgressDialog(context)
            val composeView = ComposeView(context)
            dialog.setAdditionalContentView(composeView)
            composeView.setContent {
                emberkeepTheme {
                    emberkeepCircularProgressView(Modifier.size(60.dp))
                }
            }
            dialog.window?.let {
                dialog.additionalContentView?.setViewTreeSavedStateRegistryOwner(context)
                it.decorView.setViewTreeSavedStateRegistryOwner(context)
                dialog.additionalContentView?.setViewTreeLifecycleOwner(context)
                it.decorView.setViewTreeLifecycleOwner(context)
            }
            dialog.dialogWidth = dialogWidth.dpToPx(context)
            dialog.setTitle(title)
            dialog.enqueue()
            return dialog
        }
    }
}
