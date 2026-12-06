package com.habitrpg.android.emberkeep.helpers

import android.content.res.Resources
import com.habitrpg.android.emberkeep.models.tasks.Task

interface GroupPlanInfoProvider {
    fun assignedTextForTask(
        resources: Resources,
        assignedUsers: List<String>,
    ): String

    fun canScoreTask(task: Task): Boolean

    suspend fun canEditTask(task: Task): Boolean

    suspend fun canAddTasks(): Boolean
}
