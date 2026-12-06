package com.habitrpg.android.emberkeep.ui.views.promo

import androidx.recyclerview.widget.RecyclerView
import com.habitrpg.android.emberkeep.models.promotions.emberkeepPromotion

class PromoMenuViewHolder(
    val promoView: PromoMenuView,
) : RecyclerView.ViewHolder(promoView) {
    fun bind(promo: emberkeepPromotion) {
        promo.configurePromoMenuView(promoView)
    }
}
