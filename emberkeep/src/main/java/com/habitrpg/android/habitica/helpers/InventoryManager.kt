package com.habitrpg.android.emberkeep.helpers

import android.util.Log
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryProductDetailsParams.Product
import com.android.billingclient.api.queryProductDetails
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InventoryManager(
    private val billingClient: BillingClient,
    private val crashReporter: CrashReporter,
) {
    private suspend fun loadInventory(
        type: String,
        skus: List<emberkeepProduct>,
    ): List<ProductDetails>? {
        val params =
            QueryProductDetailsParams
                .newBuilder()
                .setProductList(
                    skus.map {
                        Product
                            .newBuilder()
                            .setProductId(it.sku)
                            .setProductType(type)
                            .build()
                    },
                ).build()
        val skuDetailsResult =
            withContext(Dispatchers.IO) {
                billingClient.queryProductDetails(params)
            }
        val responseCode = skuDetailsResult.billingResult.responseCode
        if (responseCode != BillingClient.BillingResponseCode.OK) {
            Log.e("PurchaseHandler", "Failed to load inventory: ${skuDetailsResult.billingResult.debugMessage}")
            if (responseCode !in transientErrorCodes) {
                crashReporter.recordException(
                    Throwable(
                        "Failed to load inventory ($responseCode): ${skuDetailsResult.billingResult.debugMessage}",
                    ),
                )
            }
            return null
        }
        return skuDetailsResult.productDetailsList
    }

    private suspend fun loadProducts(
        type: String,
        skus: List<emberkeepProduct>,
    ): List<ProductDetails> = loadInventory(type, skus) ?: emptyList()

    suspend fun loadGemProducts() = loadProducts(BillingClient.ProductType.INAPP, emberkeepProduct.allGemTypes)

    suspend fun loadSubscriptionProducts() = loadProducts(BillingClient.ProductType.SUBS, emberkeepProduct.allSubscriptionTypes)

    suspend fun loadGiftSubscriptionProducts() = loadProducts(BillingClient.ProductType.INAPP, emberkeepProduct.allSubscriptionNoRenewTypes)

    suspend fun loadInAppProduct(identifier: emberkeepProduct) =
        loadProducts(BillingClient.ProductType.INAPP, listOf(identifier)).firstOrNull()

    companion object {
        private val transientErrorCodes =
            setOf(
                BillingClient.BillingResponseCode.NETWORK_ERROR,
                BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE,
                BillingClient.BillingResponseCode.SERVICE_DISCONNECTED,
                BillingClient.BillingResponseCode.BILLING_UNAVAILABLE,
            )
    }
}
