package com.habitrpg.android.emberkeep.ui.views.dialogs

import android.content.Context
import com.habitrpg.android.emberkeep.databinding.DialogOpenMysteryitemBinding
import com.habitrpg.common.emberkeep.extensions.dpToPx
import com.habitrpg.common.emberkeep.extensions.layoutInflater

class OpenedMysteryitemDialog(
    context: Context,
) : emberkeepAlertDialog(context) {
    val binding = DialogOpenMysteryitemBinding.inflate(context.layoutInflater)

    init {
        setAdditionalContentView(binding.root)
        dialogWidth = 302.dpToPx(context)
    }
}
