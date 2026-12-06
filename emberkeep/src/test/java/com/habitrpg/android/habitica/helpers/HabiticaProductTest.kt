package com.habitrpg.android.emberkeep.helpers

import com.habitrpg.android.emberkeep.R
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.WordSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldNotContainAnyOf
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

class emberkeepProductTest :
    WordSpec({
        "forSku" should {
            "find every product by its sku" {
                emberkeepProduct.entries.forEach {
                    emberkeepProduct.forSku(it.sku) shouldBe it
                }
            }

            "return null for unknown skus" {
                emberkeepProduct.forSku("com.habitrpg.android.emberkeep.iap.1000gems").shouldBeNull()
                emberkeepProduct.forSku("").shouldBeNull()
            }
        }

        "skus" should {
            "be unique" {
                emberkeepProduct.entries.map { it.sku }.toSet().size shouldBe emberkeepProduct.entries.size
            }
        }

        "getSubscriptionDuration" should {
            "return months for renewing and non renewing subscriptions" {
                emberkeepProduct.allSubscriptionTypes.map { it.getSubscriptionDuration() } shouldContainExactly listOf(1, 3, 6, 12)
                emberkeepProduct.allSubscriptionNoRenewTypes.map { it.getSubscriptionDuration() } shouldContainExactly listOf(1, 3, 6, 12)
            }

            "return 0 for non subscription products" {
                emberkeepProduct.allGemTypes.forEach { it.getSubscriptionDuration() shouldBe 0 }
                emberkeepProduct.JUBILANT_GRYPHATRICE.getSubscriptionDuration() shouldBe 0
            }
        }

        "getSubCode" should {
            "map renewing subscriptions to server plan keys" {
                emberkeepProduct.allSubscriptionTypes.map { it.getSubCode() } shouldContainExactly
                    listOf("basic_earned", "basic_3mo", "basic_6mo", "basic_12mo")
            }

            "be empty for everything else" {
                emberkeepProduct.allSubscriptionNoRenewTypes.forEach { it.getSubCode() shouldBe "" }
                emberkeepProduct.allGemTypes.forEach { it.getSubCode() shouldBe "" }
            }
        }

        "getGemAmount" should {
            "return the regular gem amounts" {
                emberkeepProduct.allGemTypes.map { it.getGemAmount(false) } shouldContainExactly listOf(4, 21, 42, 84)
            }

            "return the increased amounts during a gem sale" {
                emberkeepProduct.allGemTypes.map { it.getGemAmount(true) } shouldContainExactly listOf(5, 30, 60, 125)
            }

            "return 0 for non gem products" {
                emberkeepProduct.SUBSCRIPTION_1_MONTH.getGemAmount(false) shouldBe 0
                emberkeepProduct.SUBSCRIPTION_1_MONTH.getGemAmount(true) shouldBe 0
                emberkeepProduct.JUBILANT_GRYPHATRICE.getGemAmount(false) shouldBe 0
            }
        }

        "product groups" should {
            "not overlap" {
                emberkeepProduct.allSubscriptionTypes shouldNotContainAnyOf emberkeepProduct.allSubscriptionNoRenewTypes
                emberkeepProduct.allSubscriptionTypes shouldNotContainAnyOf emberkeepProduct.allGemTypes
            }
        }

        "recurranceStringRes" should {
            "map renewing subscriptions to their duration label" {
                emberkeepProduct.SUBSCRIPTION_1_MONTH.recurranceStringRes shouldBe R.string.one_month
                emberkeepProduct.SUBSCRIPTION_3_MONTH.recurranceStringRes shouldBe R.string.three_months
                emberkeepProduct.SUBSCRIPTION_6_MONTH.recurranceStringRes shouldBe R.string.six_months
                emberkeepProduct.SUBSCRIPTION_12_MONTH.recurranceStringRes shouldBe R.string.twelve_months
            }

            "throw for non subscription products" {
                shouldThrow<IllegalArgumentException> { emberkeepProduct.PURCHASE_21_GEMS.recurranceStringRes }
            }
        }
    })
