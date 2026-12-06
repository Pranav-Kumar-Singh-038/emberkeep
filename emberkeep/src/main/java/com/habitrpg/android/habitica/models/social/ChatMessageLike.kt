package com.habitrpg.android.emberkeep.models.social

import com.habitrpg.android.emberkeep.models.BaseObject
import io.realm.RealmObject
import io.realm.annotations.RealmClass

@RealmClass(embedded = true)
open class ChatMessageLike(
    var id: String = "",
) : RealmObject(),
    BaseObject
