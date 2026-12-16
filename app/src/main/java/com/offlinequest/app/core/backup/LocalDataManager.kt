package com.offlinequest.app.core.backup

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.offlinequest.app.core.database.AppBudgetDao
import com.offlinequest.app.core.database.FocusSessionDao
import com.offlinequest.app.core.database.HabitatDao
import com.offlinequest.app.core.database.PhotoProofDao
import com.offlinequest.app.core.database.QuestDao
import com.offlinequest.app.core.database.ScheduleDao
import com.offlinequest.app.core.datastore.UserPreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalDataManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val questDao: QuestDao,
    private val focusSessionDao: FocusSessionDao,
    private val scheduleDao: ScheduleDao,
    private val photoProofDao: PhotoProofDao,
    private val habitatDao: HabitatDao,
    private val appBudgetDao: AppBudgetDao,
    private val noteDao: com.offlinequest.app.core.database.NoteDao,
    private val routineTaskDao: com.offlinequest.app.core.database.RoutineTaskDao,
    private val prefsRepo: UserPreferencesRepository
) {
    suspend fun exportJsonBackup(): File = withContext(Dispatchers.IO) {
        val prefs = prefsRepo.preferencesFlow.first()
        val quests = questDao.getAllQuestsOnce()
        val sessions = focusSessionDao.getAllOnce()
        val schedules = scheduleDao.getAllOnce()
        val photos = photoProofDao.getAllOnce()

        val root = JSONObject().apply {
            put("app", "OfflineQuest")
            put("exportedAtMillis", System.currentTimeMillis())
            put("user", JSONObject().apply {
                put("userName", prefs.userName)
                put("dailyGoalHours", prefs.dailyGoalHours)
                put("selectedCompanion", prefs.selectedCompanion)
                put("totalXp", prefs.totalXp)
                put("leafCoins", prefs.leafCoins)
                put("currentStreak", prefs.currentStreak)
                put("bestStreak", prefs.bestStreak)
            })
            put("quests", JSONArray().apply {
                quests.forEach { q ->
                    put(JSONObject().apply {
                        put("id", q.id)
                        put("title", q.title)
                        put("category", q.category.name)
                        put("isCompleted", q.isCompleted)
                        put("xpReward", q.xpReward)
                    })
                }
            })
            put("focusSessions", JSONArray().apply {
                sessions.forEach { s ->
                    put(JSONObject().apply {
                        put("activity", s.activity)
                        put("durationMinutes", s.durationMinutes)
                        put("completed", s.completed)
                        put("xpEarned", s.xpEarned)
                        put("startedAtMillis", s.startedAtMillis)
                    })
                }
            })
            put("schedules", JSONArray().apply {
                schedules.forEach { sc ->
                    put(JSONObject().apply {
                        put("name", sc.name)
                        put("start", "${sc.startHour}:${sc.startMinute}")
                        put("end", "${sc.endHour}:${sc.endMinute}")
                        put("enabled", sc.isEnabled)
                    })
                }
            })
            put("photoProofCount", photos.size)
        }

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, "offline_quest_backup_${System.currentTimeMillis()}.json")
        file.writeText(root.toString(2))
        file
    }

    fun shareBackupFile(file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Export Offline Quest Data").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }

    suspend fun shareApk() = withContext(Dispatchers.IO) {
        val sourceApk = File(context.applicationInfo.sourceDir)
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val destApk = File(exportDir, "OfflineQuest.apk")
        sourceApk.copyTo(destApk, overwrite = true)

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", destApk)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.android.package-archive"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Offline Quest Android App")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Share Offline Quest APK").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }

    suspend fun deleteAllData() = withContext(Dispatchers.IO) {
        questDao.deleteAll()
        focusSessionDao.deleteAll()
        scheduleDao.deleteAll()
        photoProofDao.deleteAll()
        habitatDao.deleteAll()
        appBudgetDao.deleteAll()
        noteDao.deleteAll()
        routineTaskDao.deleteAll()
        File(context.filesDir, "quest_photos").deleteRecursively()
        prefsRepo.clearAll()
    }
}
