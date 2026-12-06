package com.habitrpg.android.emberkeep.ui.adapter.tasks

import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.habitrpg.android.emberkeep.ui.viewHolders.tasks.TodoViewHolder
import com.habitrpg.android.emberkeep.ui.viewmodels.TasksViewModel

class TodosRecyclerViewAdapter(
    layoutResource: Int,
    viewModel: TasksViewModel,
) : RealmBaseTasksRecyclerViewAdapter(layoutResource, viewModel) {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): RecyclerView.ViewHolder =
        if (viewType == 0) {
            TodoViewHolder(
                getContentView(parent),
                { task, direction -> taskScoreEvents?.invoke(task, direction) },
                { task, item -> checklistItemScoreEvents?.invoke(task, item) },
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
