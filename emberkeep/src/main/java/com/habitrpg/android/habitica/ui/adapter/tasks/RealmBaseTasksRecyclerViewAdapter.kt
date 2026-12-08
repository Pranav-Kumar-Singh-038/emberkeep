package com.habitrpg.android.emberkeep.ui.adapter.tasks

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.habitrpg.android.emberkeep.models.tasks.ChecklistItem
import com.habitrpg.android.emberkeep.models.tasks.Task
import com.habitrpg.android.emberkeep.models.user.User
import com.habitrpg.android.emberkeep.ui.adapter.BaseRecyclerViewAdapter
import com.habitrpg.android.emberkeep.ui.viewHolders.tasks.BaseTaskViewHolder
import com.habitrpg.android.emberkeep.ui.viewmodels.TasksViewModel
import com.habitrpg.shared.emberkeep.models.responses.TaskDirection
import io.realm.OrderedRealmCollection

abstract class RealmBaseTasksRecyclerViewAdapter(
    private val layoutResource: Int,
    val viewModel: TasksViewModel,
) : BaseRecyclerViewAdapter<Task, RecyclerView.ViewHolder>(),
    TaskRecyclerViewAdapter {
    private var unfilteredData: List<Task>? = null
    override var user: User? = null
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    override var taskDisplayMode: String = "standard"
        set(value) {
            if (field != value) {
                field = value
                notifyDataSetChanged()
            }
        }

    override var errorButtonEvents: ((String) -> Unit)? = null
    override var taskScoreEvents: ((Task, TaskDirection) -> Unit)? = null
    override var checklistItemScoreEvents: ((Task, ChecklistItem) -> Unit)? = null
    override var taskOpenEvents: ((Task, View) -> Unit)? = null
    override var brokenTaskEvents: ((Task) -> Unit)? = null

    override fun getItemId(index: Int): Long = index.toLong()

    override fun updateUnfilteredData(data: List<Task>?) {
        unfilteredData = data
        this.data = data ?: emptyList()
        filter()
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int,
    ) {
        val item = getItem(position)
        if (item != null && holder is BaseTaskViewHolder) {
            holder.userID = user?.id
            holder.isLocked = !viewModel.canScoreTask(item)
            holder.bind(item, position, taskDisplayMode, viewModel.ownerID.value)
            holder.errorButtonClicked = {
                errorButtonEvents?.invoke("")
            }
        }
    }

    internal fun getContentView(parent: ViewGroup): View = getContentView(parent, layoutResource)

    private fun getContentView(
        parent: ViewGroup,
        layoutResource: Int,
    ): View = LayoutInflater.from(parent.context).inflate(layoutResource, parent, false)

    final override fun filter() {
        val unfilteredData = this.unfilteredData ?: return

        if (unfilteredData is OrderedRealmCollection) {
            val query = viewModel.createQuery(unfilteredData)
            if (query != null) {
                data = query.findAll()
            }
        } else {
            data = unfilteredData
        }
    }
}
