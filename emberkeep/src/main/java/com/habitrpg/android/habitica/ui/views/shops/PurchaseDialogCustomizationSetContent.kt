package com.habitrpg.android.emberkeep.ui.views.shops

import android.content.Context
import android.widget.TextView
import com.google.android.flexbox.FlexboxLayout
import com.habitrpg.android.emberkeep.R
import com.habitrpg.android.emberkeep.databinding.DialogPurchaseCustomizationsetBinding
import com.habitrpg.android.emberkeep.models.shops.ShopItem
import com.habitrpg.common.emberkeep.extensions.dpToPx
import com.habitrpg.common.emberkeep.extensions.layoutInflater
import com.habitrpg.common.emberkeep.extensions.loadImage
import com.habitrpg.common.emberkeep.views.PixelArtView

class PurchaseDialogCustomizationSetContent(
    context: Context,
) : PurchaseDialogContent(context) {
    val binding = DialogPurchaseCustomizationsetBinding.inflate(context.layoutInflater, this)
    override val imageView: PixelArtView
        get() = PixelArtView(context)
    override val titleTextView: TextView
        get() = binding.titleTextView

    override fun setItem(item: ShopItem) {
        titleTextView.text = item.text
        binding.imageViewWrapper.removeAllViews()
        item.setImageNames.forEach {
            val imageView = PixelArtView(context)
            imageView.setBackgroundResource(R.drawable.layout_rounded_bg_window)
            imageView.loadImage(it)
            imageView.layoutParams =
                FlexboxLayout.LayoutParams(76.dpToPx(context), 76.dpToPx(context))
            binding.imageViewWrapper.addView(imageView)
        }
        if (item.key == "facialHair") {
            binding.notesTextView.text = context.getString(R.string.facial_hair_notes)
        } else {
            binding.notesTextView.text = item.notes
        }
    }
}
