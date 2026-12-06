package com.habitrpg.android.emberkeep.data.local

import com.habitrpg.android.emberkeep.models.Achievement
import com.habitrpg.android.emberkeep.models.QuestAchievement
import com.habitrpg.android.emberkeep.models.Skill
import com.habitrpg.android.emberkeep.models.TeamPlan
import com.habitrpg.android.emberkeep.models.TutorialStep
import com.habitrpg.android.emberkeep.models.social.ChatMessage
import com.habitrpg.android.emberkeep.models.social.Group
import com.habitrpg.android.emberkeep.models.user.Stats
import com.habitrpg.android.emberkeep.models.user.User
import com.habitrpg.android.emberkeep.models.user.UserQuestStatus
import kotlinx.coroutines.flow.Flow

interface UserLocalRepository : BaseLocalRepository {
    suspend fun getTutorialSteps(): Flow<List<TutorialStep>>

    fun getUser(userID: String): Flow<User?>

    fun saveUser(
        user: User,
        overrideExisting: Boolean = true,
    )

    fun saveMessages(messages: List<ChatMessage>)

    fun getSkills(user: User): Flow<List<Skill>>

    fun getSpecialItems(user: User): Flow<List<Skill>>

    fun getAchievements(): Flow<List<Achievement>>

    fun getQuestAchievements(userID: String): Flow<List<QuestAchievement>>

    fun getUserQuestStatus(userID: String): Flow<UserQuestStatus>

    fun getTeamPlans(userID: String): Flow<List<TeamPlan>>

    fun getTeamPlan(teamID: String): Flow<Group?>

    fun updateStats(
        userID: String,
        stats: Stats,
    )

    fun updateDayStartTime(
        currentUserID: String,
        dayStartTime: Int,
    ): User?
}
