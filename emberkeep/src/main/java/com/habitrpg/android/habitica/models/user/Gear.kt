package com.habitrpg.android.emberkeep.models.user

import com.habitrpg.android.emberkeep.models.BaseObject
import com.habitrpg.shared.emberkeep.models.AvatarGear
import io.realm.RealmList
import io.realm.RealmObject
import io.realm.annotations.RealmClass

@RealmClass(embedded = true)
open class Gear :
    RealmObject(),
    BaseObject,
    AvatarGear {
    var owned: RealmList<OwnedEquipment>? = RealmList()
    override var equipped: Outfit? = null
    override var costume: Outfit? = null
}
