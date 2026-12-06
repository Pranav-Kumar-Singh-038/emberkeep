package com.habitrpg.android.emberkeep.helpers

import com.habitrpg.common.emberkeep.helpers.MarkdownParser.preprocessImageMarkdown
import com.habitrpg.common.emberkeep.helpers.MarkdownParser.preprocessMarkdownLinks
import com.habitrpg.common.emberkeep.helpers.MarkdownParser.processMarkdown
import io.kotest.core.spec.style.WordSpec
import io.kotest.matchers.shouldBe

class MarkdownProcessingTest :
    WordSpec({
        "processMarkdown" should {
            "replace image and link markdown correctly" {
                val input =
                    "[emberkeep Wiki](https://emberkeep.fandom.com/wiki/emberkeep_Wiki)" +
                        "![img](https://emberkeep-assets.s3.amazonaws.com/mobileApp/images/gold.png\"emberkeep Gold\")"
                val output = processMarkdown(input)
                output shouldBe
                    "[emberkeep Wiki](https://emberkeep.fandom.com/wiki/emberkeep_Wiki)" +
                    "![img](https://emberkeep-assets.s3.amazonaws.com/mobileApp/images/gold.png \"emberkeep Gold\")"
            }
        }

        "preprocessImageMarkdown" should {
            "add space before title in png image" {
                val input = "![img](https://emberkeep-assets.s3.amazonaws.com/mobileApp/images/gold.png\"emberkeep Gold\")"
                val output = preprocessImageMarkdown(input)
                output shouldBe "![img](https://emberkeep-assets.s3.amazonaws.com/mobileApp/images/gold.png \"emberkeep Gold\")"
            }

            "not modify non-image markdown" {
                val input = "[emberkeep Wiki](https://emberkeep.fandom.com/wiki/emberkeep_Wiki)"
                val output = preprocessImageMarkdown(input)
                output shouldBe "[emberkeep Wiki](https://emberkeep.fandom.com/wiki/emberkeep_Wiki)"
            }
        }

        "preprocessMarkdownLinks" should {
            "sanitize link url" {
                val input = "[emberkeep Wiki](https://ember keep.fandom.com/wiki/emberkeep_Wiki)"
                val output = preprocessMarkdownLinks(input)
                output shouldBe "[emberkeep Wiki](https://emberkeep.fandom.com/wiki/emberkeep_Wiki)"
            }

            "not modify non-link markdown" {
                val input = "![img](https://emberkeep-assets.s3.amazonaws.com/mobileApp/images/gold.png\"emberkeep Gold\")"
                val output = preprocessMarkdownLinks(input)
                output shouldBe "![img](https://emberkeep-assets.s3.amazonaws.com/mobileApp/images/gold.png\"emberkeep Gold\")"
            }
        }
    })
