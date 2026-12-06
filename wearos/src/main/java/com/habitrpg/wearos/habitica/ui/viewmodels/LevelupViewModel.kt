package com.habitrpg.wearos.emberkeep.ui.viewmodels

import androidx.lifecycle.asLiveData
import com.habitrpg.wearos.emberkeep.data.repositories.TaskRepository
import com.habitrpg.wearos.emberkeep.data.repositories.UserRepository
import com.habitrpg.wearos.emberkeep.managers.AppStateManager
import com.habitrpg.wearos.emberkeep.util.ExceptionHandlerBuilder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class LevelupViewModel
    @Inject
    constructor(
        userRepository: UserRepository,
        taskRepository: TaskRepository,
        exceptionBuilder: ExceptionHandlerBuilder,
        appStateManager: AppStateManager,
    ) : BaseViewModel(userRepository, taskRepository, exceptionBuilder, appStateManager) {
        val level =
            userRepository
                .getUser()
                .map { it?.stats?.lvl }
                .asLiveData()
    }
