package com.habitrpg.android.emberkeep.ui.fragments.social.challenges

import com.habitrpg.android.emberkeep.models.social.Group

data class ChallengeFilterOptions(
    var showByGroups: List<Group>,
    var showOwned: Boolean = false,
    var notOwned: Boolean = false,
    var showParticipating: Boolean = false,
    var notParticipating: Boolean = false,
)
