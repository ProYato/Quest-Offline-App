package com.offlinequest.app.system.scheduler

import com.offlinequest.app.core.database.RestrictionProfile
import com.offlinequest.app.core.database.ScheduleEntity
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class ScheduleEvaluatorTest {

    @Test
    fun daytimeSchedule_isActiveOnlyInsideWindow() {
        val schedule = ScheduleEntity(
            name = "Morning Focus",
            startHour = 7,
            startMinute = 0,
            endHour = 9,
            endMinute = 0,
            daysOfWeekMask = 0b0011111, // Mon–Fri
            restrictionProfile = RestrictionProfile.STANDARD,
            isEnabled = true
        )
        // Monday 8:00 AM -> Active
        assertTrue(ScheduleEvaluator.isScheduleActiveAt(schedule, LocalDateTime.of(2026, 12, 7, 8, 0)))
        // Monday 9:01 AM -> Inactive
        assertFalse(ScheduleEvaluator.isScheduleActiveAt(schedule, LocalDateTime.of(2026, 12, 7, 9, 1)))
        // Saturday 8:00 AM -> Inactive (weekend)
        assertFalse(ScheduleEvaluator.isScheduleActiveAt(schedule, LocalDateTime.of(2026, 12, 12, 8, 0)))
    }

    @Test
    fun overnightSchedule_isActiveAcrossMidnight() {
        val schedule = ScheduleEntity(
            name = "Night Detox",
            startHour = 22,
            startMinute = 0,
            endHour = 7,
            endMinute = 0,
            daysOfWeekMask = 0b1111111, // Every day
            restrictionProfile = RestrictionProfile.STRICT,
            isEnabled = true
        )
        assertTrue(schedule.isOvernight)
        // 11:30 PM -> Active
        assertTrue(ScheduleEvaluator.isScheduleActiveAt(schedule, LocalDateTime.of(2026, 12, 7, 23, 30)))
        // 6:30 AM next morning -> Active
        assertTrue(ScheduleEvaluator.isScheduleActiveAt(schedule, LocalDateTime.of(2026, 12, 8, 6, 30)))
        // 2:00 PM -> Inactive
        assertFalse(ScheduleEvaluator.isScheduleActiveAt(schedule, LocalDateTime.of(2026, 12, 8, 14, 0)))
    }
}
