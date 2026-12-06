package com.habitrpg.wearos.emberkeep.models.user

import com.habitrpg.shared.emberkeep.models.AvatarFlags
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
class Flags : AvatarFlags {
    override var classSelected: Boolean = false
}
