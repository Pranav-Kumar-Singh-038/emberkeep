package com.habitrpg.android.emberkeep.models.user

import com.habitrpg.android.emberkeep.models.BaseObject

interface OwnedObject : BaseObject {
    var userID: String?
    var key: String?
}
