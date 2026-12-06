package com.habitrpg.android.emberkeep.ui.adapter.calendar

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.recyclerview.widget.RecyclerView
import com.habitrpg.android.emberkeep.R
import com.habitrpg.android.emberkeep.databinding.CalendarDayItemBinding
import com.habitrpg.android.emberkeep.models.tasks.Task
import com.habitrpg.common.emberkeep.extensions.getThemeColor
import com.habitrpg.shared.emberkeep.models.tasks.Frequency
import java.time.LocalDate

data class CalendarDay(
    val date: LocalDate,
    val tasks: List<Task>,
    val isCurrentMonth: Boolean,
)

class CalendarDayAdapter : RecyclerView.Adapter<CalendarDayAdapter.DayViewHolder>() {
    var days: List<CalendarDay> = emptyList()
        private set
    var selectedDate: LocalDate? = null
        private set
    var onDayClick: ((LocalDate) -> Unit)? = null

    fun submit(
        days: List<CalendarDay>,
        selectedDate: LocalDate?,
    ) {
        this.days = days
        this.selectedDate = selectedDate
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): DayViewHolder =
        DayViewHolder(
            CalendarDayItemBinding.inflate(LayoutInflater.from(parent.context), parent, false),
        )

    override fun getItemCount(): Int = days.size

    override fun onBindViewHolder(
        holder: DayViewHolder,
        position: Int,
    ) {
        holder.bind(days[position], selectedDate, onDayClick)
    }

    class DayViewHolder(
        private val binding: CalendarDayItemBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(
            day: CalendarDay,
            selectedDate: LocalDate?,
            onDayClick: ((LocalDate) -> Unit)?,
        ) {
            val context = binding.root.context
            val density = binding.root.resources.displayMetrics.density
            val isSelected = day.date == selectedDate
            val isToday = day.date == LocalDate.now()
            val accent = ContextCompat.getColor(context, R.color.brand_500)

            binding.root.setOnClickListener { onDayClick?.invoke(day.date) }
            binding.dayNumber.text = day.date.dayOfMonth.toString()
            binding.dayNumber.alpha = if (day.isCurrentMonth) 1f else 0.4f
            binding.dayNumber.setTextColor(
                if (isSelected || isToday) {
                    accent
                } else {
                    context.getThemeColor(R.attr.textColorPrimary)
                },
            )

            val background =
                GradientDrawable().apply {
                    cornerRadius = 6 * density
                    if (isSelected) {
                        setColor(ColorUtils.setAlphaComponent(accent, 30))
                        setStroke((1.5f * density).toInt(), accent)
                    } else {
                        setColor(Color.TRANSPARENT)
                    }
                }
            binding.root.setBackground(background)

            binding.eventContainer.removeAllViews()
            val visibleTasks = day.tasks.take(3)
            for (task in visibleTasks) {
                val bar =
                    View(context).apply {
                        layoutParams =
                            LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                (4 * density).toInt(),
                            ).apply {
                                topMargin = (2 * density).toInt()
                            }
                        setBackground(
                            GradientDrawable().apply {
                                cornerRadius = 2 * density
                                setColor(CalendarColors.colorFor(context, task.frequency))
                            },
                        )
                    }
                binding.eventContainer.addView(bar)
            }

            if (day.tasks.size > visibleTasks.size) {
                binding.eventOverflow.visibility = View.VISIBLE
                binding.eventOverflow.text = "+${day.tasks.size - visibleTasks.size}"
            } else {
                binding.eventOverflow.visibility = View.GONE
            }
        }
    }
}

object CalendarColors {
    fun colorFor(
        context: android.content.Context,
        frequency: Frequency?,
    ): Int =
        ContextCompat.getColor(
            context,
            when (frequency) {
                Frequency.DAILY -> R.color.yellow_100
                Frequency.WEEKLY -> R.color.green_100
                Frequency.MONTHLY -> R.color.orange_100
                Frequency.YEARLY -> R.color.red_100
                null -> R.color.gray_400
            },
        )
}
