package com.habitrpg.android.emberkeep.extensions

import com.habitrpg.android.emberkeep.R
import com.habitrpg.android.emberkeep.ui.views.dialogs.emberkeepAlertDialog

fun emberkeepAlertDialog.addOkButton(
    isPrimary: Boolean = true,
    listener: ((emberkeepAlertDialog, Int) -> Unit)? = null,
) {
    this.addButton(R.string.ok, isPrimary, false, true, listener)
}

fun emberkeepAlertDialog.addCloseButton(
    isPrimary: Boolean = false,
    listener: ((emberkeepAlertDialog, Int) -> Unit)? = null,
) {
    this.addButton(R.string.close, isPrimary, false, true, listener)
}

fun emberkeepAlertDialog.addCancelButton(
    isPrimary: Boolean = false,
    listener: ((emberkeepAlertDialog, Int) -> Unit)? = null,
) {
    this.addButton(R.string.cancel, isPrimary, false, true, listener)
}
