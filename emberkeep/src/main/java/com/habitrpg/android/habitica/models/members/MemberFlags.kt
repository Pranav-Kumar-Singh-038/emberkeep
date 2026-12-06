package com.habitrpg.android.emberkeep.models.members

import com.habitrpg.shared.emberkeep.models.AvatarFlags
import io.realm.RealmObject
import io.realm.annotations.RealmClass

@RealmClass(embedded = true)
open class MemberFlags :
    RealmObject(),
    AvatarFlags {
    var chatShadowMuted: Boolean = false
    var chatRevoked: Boolean = false
    override var classSelected: Boolean = false
}
