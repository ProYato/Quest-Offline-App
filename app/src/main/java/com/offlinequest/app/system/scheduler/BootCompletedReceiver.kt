package com.offlinequest.app.system.scheduler

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.offlinequest.app.core.database.RoutineTaskDao
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootCompletedReceiver : BroadcastReceiver() {

    @Inject lateinit var routineTaskDao: RoutineTaskDao
    @Inject lateinit var reminderScheduler: RoutineReminderScheduler

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                runCatching {
                    routineTaskDao.getAllOnce().forEach { task ->
                        if (task.isEnabled && task.notifyWithBot) {
                            reminderScheduler.scheduleRoutine(task)
                        }
                    }
                }
                pendingResult.finish()
            }
        }
    }
}
