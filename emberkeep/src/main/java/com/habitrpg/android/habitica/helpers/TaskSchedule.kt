package com.habitrpg.android.emberkeep.helpers

import com.habitrpg.android.emberkeep.models.tasks.Task
import com.habitrpg.shared.emberkeep.models.tasks.Frequency
import com.habitrpg.shared.emberkeep.models.tasks.TaskType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * Shared, side effect free calculation of when a repeating task is due.
 * Used both for the today view and for the calendar, so both stay in sync.
 */
object TaskSchedule {
    fun isDue(
        task: Task,
        date: LocalDate,
    ): Boolean {
        if (task.type != TaskType.DAILY) return false
        val frequency = task.frequency ?: return false
        val everyX = (task.everyX ?: 1).coerceAtLeast(1)
        val start =
            task.startDate
                ?.toInstant()
                ?.atZone(ZoneId.systemDefault())
                ?.toLocalDate()
                ?: return false
        if (date.isBefore(start)) return false

        return when (frequency) {
            Frequency.DAILY -> ChronoUnit.DAYS.between(start, date) % everyX == 0L
            Frequency.WEEKLY -> {
                if (ChronoUnit.DAYS.between(start, date) / 7 % everyX != 0L) return false
                matchesWeekday(date.dayOfWeek, task)
            }

            Frequency.MONTHLY -> {
                val months = (date.year - start.year) * 12 + (date.monthValue - start.monthValue)
                if (months % everyX != 0) return false
                val days = task.getDaysOfMonth()
                if (!days.isNullOrEmpty() && days.contains(date.dayOfMonth)) {
                    return true
                }
                val weeks = task.getWeeksOfMonth()
                if (!weeks.isNullOrEmpty()) {
                    val weekOfMonth = (date.dayOfMonth - 1) / 7
                    val isLastWeek = date.dayOfMonth + 7 > date.lengthOfMonth()
                    return (weeks.contains(weekOfMonth) || (weeks.contains(-1) && isLastWeek)) &&
                        matchesWeekday(date.dayOfWeek, task)
                }
                days.isNullOrEmpty() && date.dayOfMonth == start.dayOfMonth
            }

            Frequency.YEARLY ->
                (date.year - start.year) % everyX == 0 &&
                    date.monthValue == start.monthValue &&
                    date.dayOfMonth == start.dayOfMonth
        }
    }

    private fun matchesWeekday(
        day: DayOfWeek,
        task: Task,
    ): Boolean {
        val repeat = task.repeat ?: return false
        return when (day) {
            DayOfWeek.MONDAY -> repeat.m
            DayOfWeek.TUESDAY -> repeat.t
            DayOfWeek.WEDNESDAY -> repeat.w
            DayOfWeek.THURSDAY -> repeat.th
            DayOfWeek.FRIDAY -> repeat.f
            DayOfWeek.SATURDAY -> repeat.s
            DayOfWeek.SUNDAY -> repeat.su
        }
    }
}
