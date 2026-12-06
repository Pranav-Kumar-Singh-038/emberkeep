package com.habitrpg.android.emberkeep.ui.fragments.tasks

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.habitrpg.android.emberkeep.R
import com.habitrpg.android.emberkeep.databinding.FragmentCalendarBinding
import com.habitrpg.android.emberkeep.helpers.TaskSchedule
import com.habitrpg.android.emberkeep.models.tasks.Task
import com.habitrpg.android.emberkeep.ui.adapter.calendar.CalendarDay
import com.habitrpg.android.emberkeep.ui.adapter.calendar.CalendarDayAdapter
import com.habitrpg.android.emberkeep.ui.adapter.calendar.CalendarTaskAdapter
import com.habitrpg.android.emberkeep.ui.fragments.BaseFragment
import com.habitrpg.android.emberkeep.ui.viewmodels.TasksViewModel
import com.habitrpg.common.emberkeep.extensions.getThemeColor
import com.habitrpg.shared.emberkeep.models.tasks.Frequency
import com.habitrpg.shared.emberkeep.models.tasks.TaskType
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale

@AndroidEntryPoint
class CalendarFragment : BaseFragment<FragmentCalendarBinding>() {
    override var binding: FragmentCalendarBinding? = null

    private val viewModel: TasksViewModel by viewModels({ requireParentFragment() })
    private val dayAdapter = CalendarDayAdapter()
    private val taskAdapter = CalendarTaskAdapter()

    private var dailies: List<Task> = emptyList()
    private var currentMonth: YearMonth = YearMonth.now()
    private var selectedDate: LocalDate = LocalDate.now()
    private var frequencyFilter: Frequency? = null
    private lateinit var firstDayOfWeek: DayOfWeek

    override fun createBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
    ): FragmentCalendarBinding = FragmentCalendarBinding.inflate(inflater, container, false)

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        firstDayOfWeek = WeekFields.of(Locale.getDefault()).firstDayOfWeek
        setupWeekdayHeader()
        setupCalendar()
        setupFilters()
        setupNavigation()
        setupDaySelection()
        observeTasks()
        render()
    }

    private fun setupWeekdayHeader() {
        val header = binding?.weekdayHeader ?: return
        header.removeAllViews()
        val context = header.context
        for (index in 0..6) {
            val dayOfWeek = DayOfWeek.of(((firstDayOfWeek.value - 1 + index) % 7) + 1)
            val label =
                TextView(context).apply {
                    layoutParams =
                        android.widget.LinearLayout
                            .LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
                    gravity = Gravity.CENTER
                    text = dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
                    textSize = 11f
                    setTextColor(context.getThemeColor(R.attr.textColorSecondary))
                }
            header.addView(label)
        }
    }

    private fun setupCalendar() {
        binding?.calendarRecyclerView?.apply {
            layoutManager = GridLayoutManager(requireContext(), 7)
            adapter = dayAdapter
            itemAnimator = null
            isNestedScrollingEnabled = false
        }
        binding?.dayTasksRecyclerView?.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = taskAdapter
            itemAnimator = null
        }
    }

    private fun setupDaySelection() {
        dayAdapter.onDayClick = { date ->
            if (YearMonth.from(date) != currentMonth) {
                currentMonth = YearMonth.from(date)
            }
            selectedDate = date
            render()
        }
    }

    private fun setupFilters() {
        val group = binding?.filterChipGroup ?: return
        group.setOnCheckedChangeListener { _, checkedId ->
            frequencyFilter =
                when (checkedId) {
                    R.id.filter_daily -> Frequency.DAILY
                    R.id.filter_weekly -> Frequency.WEEKLY
                    R.id.filter_monthly -> Frequency.MONTHLY
                    R.id.filter_yearly -> Frequency.YEARLY
                    else -> null
                }
            render()
        }
    }

    private fun setupNavigation() {
        binding?.previousMonth?.setOnClickListener { changeMonth(-1) }
        binding?.nextMonth?.setOnClickListener { changeMonth(1) }
        binding?.todayButton?.setOnClickListener {
            currentMonth = YearMonth.now()
            selectedDate = LocalDate.now()
            render()
        }
    }

    private fun changeMonth(offset: Long) {
        currentMonth = currentMonth.plusMonths(offset)
        selectedDate =
            if (currentMonth == YearMonth.now()) {
                LocalDate.now()
            } else {
                currentMonth.atDay(1)
            }
        render()
    }

    private fun observeTasks() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.taskRepository
                .getTasks(TaskType.DAILY, viewModel.userViewModel.userID, emptyArray())
                .collectLatest { tasks ->
                    dailies = tasks
                    render()
                }
        }
    }

    private fun render() {
        val currentBinding = binding ?: return
        val filteredDailies =
            dailies.filter { task ->
                frequencyFilter == null || task.frequency == frequencyFilter
            }
        val firstOfMonth = currentMonth.atDay(1)
        val leadingDays = (firstOfMonth.dayOfWeek.value - firstDayOfWeek.value + 7) % 7
        val gridStart = firstOfMonth.minusDays(leadingDays.toLong())

        val days =
            (0 until 42).map { index ->
                val date = gridStart.plusDays(index.toLong())
                CalendarDay(
                    date = date,
                    tasks = filteredDailies.filter { TaskSchedule.isDue(it, date) }.sortedBy { it.text },
                    isCurrentMonth = YearMonth.from(date) == currentMonth,
                )
            }

        dayAdapter.submit(days, selectedDate)
        currentBinding.monthTitle.text = formatMonth(currentMonth)

        val tasksForDay =
            filteredDailies
                .filter { TaskSchedule.isDue(it, selectedDate) }
                .sortedBy { it.text }
        taskAdapter.submit(tasksForDay)

        currentBinding.selectedDate.text =
            getString(
                R.string.calendar_tasks_on,
                selectedDate.format(
                    DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()),
                ),
            )
        currentBinding.dayTasksRecyclerView.visibility =
            if (tasksForDay.isEmpty()) View.GONE else View.VISIBLE
        currentBinding.emptyDay.visibility =
            if (tasksForDay.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun formatMonth(month: YearMonth): String =
        month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))

    companion object {
        fun newInstance(): CalendarFragment = CalendarFragment()
    }
}
