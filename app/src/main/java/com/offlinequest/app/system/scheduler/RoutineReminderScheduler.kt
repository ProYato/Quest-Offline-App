package com.offlinequest.app.system.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.offlinequest.app.core.database.RoutineTaskEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoutineReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleRoutine(task: RoutineTaskEntity) {
        cancelRoutine(task.id)
        if (!task.isEnabled || !task.notifyWithBot) return

        val triggerMillis = computeNextTriggerMillis(task) ?: return
        val pendingIntent = buildPendingIntent(task)

        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else true

        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerMillis,
                pendingIntent
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerMillis,
                pendingIntent
            )
        }
    }

    fun cancelRoutine(taskId: Long) {
        val intent = Intent(context, ScheduleAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId.toInt() + REQUEST_CODE_OFFSET,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        pendingIntent?.let { alarmManager.cancel(it) }
    }

    private fun buildPendingIntent(task: RoutineTaskEntity): PendingIntent {
        val intent = Intent(context, ScheduleAlarmReceiver::class.java).apply {
            putExtra(EXTRA_ROUTINE_ID, task.id)
            putExtra(EXTRA_ROUTINE_TITLE, task.title)
            putExtra(EXTRA_ROUTINE_NOTE, task.note)
        }
        return PendingIntent.getBroadcast(
            context,
            task.id.toInt() + REQUEST_CODE_OFFSET,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val EXTRA_ROUTINE_ID = "extra_routine_id"
        const val EXTRA_ROUTINE_TITLE = "extra_routine_title"
        const val EXTRA_ROUTINE_NOTE = "extra_routine_note"
        private const val REQUEST_CODE_OFFSET = 5000

        fun computeNextTriggerMillis(
            task: RoutineTaskEntity,
            now: LocalDateTime = LocalDateTime.now()
        ): Long? {
            for (dayOffset in 0..7) {
                val candidateDate = now.toLocalDate().plusDays(dayOffset.toLong())
                if (!ScheduleEvaluator.isDayEnabled(task.daysOfWeekMask, candidateDate.dayOfWeek)) {
                    continue
                }
                val candidateDateTime = candidateDate.atTime(task.hour, task.minute)
                if (candidateDateTime.isAfter(now)) {
                    return candidateDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                }
            }
            return null
        }
    }
}
