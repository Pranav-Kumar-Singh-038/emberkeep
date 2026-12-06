package com.habitrpg.android.emberkeep.ui.views.insufficientCurrency

import android.content.Context
import android.os.Bundle
import com.habitrpg.android.emberkeep.R
import com.habitrpg.android.emberkeep.extensions.addCloseButton
import com.habitrpg.android.emberkeep.modules.navigator
import com.habitrpg.android.emberkeep.ui.views.emberkeepIconsHelper

class InsufficientHourglassesDialog(
    context: Context,
) : InsufficientCurrencyDialog(context) {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        imageView.setImageBitmap(emberkeepIconsHelper.imageOfHourglassShop())
        textView.setText(R.string.insufficientHourglasses)

        addButton(
            R.string.get_hourglasses,
            true,
        ) { _, _ ->
            context.navigator.navigate(R.id.subscriptionPurchaseFragment)
        }
        addCloseButton()
    }
}
