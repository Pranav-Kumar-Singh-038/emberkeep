package com.habitrpg.android.emberkeep.models.promotions

import android.content.Context
import android.graphics.drawable.Drawable
import com.habitrpg.android.emberkeep.BuildConfig
import com.habitrpg.android.emberkeep.databinding.FragmentGemPurchaseBinding
import com.habitrpg.android.emberkeep.databinding.FragmentSubscriptionBinding
import com.habitrpg.android.emberkeep.databinding.PurchaseGemViewBinding
import com.habitrpg.android.emberkeep.ui.fragments.PromoInfoFragment
import com.habitrpg.android.emberkeep.ui.views.promo.PromoMenuView
import java.util.Date

enum class PromoType {
    GEMS_AMOUNT,
    GEMS_PRICE,
    SUBSCRIPTION,
    SURVEY,
}

abstract class emberkeepPromotion {
    open val customMenuIcon: Int? = null
    val isActive: Boolean
        get() {
            val now = Date()
            if (BuildConfig.TESTING_LEVEL == "staff" || BuildConfig.DEBUG) {
                return startDate.before(now)
            }
            return startDate.before(now) && endDate.after(now)
        }
    abstract val identifier: String
    abstract val promoType: PromoType

    abstract val startDate: Date
    abstract val endDate: Date

    abstract fun pillBackgroundDrawable(context: Context): Drawable

    abstract fun screenBackgroundColor(context: Context): Int

    abstract fun backgroundColor(context: Context): Int

    abstract fun promoBackgroundDrawable(context: Context): Drawable

    abstract fun buttonDrawable(context: Context): Drawable

    abstract fun configurePromoMenuView(view: PromoMenuView)

    abstract fun menuOnNavigation(context: Context)

    abstract fun configurePurchaseBanner(binding: FragmentGemPurchaseBinding)

    abstract fun configurePurchaseBanner(binding: FragmentSubscriptionBinding)

    abstract fun configureGemView(
        binding: PurchaseGemViewBinding,
        regularAmount: Int,
    )

    abstract fun configureInfoFragment(fragment: PromoInfoFragment)
}

fun getemberkeepPromotionFromKey(
    key: String,
    startDate: Date?,
    endDate: Date?,
): emberkeepPromotion? =
    when (key) {
        "spring_extra_gems" -> {
            SpringExtraGemsemberkeepPromotion(
                startDate,
                endDate,
            )
        }

        "summer_extra_gems" -> {
            SummerExtraGemsemberkeepPromotion(
                startDate,
                endDate,
            )
        }

        "fall_extra_gems", "fall2020", "testFall2020" -> {
            FallExtraGemsemberkeepPromotion(
                startDate,
                endDate,
            )
        }

        "spooky_extra_gems", "fall2020SecondPromo", "spooky2020" -> {
            SpookyExtraGemsemberkeepPromotion(
                startDate,
                endDate,
            )
        }

        "winter_extra_gems" -> {
            WinterExtraGemsemberkeepPromotion(
                startDate,
                endDate,
            )
        }

        "flash_extra_gems" -> {
            FlashExtraGemsemberkeepPromotion(
                startDate,
                endDate,
            )
        }

        "g1g1" -> {
            GiftOneGetOneemberkeepPromotion(startDate, endDate)
        }

        "survey2021" -> {
            Survey2021Promotion()
        }

        else -> {
            null
        }
    }

interface emberkeepWebPromotion {
    var url: String?
}
