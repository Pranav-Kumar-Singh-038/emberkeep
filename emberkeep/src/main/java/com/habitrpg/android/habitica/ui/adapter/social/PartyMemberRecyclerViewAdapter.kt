package com.habitrpg.android.emberkeep.ui.adapter.social

import android.view.ViewGroup
import com.habitrpg.android.emberkeep.R
import com.habitrpg.android.emberkeep.models.members.Member
import com.habitrpg.android.emberkeep.ui.adapter.BaseRecyclerViewAdapter
import com.habitrpg.android.emberkeep.ui.viewHolders.GroupMemberViewHolder
import com.habitrpg.common.emberkeep.extensions.inflate

class PartyMemberRecyclerViewAdapter : BaseRecyclerViewAdapter<Member, GroupMemberViewHolder>() {
    var leaderID: String? = null

    var onUserClicked: ((String) -> Unit)? = null

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): GroupMemberViewHolder = GroupMemberViewHolder(parent.inflate(R.layout.party_member))

    override fun onBindViewHolder(
        holder: GroupMemberViewHolder,
        position: Int,
    ) {
        holder.bind(data[position], leaderID, null)
        holder.onClickEvent = {
            onUserClicked?.invoke(data[position].id)
        }
    }
}
