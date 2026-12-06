package com.habitrpg.android.emberkeep.models.inventory

import com.habitrpg.android.emberkeep.models.BaseObject
import io.realm.RealmObject
import io.realm.annotations.PrimaryKey

open class QuestMember :
    RealmObject(),
    BaseObject {
    @PrimaryKey
    var key: String? = null
    var isParticipating: Boolean? = null
}
