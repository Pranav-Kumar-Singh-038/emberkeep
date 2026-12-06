package com.habitrpg.android.emberkeep.ui

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import com.android.billingclient.api.ProductDetails
import com.habitrpg.android.emberkeep.R
import com.habitrpg.android.emberkeep.databinding.PurchaseGemViewBinding
import com.habitrpg.common.emberkeep.extensions.layoutInflater

class GemPurchaseOptionsView(
    context: Context,
    attrs: AttributeSet,
) : FrameLayout(context, attrs) {
    var binding: PurchaseGemViewBinding =
        PurchaseGemViewBinding.inflate(context.layoutInflater, this, true)
    var sku: ProductDetails? = null

    init {
        val a =
            context.theme.obtainStyledAttributes(
                attrs,
                R.styleable.GemPurchaseOptionsView,
                0,
                0,
            )

        binding.gemAmount.text = a.getText(R.styleable.GemPurchaseOptionsView_gemAmount)

        val iconRes = a.getDrawable(R.styleable.GemPurchaseOptionsView_gemDrawable)
        if (iconRes != null) {
            binding.gemImage.setImageDrawable(iconRes)
        }
        val decoDrawable = a.getDrawable(R.styleable.GemPurchaseOptionsView_decoDrawable)
        if (decoDrawable != null) {
            binding.decoImage.setImageDrawable(decoDrawable)
        }
    }

    fun setOnPurchaseClickListener(listener: OnClickListener) {
        binding.purchaseButton.setOnClickListener(listener)
    }

    fun setPurchaseButtonText(price: String) {
        binding.purchaseButton.text = price
    }
}
