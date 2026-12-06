package com.habitrpg.android.emberkeep.models.responses

import com.habitrpg.android.emberkeep.models.tasks.Task
import com.habitrpg.android.emberkeep.models.user.User

class SkillResponse {
    var user: User? = null
    var task: Task? = null
    var expDiff = 0.0
    var hpDiff = 0.0
    var goldDiff = 0.0
    var damage = 0.0f
}
