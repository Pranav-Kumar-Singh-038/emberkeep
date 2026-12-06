package com.habitrpg.android.emberkeep.models.auth

import com.google.gson.annotations.SerializedName
import com.habitrpg.android.emberkeep.models.BaseObject
import com.habitrpg.shared.emberkeep.models.AvatarLocalAuthentication
import io.realm.RealmObject
import io.realm.annotations.RealmClass

@RealmClass(embedded = true)
open class LocalAuthentication :
    RealmObject(),
    BaseObject,
    AvatarLocalAuthentication {
    override var username: String? = null
    var email: String? = null

    @SerializedName("has_password")
    var hasPassword: Boolean? = false
}
