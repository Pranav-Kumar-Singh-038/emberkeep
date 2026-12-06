package com.habitrpg.android.emberkeep.data.implementation

import com.habitrpg.android.emberkeep.data.ApiClient
import com.habitrpg.android.emberkeep.data.BaseRepository
import com.habitrpg.android.emberkeep.data.local.BaseLocalRepository
import com.habitrpg.android.emberkeep.models.BaseObject
import com.habitrpg.android.emberkeep.modules.AuthenticationHandler

abstract class BaseRepositoryImpl<T : BaseLocalRepository>(
    protected val localRepository: T,
    protected val apiClient: ApiClient,
    protected val authenticationHandler: AuthenticationHandler,
) : BaseRepository {
    val currentUserID: String
        get() = authenticationHandler.currentUserID ?: ""

    override fun close() {
        this.localRepository.close()
    }

    override fun refreshLocalData() {
        localRepository.refreshLocalData()
    }

    override fun clear() {
    }

    override fun <T : BaseObject> getUnmanagedCopy(list: List<T>): List<T> = localRepository.getUnmanagedCopy(list)

    override val isClosed: Boolean
        get() = localRepository.isClosed

    override fun <T : BaseObject> getUnmanagedCopy(obj: T): T = localRepository.getUnmanagedCopy(obj)
}
