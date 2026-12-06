package com.habitrpg.android.emberkeep.models.user

import com.habitrpg.android.emberkeep.models.BaseObject
import io.realm.RealmObject

open class Permissions :
    RealmObject(),
    BaseObject {
    var userSupport: Boolean = false
    var fullAccess: Boolean = false

    var moderator: Boolean = false
}
