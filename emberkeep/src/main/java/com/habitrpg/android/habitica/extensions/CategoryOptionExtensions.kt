package com.habitrpg.android.emberkeep.extensions

import com.habitrpg.android.emberkeep.models.social.CategoryOption
import com.habitrpg.android.emberkeep.models.social.Challenge
import com.habitrpg.android.emberkeep.models.social.Group

fun CategoryOption.toFilterGroup(): Group =
    Group().apply {
        id = key
        name =
            label
                .split('_')
                .joinToString(" ") { word ->
                    word.replaceFirstChar { it.uppercaseChar() }
                }
    }

fun List<CategoryOption>.toFilterGroups(): List<Group> = map { it.toFilterGroup() }

fun List<Challenge>.filterByCategorySlugs(activeGroupIds: Set<String>): List<Challenge> =
    this.filter { challenge ->
        challenge.categories.any { category ->
            activeGroupIds.contains(category.slug)
        }
    }
