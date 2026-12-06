package com.habitrpg.android.emberkeep.models

import com.habitrpg.shared.emberkeep.models.Avatar

interface Assignable {
    val id: String?
    val avatar: Avatar?
    val identifiableName: String
}
