package com.habitrpg.android.emberkeep.models.promotions

import com.habitrpg.android.emberkeep.BuildConfig
import io.kotest.core.spec.style.WordSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import java.util.Date
import kotlin.time.Duration.Companion.days

class emberkeepPromotionTest :
    WordSpec({
        val now = Date().time
        val past = Date(now - 2.days.inWholeMilliseconds)
        val future = Date(now + 2.days.inWholeMilliseconds)

        "getemberkeepPromotionFromKey" should {
            "map the seasonal gem sales" {
                getemberkeepPromotionFromKey("spring_extra_gems", null, null).shouldBeInstanceOf<SpringExtraGemsemberkeepPromotion>()
                getemberkeepPromotionFromKey("summer_extra_gems", null, null).shouldBeInstanceOf<SummerExtraGemsemberkeepPromotion>()
                getemberkeepPromotionFromKey("winter_extra_gems", null, null).shouldBeInstanceOf<WinterExtraGemsemberkeepPromotion>()
                getemberkeepPromotionFromKey("flash_extra_gems", null, null).shouldBeInstanceOf<FlashExtraGemsemberkeepPromotion>()
            }

            "map legacy fall promo keys" {
                listOf("fall_extra_gems", "fall2020", "testFall2020").forEach {
                    getemberkeepPromotionFromKey(it, null, null).shouldBeInstanceOf<FallExtraGemsemberkeepPromotion>()
                }
                listOf("spooky_extra_gems", "fall2020SecondPromo", "spooky2020").forEach {
                    getemberkeepPromotionFromKey(it, null, null).shouldBeInstanceOf<SpookyExtraGemsemberkeepPromotion>()
                }
            }

            "map gift one get one" {
                getemberkeepPromotionFromKey("g1g1", null, null).shouldBeInstanceOf<GiftOneGetOneemberkeepPromotion>()
            }

            "map the survey" {
                getemberkeepPromotionFromKey("survey2021", null, null).shouldBeInstanceOf<Survey2021Promotion>()
            }

            "return null for unknown keys" {
                getemberkeepPromotionFromKey("birthday10", null, null).shouldBeNull()
                getemberkeepPromotionFromKey("", null, null).shouldBeNull()
            }

            "use the given dates" {
                val promo = getemberkeepPromotionFromKey("spring_extra_gems", past, future).shouldNotBeNull()
                promo.startDate shouldBe past
                promo.endDate shouldBe future
            }

            "have an identifier matching the canonical key" {
                listOf("spring_extra_gems", "summer_extra_gems", "fall_extra_gems", "spooky_extra_gems", "winter_extra_gems", "flash_extra_gems", "g1g1", "survey2021")
                    .forEach { key -> getemberkeepPromotionFromKey(key, null, null)?.identifier shouldBe key }
            }
        }

        "promoType" should {
            "be a gem amount promo for gem sales" {
                getemberkeepPromotionFromKey("spring_extra_gems", null, null)?.promoType shouldBe PromoType.GEMS_AMOUNT
            }

            "be a subscription promo for gift one get one" {
                getemberkeepPromotionFromKey("g1g1", null, null)?.promoType shouldBe PromoType.SUBSCRIPTION
            }

            "be a survey promo for surveys" {
                getemberkeepPromotionFromKey("survey2021", null, null)?.promoType shouldBe PromoType.SURVEY
            }
        }

        "isActive" should {
            "be true while the promo is running" {
                SpringExtraGemsemberkeepPromotion(past, future).isActive shouldBe true
            }

            "be false before the promo started" {
                SpringExtraGemsemberkeepPromotion(future, Date(future.time + 1.days.inWholeMilliseconds)).isActive shouldBe false
            }

            "be false after the promo ended in release builds".config(enabled = !BuildConfig.DEBUG && BuildConfig.TESTING_LEVEL != "staff") {
                SpringExtraGemsemberkeepPromotion(Date(past.time - 1.days.inWholeMilliseconds), past).isActive shouldBe false
            }

            "stay active after the end date for debug and staff builds".config(enabled = BuildConfig.DEBUG || BuildConfig.TESTING_LEVEL == "staff") {
                SpringExtraGemsemberkeepPromotion(Date(past.time - 1.days.inWholeMilliseconds), past).isActive shouldBe true
            }
        }
    })
