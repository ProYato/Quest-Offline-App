package com.offlinequest.app.system.scheduler

import com.offlinequest.app.core.database.ScheduleEntity
import java.time.DayOfWeek
import java.time.LocalDateTime

object ScheduleEvaluator {

    /**
     * Evaluates whether [schedule] is active at [dateTime], accurately handling
     * overnight schedules (e.g., 22:00 to 07:00 next day).
     */
    fun isScheduleActiveAt(schedule: ScheduleEntity, dateTime: LocalDateTime): Boolean {
        if (!schedule.isEnabled) return false
        val currentMinutes = dateTime.hour * 60 + dateTime.minute
        val startMinutes = schedule.startHour * 60 + schedule.startMinute
        val endMinutes = schedule.endHour * 60 + schedule.endMinute

        return if (!schedule.isOvernight) {
            isDayEnabled(schedule.daysOfWeekMask, dateTime.dayOfWeek) &&
                currentMinutes in startMinutes until endMinutes
        } else {
            // Overnight: either today >= start OR yesterday was enabled and today < end
            val activeEvening = isDayEnabled(schedule.daysOfWeekMask, dateTime.dayOfWeek) &&
                currentMinutes >= startMinutes
            val yesterday = dateTime.minusDays(1).dayOfWeek
            val activeMorning = isDayEnabled(schedule.daysOfWeekMask, yesterday) &&
                currentMinutes < endMinutes
            activeEvening || activeMorning
        }
    }

    fun isDayEnabled(mask: Int, dayOfWeek: DayOfWeek): Boolean {
        val bitIndex = dayOfWeek.value - 1 // Monday=0 .. Sunday=6
        return (mask and (1 shl bitIndex)) != 0
    }

    fun formatDaysSummary(mask: Int): String {
        if (mask == 0b1111111) return "Every day"
        if (mask == 0b0011111) return "Mon – Fri"
        if (mask == 0b1100000) return "Sat – Sun"
        val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val selected = labels.filterIndexed { index, _ -> (mask and (1 shl index)) != 0 }
        return if (selected.isEmpty()) "No days" else selected.joinToString(", ")
    }

    fun formatTimeRange(schedule: ScheduleEntity): String {
        return "${formatTime(schedule.startHour, schedule.startMinute)} – ${formatTime(schedule.endHour, schedule.endMinute)}"
    }

    fun formatTime(hour: Int, minute: Int): String {
        val amPm = if (hour < 12) "AM" else "PM"
        val h12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return String.format("%d:%02d %s", h12, minute, amPm)
    }
}
