package com.habitrpg.android.emberkeep.ui.views.shops

import android.content.Context
import android.widget.TextView
import com.habitrpg.android.emberkeep.databinding.PurchaseDialogBackgroundBinding
import com.habitrpg.android.emberkeep.models.shops.ShopItem
import com.habitrpg.common.emberkeep.extensions.layoutInflater
import com.habitrpg.common.emberkeep.views.AvatarView
import com.habitrpg.common.emberkeep.views.PixelArtView
import com.habitrpg.shared.emberkeep.models.Avatar
import java.util.EnumMap

class PurchaseDialogBackgroundContent(
    context: Context,
) : PurchaseDialogContent(context) {
    val binding = PurchaseDialogBackgroundBinding.inflate(context.layoutInflater, this)
    override val imageView: PixelArtView
        get() = PixelArtView(context)
    override val titleTextView: TextView
        get() = binding.titleTextView

    override fun setItem(item: ShopItem) {
        binding.titleTextView.text = item.text
        binding.notesTextView.text = item.notes
    }

    fun setAvatarWithBackgroundPreview(
        avatar: Avatar,
        item: ShopItem,
    ) {
        val layerMap = EnumMap<AvatarView.LayerType, String>(AvatarView.LayerType::class.java)
        layerMap[AvatarView.LayerType.BACKGROUND] = item.imageName?.removePrefix("icon_")

        binding.avatarView.setAvatar(avatar, layerMap)
    }
}
