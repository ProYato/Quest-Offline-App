package com.offlinequest.app.system.usage

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import com.offlinequest.app.core.permissions.PermissionHelper
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

data class InstalledAppInfo(
    val packageName: String,
    val appName: String,
    val icon: Drawable?
)

data class AppUsageItem(
    val packageName: String,
    val appName: String,
    val durationMillis: Long,
    val icon: Drawable? = null
) {
    val durationMinutes: Int get() = (durationMillis / 60_000L).toInt()
}

data class DailyScreenTimePoint(
    val date: LocalDate,
    val totalMillis: Long
)

data class UsageAnalyticsSummary(
    val permissionGranted: Boolean = false,
    val todayTotalMillis: Long = 0L,
    val baselineDailyMillis: Long = 0L,
    val baselineDeltaPercent: Int = 0, // negative = improvement (e.g. -28)
    val dailyPoints: List<DailyScreenTimePoint> = emptyList(),
    val topAppsToday: List<AppUsageItem> = emptyList()
)

@Singleton
class UsageStatsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val usageStatsManager: UsageStatsManager?
        get() = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager

    private val ignoredPackages by lazy {
        setOf(
            context.packageName,
            "com.android.systemui",
            "com.google.android.apps.nexuslauncher",
            "com.android.launcher",
            "com.android.launcher3",
            "com.sec.android.app.launcher"
        )
    }

    suspend fun getInstalledLaunchableApps(): List<InstalledAppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        resolveInfos
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == context.packageName) return@mapNotNull null
                val label = info.loadLabel(pm)?.toString() ?: pkg
                val icon = runCatching { info.loadIcon(pm) }.getOrNull()
                InstalledAppInfo(pkg, label, icon)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.appName.lowercase() }
    }

    suspend fun getAnalyticsSummary(days: Int = 7): UsageAnalyticsSummary = withContext(Dispatchers.IO) {
        if (!PermissionHelper.hasUsageStatsPermission(context)) {
            return@withContext UsageAnalyticsSummary(permissionGranted = false)
        }
        val usm = usageStatsManager ?: return@withContext UsageAnalyticsSummary(permissionGranted = false)
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)

        val points = mutableListOf<DailyScreenTimePoint>()
        var todayMap: Map<String, Long> = emptyMap()

        for (offset in (days - 1) downTo 0) {
            val date = today.minusDays(offset.toLong())
            val startMillis = date.atStartOfDay(zone).toInstant().toEpochMilli()
            val endMillis = if (offset == 0) {
                System.currentTimeMillis()
            } else {
                date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
            }
            val perApp = queryForegroundDurations(usm, startMillis, endMillis)
            val total = perApp.values.sum()
            points.add(DailyScreenTimePoint(date, total))
            if (offset == 0) {
                todayMap = perApp
            }
        }

        val todayTotal = points.lastOrNull()?.totalMillis ?: 0L
        val pastDays = points.dropLast(1).filter { it.totalMillis > 0L }
        val baseline = if (pastDays.isNotEmpty()) {
            pastDays.sumOf { it.totalMillis } / pastDays.size
        } else {
            todayTotal
        }
        val deltaPercent = if (baseline > 0L) {
            (((todayTotal - baseline).toDouble() / baseline.toDouble()) * 100.0).toInt()
        } else 0

        val pm = context.packageManager
        val topApps = todayMap.entries
            .filter { it.value >= 10_000L } // at least 10s
            .sortedByDescending { it.value }
            .take(12)
            .map { (pkg, dur) ->
                val appName = runCatching {
                    val ai = pm.getApplicationInfo(pkg, 0)
                    pm.getApplicationLabel(ai).toString()
                }.getOrDefault(pkg.substringAfterLast('.'))
                val icon = runCatching { pm.getApplicationIcon(pkg) }.getOrNull()
                AppUsageItem(pkg, appName, dur, icon)
            }

        UsageAnalyticsSummary(
            permissionGranted = true,
            todayTotalMillis = todayTotal,
            baselineDailyMillis = baseline,
            baselineDeltaPercent = deltaPercent,
            dailyPoints = points,
            topAppsToday = topApps
        )
    }

    suspend fun getPackageUsageTodayMillis(packageName: String): Long = withContext(Dispatchers.IO) {
        if (!PermissionHelper.hasUsageStatsPermission(context)) return@withContext 0L
        val usm = usageStatsManager ?: return@withContext 0L
        val start = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val end = System.currentTimeMillis()
        queryForegroundDurations(usm, start, end)[packageName] ?: 0L
    }

    private fun queryForegroundDurations(
        usm: UsageStatsManager,
        startMillis: Long,
        endMillis: Long
    ): Map<String, Long> {
        val events = usm.queryEvents(startMillis, endMillis) ?: return emptyMap()
        val event = UsageEvents.Event()
        val activeStart = mutableMapOf<String, Long>()
        val totals = mutableMapOf<String, Long>()

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            val pkg = event.packageName ?: continue
            if (pkg in ignoredPackages) continue

            when (event.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> {
                    activeStart[pkg] = event.timeStamp
                }
                UsageEvents.Event.ACTIVITY_PAUSED,
                UsageEvents.Event.ACTIVITY_STOPPED -> {
                    val start = activeStart.remove(pkg)
                    if (start != null && event.timeStamp > start) {
                        val dur = (event.timeStamp - start).coerceAtMost(8 * 3_600_000L)
                        totals[pkg] = (totals[pkg] ?: 0L) + dur
                    }
                }
            }
        }
        // Close any currently open session up to endMillis
        val now = minOf(endMillis, Instant.now().toEpochMilli())
        activeStart.forEach { (pkg, start) ->
            if (now > start) {
                val dur = (now - start).coerceAtMost(2 * 3_600_000L)
                totals[pkg] = (totals[pkg] ?: 0L) + dur
            }
        }
        return totals
    }
}
