package com.habitrpg.android.emberkeep.ui.adapter.tasks

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.habitrpg.android.emberkeep.ui.viewHolders.tasks.HabitViewHolder
import com.habitrpg.android.emberkeep.ui.viewmodels.TasksViewModel

class HabitsRecyclerViewAdapter(
    layoutResource: Int,
    viewModel: TasksViewModel,
) : RealmBaseTasksRecyclerViewAdapter(layoutResource, viewModel) {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): RecyclerView.ViewHolder =
        if (viewType == 0) {
            HabitViewHolder(
                getContentView(parent),
                { task, direction -> taskScoreEvents?.invoke(task, direction) },
                { task, view ->
                    taskOpenEvents?.invoke(task, view)
                },
                { task ->
                    brokenTaskEvents?.invoke(task)
                },
                viewModel,
            )
        } else {
            super.onCreateViewHolder(parent, viewType)
        }
}
