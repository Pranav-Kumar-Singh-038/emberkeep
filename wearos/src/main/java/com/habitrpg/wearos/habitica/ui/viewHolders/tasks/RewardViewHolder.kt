package com.habitrpg.wearos.emberkeep.ui.viewHolders.tasks

import android.view.View
import com.habitrpg.android.emberkeep.databinding.RowRewardBinding
import com.habitrpg.wearos.emberkeep.ui.views.TaskTextView

class RewardViewHolder(
    itemView: View,
) : TaskViewHolder(itemView) {
    private val binding = RowRewardBinding.bind(itemView)
    override val titleView: TaskTextView
        get() = binding.title
}
