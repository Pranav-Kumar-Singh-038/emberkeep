package com.habitrpg.wearos.emberkeep.ui.adapters

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.habitrpg.android.emberkeep.databinding.RowTodoBinding
import com.habitrpg.common.emberkeep.extensions.layoutInflater
import com.habitrpg.wearos.emberkeep.ui.viewHolders.tasks.ToDoViewHolder

class ToDoListAdapter : TaskListAdapter() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): RecyclerView.ViewHolder {
        return if (viewType == 1) {
            return ToDoViewHolder(RowTodoBinding.inflate(parent.context.layoutInflater, parent, false).root)
        } else {
            super.onCreateViewHolder(parent, viewType)
        }
    }
}
