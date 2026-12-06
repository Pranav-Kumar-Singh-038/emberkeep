package com.habitrpg.common.emberkeep.extensions

import com.habitrpg.common.emberkeep.R
import com.habitrpg.shared.emberkeep.models.tasks.HabitResetOption

val HabitResetOption.nameRes: Int
    get() =
        when (this) {
            HabitResetOption.DAILY -> R.string.daily
            HabitResetOption.WEEKLY -> R.string.weekly
            HabitResetOption.MONTHLY -> R.string.monthly
        }
