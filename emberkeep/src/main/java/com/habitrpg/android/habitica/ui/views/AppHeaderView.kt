package com.habitrpg.android.emberkeep.ui.views

import android.content.res.Resources
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitrpg.android.emberkeep.R
import com.habitrpg.android.emberkeep.helpers.AppConfigManager
import com.habitrpg.android.emberkeep.models.TeamPlan
import com.habitrpg.android.emberkeep.models.members.Member
import com.habitrpg.android.emberkeep.models.user.Stats
import com.habitrpg.android.emberkeep.models.user.User
import com.habitrpg.shared.emberkeep.models.Avatar

fun getTranslatedClassName(
    resources: Resources,
    className: String?,
): String =
    when (className) {
        Stats.HEALER -> resources.getString(R.string.healer)
        Stats.ROGUE -> resources.getString(R.string.rogue)
        Stats.WARRIOR -> resources.getString(R.string.warrior)
        Stats.MAGE -> resources.getString(R.string.mage)
        else -> resources.getString(R.string.warrior)
    }

fun getTranslatedClassNamePlural(
    resources: Resources,
    className: String?,
): String =
    when (className) {
        Stats.HEALER -> resources.getString(R.string.healers)
        Stats.ROGUE -> resources.getString(R.string.rogues)
        Stats.WARRIOR -> resources.getString(R.string.warriors)
        Stats.MAGE -> resources.getString(R.string.mages)
        else -> resources.getString(R.string.warriors)
    }

/**
 * Minimal header for Emberkeep. Avatars, health, mana, classes, equipment and currencies
 * are intentionally not part of the app anymore.
 */
@Composable
fun AppHeaderView(
    user: Avatar?,
    modifier: Modifier = Modifier,
    isMyProfile: Boolean = false,
    teamPlan: TeamPlan? = null,
    teamPlanMembers: List<Member>? = null,
    onAvatarClicked: (() -> Unit)? = null,
    onMemberRowClicked: () -> Unit,
    onClassSelectionClicked: () -> Unit,
    configManager: AppConfigManager? = null,
    useWindowInsets: Boolean = true,
) {
    Column(modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            text = (user as? User)?.profile?.name?.takeIf { it.isNotBlank() }
                ?: "Emberkeep",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
