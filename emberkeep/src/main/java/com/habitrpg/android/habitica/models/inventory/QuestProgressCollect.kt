package com.habitrpg.android.emberkeep.models.inventory

import com.habitrpg.android.emberkeep.models.BaseObject
import io.realm.RealmObject
import io.realm.annotations.RealmClass

@RealmClass(embedded = true)
open class QuestProgressCollect :
    RealmObject(),
    BaseObject {
    var key: String? = null
    var count = 0
}
