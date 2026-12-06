package com.habitrpg.android.emberkeep.data.local

import com.habitrpg.android.emberkeep.models.BaseMainObject
import com.habitrpg.android.emberkeep.models.BaseObject
import com.habitrpg.android.emberkeep.models.user.User

interface BaseLocalRepository {
    val isClosed: Boolean

    fun close()

    fun <T : BaseMainObject> modify(
        obj: T,
        transaction: (T) -> Unit,
    )

    fun <T : BaseObject> getLiveObject(obj: T): T?

    fun <T : BaseObject> getUnmanagedCopy(managedObject: T): T

    fun <T : BaseObject> getUnmanagedCopy(list: List<T>): List<T>

    fun <T : BaseObject> save(objects: List<T>)

    fun <T : BaseObject> save(obj: T)

    fun <T : BaseMainObject> delete(obj: T)

    fun getLiveUser(id: String): User?

    fun refreshLocalData()
}
