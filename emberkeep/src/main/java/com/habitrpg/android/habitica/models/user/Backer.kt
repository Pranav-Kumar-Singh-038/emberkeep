package com.habitrpg.android.emberkeep.models.user

import com.habitrpg.android.emberkeep.models.BaseObject
import io.realm.RealmObject
import io.realm.annotations.RealmClass

@RealmClass(embedded = true)
open class Backer :
    RealmObject(),
    BaseObject {
    var npc: String? = null
    var tier: Int? = null
}
