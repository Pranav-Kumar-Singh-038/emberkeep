package com.habitrpg.wearos.emberkeep.ui.viewmodels

import com.habitrpg.shared.emberkeep.models.tasks.Frequency
import com.habitrpg.shared.emberkeep.models.tasks.TaskType
import com.habitrpg.wearos.emberkeep.data.repositories.TaskRepository
import com.habitrpg.wearos.emberkeep.data.repositories.UserRepository
import com.habitrpg.wearos.emberkeep.managers.AppStateManager
import com.habitrpg.wearos.emberkeep.models.tasks.Task
import com.habitrpg.wearos.emberkeep.util.ExceptionHandlerBuilder
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TaskFormViewModel
    @Inject
    constructor(
        userRepository: UserRepository,
        taskRepository: TaskRepository,
        exceptionBuilder: ExceptionHandlerBuilder,
        appStateManager: AppStateManager,
    ) : BaseViewModel(userRepository, taskRepository, exceptionBuilder, appStateManager) {
        suspend fun saveTask(
            text: CharSequence?,
            taskType: TaskType?,
        ) {
            if (text?.isNotBlank() != true || taskType == null) {
                return
            }
            val task = Task()
            task.text = text.toString()
            task.type = taskType
            task.priority = 1.0f
            task.up = true
            task.everyX = 1
            task.frequency = Frequency.DAILY
            taskRepository.createTask(task)
        }
    }
