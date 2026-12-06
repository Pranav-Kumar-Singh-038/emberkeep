package com.habitrpg.wearos.emberkeep.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.asLiveData
import com.habitrpg.wearos.emberkeep.data.repositories.TaskRepository
import com.habitrpg.wearos.emberkeep.data.repositories.UserRepository
import com.habitrpg.wearos.emberkeep.managers.AppStateManager
import com.habitrpg.wearos.emberkeep.util.ExceptionHandlerBuilder
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HabitDirectionViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        userRepository: UserRepository,
        taskRepository: TaskRepository,
        exceptionBuilder: ExceptionHandlerBuilder,
        appStateManager: AppStateManager,
    ) : BaseViewModel(userRepository, taskRepository, exceptionBuilder, appStateManager) {
        val taskID = savedStateHandle.get<String>("task_id")
        val task = taskRepository.getTask(taskID).asLiveData()

        val user = userRepository.getUser().asLiveData()
    }
