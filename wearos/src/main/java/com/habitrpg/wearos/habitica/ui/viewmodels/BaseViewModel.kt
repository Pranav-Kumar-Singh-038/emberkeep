package com.habitrpg.wearos.emberkeep.ui.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habitrpg.wearos.emberkeep.data.repositories.TaskRepository
import com.habitrpg.wearos.emberkeep.data.repositories.UserRepository
import com.habitrpg.wearos.emberkeep.managers.AppStateManager
import com.habitrpg.wearos.emberkeep.models.DisplayedError
import com.habitrpg.wearos.emberkeep.util.ErrorPresenter
import com.habitrpg.wearos.emberkeep.util.ExceptionHandlerBuilder
import kotlinx.coroutines.launch

open class BaseViewModel(
    val userRepository: UserRepository,
    val taskRepository: TaskRepository,
    val exceptionBuilder: ExceptionHandlerBuilder,
    val appStateManager: AppStateManager,
) : ViewModel(),
    ErrorPresenter {
    override val errorValues = MutableLiveData<DisplayedError>()

    fun retrieveFullUserData() {
        viewModelScope.launch(exceptionBuilder.userFacing(this)) {
            appStateManager.startLoading()
            val user = userRepository.retrieveUser(true)
            taskRepository.retrieveTasks(user?.tasksOrder, true)
            appStateManager.endLoading()
        }
    }
}
