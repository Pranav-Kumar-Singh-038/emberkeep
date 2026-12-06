package com.habitrpg.android.emberkeep.ui.views.shops

import android.content.Context
import android.widget.TextView
import com.habitrpg.android.emberkeep.databinding.DialogPurchaseGemsBinding
import com.habitrpg.android.emberkeep.extensions.asDrawable
import com.habitrpg.android.emberkeep.models.shops.ShopItem
import com.habitrpg.android.emberkeep.ui.views.emberkeepIconsHelper
import com.habitrpg.common.emberkeep.extensions.layoutInflater
import com.habitrpg.common.emberkeep.views.PixelArtView

internal class PurchaseDialogGemsContent(
    context: Context,
) : PurchaseDialogContent(context) {
    internal val binding = DialogPurchaseGemsBinding.inflate(context.layoutInflater, this)
    override val imageView: PixelArtView
        get() = binding.imageView
    override val titleTextView: TextView
        get() = binding.titleTextView

    init {
        binding.stepperView.iconDrawable =
            emberkeepIconsHelper.imageOfGem().asDrawable(context.resources)
    }

    override fun setItem(item: ShopItem) {
        super.setItem(item)
        binding.notesTextView.text = item.notes
    }
}
