package com.habitrpg.android.emberkeep.models

import io.realm.RealmObject
import io.realm.annotations.PrimaryKey

open class FAQArticle :
    RealmObject(),
    BaseObject {
    @PrimaryKey
    var position: Int? = null

    var question: String? = null
    var answer: String? = null
}
