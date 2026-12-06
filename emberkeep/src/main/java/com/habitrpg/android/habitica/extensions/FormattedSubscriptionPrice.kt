package com.habitrpg.android.emberkeep.extensions

import com.android.billingclient.api.ProductDetails

val ProductDetails.formattedSubscriptionPrice: String?
    get() =
        subscriptionOfferDetails
            ?.firstOrNull()
            ?.pricingPhases
            ?.pricingPhaseList
            ?.firstOrNull()
            ?.formattedPrice
