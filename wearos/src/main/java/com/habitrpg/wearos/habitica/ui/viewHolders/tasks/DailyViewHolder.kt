package com.habitrpg.wearos.emberkeep.ui.viewHolders.tasks

import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import com.habitrpg.android.emberkeep.databinding.RowDailyBinding
import com.habitrpg.wearos.emberkeep.ui.views.TaskTextView

class DailyViewHolder(
    itemView: View,
) : CheckedTaskViewHolder(itemView) {
    private val binding = RowDailyBinding.bind(itemView)
    override val titleView: TaskTextView
        get() = binding.title
    override val checkbox: ImageView
        get() = binding.checkbox
    override val checkboxWrapper: ViewGroup
        get() = binding.checkboxWrapper
}
