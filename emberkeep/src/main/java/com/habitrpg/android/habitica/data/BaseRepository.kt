package com.habitrpg.android.emberkeep.data

import com.habitrpg.android.emberkeep.models.BaseObject
import com.habitrpg.common.emberkeep.helpers.Clearable

interface BaseRepository : Clearable {
    fun refreshLocalData()

    val isClosed: Boolean

    fun close()

    fun <T : BaseObject> getUnmanagedCopy(obj: T): T

    fun <T : BaseObject> getUnmanagedCopy(list: List<T>): List<T>
}
