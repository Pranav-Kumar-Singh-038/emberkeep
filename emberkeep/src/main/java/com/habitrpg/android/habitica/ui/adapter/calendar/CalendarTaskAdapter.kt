package com.habitrpg.android.emberkeep.ui.adapter.calendar

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.habitrpg.android.emberkeep.R
import com.habitrpg.android.emberkeep.databinding.CalendarTaskItemBinding
import com.habitrpg.android.emberkeep.models.tasks.Task
import com.habitrpg.shared.emberkeep.models.tasks.Frequency

class CalendarTaskAdapter : RecyclerView.Adapter<CalendarTaskAdapter.TaskViewHolder>() {
    var tasks: List<Task> = emptyList()
        private set

    fun submit(tasks: List<Task>) {
        this.tasks = tasks
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): TaskViewHolder =
        TaskViewHolder(
            CalendarTaskItemBinding.inflate(LayoutInflater.from(parent.context), parent, false),
        )

    override fun getItemCount(): Int = tasks.size

    override fun onBindViewHolder(
        holder: TaskViewHolder,
        position: Int,
    ) {
        holder.bind(tasks[position])
    }

    class TaskViewHolder(
        private val binding: CalendarTaskItemBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(task: Task) {
            val context = binding.root.context
            binding.taskTitle.text = task.text
            binding.taskFrequency.text = context.getString(frequencyLabel(task.frequency))
            val density = binding.root.resources.displayMetrics.density
            binding.colorStrip.setBackground(
                GradientDrawable().apply {
                    cornerRadius = 2 * density
                    setColor(CalendarColors.colorFor(context, task.frequency))
                },
            )
        }

        private fun frequencyLabel(frequency: Frequency?): Int =
            when (frequency) {
                Frequency.DAILY -> R.string.daily
                Frequency.WEEKLY -> R.string.weekly
                Frequency.MONTHLY -> R.string.monthly
                Frequency.YEARLY -> R.string.yearly
                null -> R.string.daily
            }
    }
}
