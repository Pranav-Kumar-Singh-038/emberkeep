package com.habitrpg.android.emberkeep.ui.views.dialogs

import android.content.Context
import com.habitrpg.android.emberkeep.extensions.addCloseButton
import com.habitrpg.android.emberkeep.models.inventory.QuestContent
import com.habitrpg.android.emberkeep.ui.views.shops.PurchaseDialogQuestContent

class DetailDialog(
    context: Context,
) : emberkeepAlertDialog(context) {
    var quest: QuestContent? = null
        set(value) {
            field = value
            if (value == null) return

            val contentView = PurchaseDialogQuestContent(context)
            contentView.setQuestContentItem(value)
            setAdditionalContentView(contentView)
        }

    init {
        addCloseButton()
    }
}
