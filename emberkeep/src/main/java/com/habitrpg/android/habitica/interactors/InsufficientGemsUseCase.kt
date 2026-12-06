package com.habitrpg.android.emberkeep.interactors

import android.app.Activity
import com.habitrpg.android.emberkeep.helpers.emberkeepProduct
import com.habitrpg.android.emberkeep.helpers.PurchaseHandler
import com.habitrpg.android.emberkeep.ui.activities.MainActivity
import javax.inject.Inject

class InsufficientGemsUseCase
    @Inject
    constructor(
        private val purchaseHandler: PurchaseHandler,
    ) : UseCase<InsufficientGemsUseCase.RequestValues, Unit>() {
        override suspend fun run(requestValues: RequestValues) {
            val activity = requestValues.activity as? MainActivity ?: return
            val gemSku =
                if (requestValues.gemPrice > 4) {
                    emberkeepProduct.PURCHASE_21_GEMS
                } else {
                    emberkeepProduct.PURCHASE_4_GEMS
                }
            val sku = purchaseHandler.loadInAppProduct(gemSku) ?: return
            purchaseHandler.purchase(activity, sku)
        }

        class RequestValues(
            val gemPrice: Int,
            val activity: Activity,
        ) : UseCase.RequestValues
    }
