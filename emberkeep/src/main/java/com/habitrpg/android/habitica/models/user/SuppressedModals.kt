package com.habitrpg.android.emberkeep.models.user

import com.habitrpg.android.emberkeep.models.BaseObject
import io.realm.RealmObject
import io.realm.annotations.RealmClass

@RealmClass(embedded = true)
open class SuppressedModals :
    RealmObject(),
    BaseObject {
    var streak: Boolean? = null
    var raisePet: Boolean? = null
    var hatchPet: Boolean? = null
    var levelUp: Boolean? = null
}
