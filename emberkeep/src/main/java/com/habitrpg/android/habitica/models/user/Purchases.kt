package com.habitrpg.android.emberkeep.models.user

import com.habitrpg.android.emberkeep.models.BaseObject
import io.realm.RealmList
import io.realm.RealmObject
import io.realm.annotations.RealmClass

@RealmClass(embedded = true)
open class Purchases :
    RealmObject(),
    BaseObject {
    @JvmField
    var customizations: RealmList<OwnedCustomization>? = RealmList()
    var user: User? = null
    var plan: SubscriptionPlan? = null
}
