package com.offlinequest.app.system.blocker

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.offlinequest.app.MainActivity
import com.offlinequest.app.R
import com.offlinequest.app.core.database.FocusSessionDao
import com.offlinequest.app.core.datastore.UserPreferencesRepository
import com.offlinequest.app.system.audio.AmbientSoundPlayer
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class FocusTimerService : Service() {

    @Inject lateinit var focusStateHolder: FocusStateHolder
    @Inject lateinit var focusSessionDao: FocusSessionDao
    @Inject lateinit var prefsRepo: UserPreferencesRepository
    @Inject lateinit var ambientSoundPlayer: AmbientSoundPlayer

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var timerJob: Job? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                ambientSoundPlayer.stop()
                focusStateHolder.stopSessionEarly()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                createChannel()
                startForeground(NOTIF_ID, buildNotification("Focus Mode Active", "Stay offline with Leafy"))
                startTicker()
            }
        }
        return START_STICKY
    }

    private fun startTicker() {
        timerJob?.cancel()
        timerJob = serviceScope.launch {
            while (isActive) {
                delay(1000L)
                val state = focusStateHolder.state.value
                if (!state.isActive) break

                val completed = focusStateHolder.tickOneSecond()
                val updated = focusStateHolder.state.value
                val mins = updated.remainingSeconds / 60
                val secs = updated.remainingSeconds % 60
                val text = String.format("%02d:%02d remaining • %s", mins, secs, updated.activityName)

                val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.notify(NOTIF_ID, buildNotification("Focus Time", text))

                if (completed) {
                    ambientSoundPlayer.stop()
                    prefsRepo.addRewards(updated.xpReward, updated.coinsReward)
                    val sessions = focusSessionDao.getAllOnce()
                    sessions.firstOrNull { it.id == updated.sessionId }?.let { session ->
                        focusSessionDao.update(
                            session.copy(
                                completed = true,
                                endedAtMillis = System.currentTimeMillis(),
                                xpEarned = updated.xpReward,
                                coinsEarned = updated.coinsReward
                            )
                        )
                    }
                    nm.notify(
                        COMPLETE_NOTIF_ID,
                        buildNotification("Well Done! +${updated.xpReward} XP", "You completed your ${updated.activityName} session!")
                    )
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                    break
                }
            }
        }
    }

    private fun createChannel() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Focus Timer",
            NotificationManager.IMPORTANCE_LOW
        )
        nm.createNotificationChannel(channel)
    }

    private fun buildNotification(title: String, body: String): Notification {
        val tapIntent = Intent(this, MainActivity::class.java)
        val pending = PendingIntent.getActivity(
            this, 0, tapIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(pending)
            .setOngoing(true)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        timerJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.offlinequest.action.START_FOCUS"
        const val ACTION_STOP = "com.offlinequest.action.STOP_FOCUS"
        private const val CHANNEL_ID = "offline_quest_focus_channel"
        private const val NOTIF_ID = 1001
        private const val COMPLETE_NOTIF_ID = 1002
    }
}
