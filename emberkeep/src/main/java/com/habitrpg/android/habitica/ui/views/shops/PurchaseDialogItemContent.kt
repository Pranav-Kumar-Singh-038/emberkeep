package com.habitrpg.android.emberkeep.ui.views.shops

import android.content.Context
import android.widget.TextView
import com.habitrpg.android.emberkeep.databinding.DialogPurchaseContentItemBinding
import com.habitrpg.android.emberkeep.models.shops.ShopItem
import com.habitrpg.common.emberkeep.extensions.layoutInflater
import com.habitrpg.common.emberkeep.views.PixelArtView

class PurchaseDialogItemContent(
    context: Context,
) : PurchaseDialogContent(context) {
    private val binding = DialogPurchaseContentItemBinding.inflate(context.layoutInflater, this)
    override val imageView: PixelArtView
        get() = binding.imageView
    override val titleTextView: TextView
        get() = binding.titleTextView

    override fun setItem(item: ShopItem) {
        super.setItem(item)
        binding.notesTextView.text = item.notes
        binding.stepperView.iconDrawable = null
    }
}
