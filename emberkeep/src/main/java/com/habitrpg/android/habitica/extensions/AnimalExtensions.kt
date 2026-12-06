package com.habitrpg.android.emberkeep.extensions

import android.content.Context
import com.habitrpg.android.emberkeep.R
import com.habitrpg.android.emberkeep.models.inventory.Animal

fun Animal.getTranslatedType(c: Context?): String? = getTranslatedAnimalType(c, type)

fun getTranslatedAnimalType(
    c: Context?,
    type: String?,
): String? {
    if (c == null) {
        return type
    }

    return when (type) {
        "drop" -> {
            c.getString(R.string.standard)
        }

        "quest" -> {
            c.getString(R.string.quest)
        }

        "wacky" -> {
            c.getString(R.string.wacky)
        }

        "special" -> {
            c.getString(R.string.special)
        }

        "premium" -> {
            c.getString(R.string.magic_potion)
        }

        else -> {
            type
        }
    }
}
