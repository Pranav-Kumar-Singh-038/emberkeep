package com.habitrpg.android.emberkeep.interactors

import com.habitrpg.android.emberkeep.data.TaskRepository
import com.habitrpg.android.emberkeep.helpers.SoundManager
import com.habitrpg.android.emberkeep.models.tasks.Task
import com.habitrpg.android.emberkeep.models.user.User
import com.habitrpg.shared.emberkeep.models.responses.TaskScoringResult
import javax.inject.Inject

class BuyRewardUseCase
    @Inject
    constructor(
        private val taskRepository: TaskRepository,
        private val soundManager: SoundManager,
    ) : UseCase<BuyRewardUseCase.RequestValues, TaskScoringResult?>() {
        override suspend fun run(requestValues: RequestValues): TaskScoringResult? {
            val response =
                taskRepository.taskChecked(
                    requestValues.user,
                    requestValues.task,
                    false,
                    false,
                    requestValues.notifyFunc,
                )
            soundManager.loadAndPlayAudio(SoundManager.SOUND_REWARD)
            return response
        }

        class RequestValues(
            internal val user: User?,
            val task: Task,
            val notifyFunc: (TaskScoringResult) -> Unit,
        ) : UseCase.RequestValues
    }
