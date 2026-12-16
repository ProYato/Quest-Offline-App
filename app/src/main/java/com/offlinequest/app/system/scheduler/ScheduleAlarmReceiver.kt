package com.offlinequest.app.system.scheduler

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.offlinequest.app.MainActivity
import com.offlinequest.app.R
import com.offlinequest.app.core.database.RoutineTaskDao
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ScheduleAlarmReceiver : BroadcastReceiver() {

    @Inject lateinit var routineTaskDao: RoutineTaskDao
    @Inject lateinit var reminderScheduler: RoutineReminderScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val routineId = intent.getLongExtra(RoutineReminderScheduler.EXTRA_ROUTINE_ID, -1L)
        val title = intent.getStringExtra(RoutineReminderScheduler.EXTRA_ROUTINE_TITLE) ?: return
        val note = intent.getStringExtra(RoutineReminderScheduler.EXTRA_ROUTINE_NOTE).orEmpty()

        showLeafyBotNotification(context, routineId, title, note)

        if (routineId > 0) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                runCatching {
                    routineTaskDao.getById(routineId)?.let { task ->
                        reminderScheduler.scheduleRoutine(task)
                    }
                }
                pendingResult.finish()
            }
        }
    }

    private fun showLeafyBotNotification(
        context: Context,
        routineId: Long,
        title: String,
        note: String
    ) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Leafy Routine Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Scheduled reminders from Leafy for your daily routine and tasks"
        }
        nm.createNotificationChannel(channel)

        val tapIntent = Intent(context, MainActivity::class.java)
        val tapPending = PendingIntent.getActivity(
            context,
            routineId.toInt(),
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val body = if (note.isNotBlank()) {
            "🌿 Leafy: $note"
        } else {
            "🌿 Leafy says: Time for '$title'! Tap to check it off."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Routine Reminder: $title")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(tapPending)
            .build()

        nm.notify(2000 + routineId.toInt(), notification)
    }

    companion object {
        private const val CHANNEL_ID = "leafy_routine_reminders"
    }
}
