package com.habitrpg.android.emberkeep.ui.views.insufficientCurrency

import android.content.Context
import android.os.Bundle
import com.habitrpg.android.emberkeep.R

class InsufficientSubscriberGemsDialog(
    context: Context,
) : InsufficientCurrencyDialog(context) {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        imageView.setImageResource(R.drawable.subscriber_gem_cap)
        textView.text = context.getString(R.string.insufficientSubscriberGems)
        addButton(R.string.take_me_back, true)
    }
}
