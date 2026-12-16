package com.offlinequest.app.system.blocker

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.offlinequest.app.core.database.AppBudgetDao
import com.offlinequest.app.core.database.BlockedWebsiteDao
import com.offlinequest.app.core.database.RestrictionProfile
import com.offlinequest.app.core.database.ScheduleDao
import com.offlinequest.app.core.datastore.UserPreferencesRepository
import com.offlinequest.app.system.scheduler.ScheduleEvaluator
import com.offlinequest.app.system.usage.UsageStatsRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject

@AndroidEntryPoint
class FocusAccessibilityService : AccessibilityService() {

    @Inject lateinit var focusStateHolder: FocusStateHolder
    @Inject lateinit var overlayManager: FocusOverlayManager
    @Inject lateinit var scheduleDao: ScheduleDao
    @Inject lateinit var appBudgetDao: AppBudgetDao
    @Inject lateinit var blockedWebsiteDao: BlockedWebsiteDao
    @Inject lateinit var prefsRepo: UserPreferencesRepository
    @Inject lateinit var usageStatsRepository: UsageStatsRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var lastContentCheckMillis = 0L

    private val whitelistedPrefixes = listOf(
        "com.android.dialer",
        "com.google.android.dialer",
        "com.android.messaging",
        "com.google.android.apps.messaging",
        "com.android.systemui"
    )

    private val launcherPrefixes = listOf(
        "com.android.launcher",
        "com.google.android.apps.nexuslauncher",
        "com.sec.android.app.launcher"
    )

    private val browserPackages = setOf(
        "com.android.chrome",
        "com.chrome.beta",
        "com.brave.browser",
        "com.microsoft.emmx",
        "org.mozilla.firefox",
        "com.sec.android.app.sbrowser",
        "com.opera.browser",
        "com.duckduckgo.mobile.android"
    )

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val type = event?.eventType ?: return
        if (type != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            type != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
        ) return

        val pkg = event.packageName?.toString() ?: return
        val cls = event.className?.toString().orEmpty()

        if (pkg == packageName) {
            if (cls.contains("MainActivity")) {
                overlayManager.dismiss()
            }
            return
        }

        if (launcherPrefixes.any { pkg.startsWith(it) }) {
            overlayManager.dismiss()
            return
        }

        if (whitelistedPrefixes.any { pkg.startsWith(it) } || pkg.contains("inputmethod")) {
            return
        }

        if (overlayManager.isOverlayShowing) return
        if (focusStateHolder.isPackageSnoozed(pkg)) return

        if (type == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {
            val now = System.currentTimeMillis()
            if (now - lastContentCheckMillis < 250L) return
            lastContentCheckMillis = now
            // Only inspect content changes for browsers (Website Blocker) or YouTube/Instagram (Shorts Blocker)
            if (pkg !in browserPackages && pkg != "com.google.android.youtube" && pkg != "com.instagram.android") {
                return
            }
        }

        val rootNode = runCatching { rootInActiveWindow }.getOrNull()

        serviceScope.launch {
            val activeFocus = focusStateHolder.state.value
            val now = LocalDateTime.now()
            val activeSchedules = scheduleDao.getEnabledSchedulesOnce()
                .filter { ScheduleEvaluator.isScheduleActiveAt(it, now) }
            val appLabel = resolveAppLabel(pkg)

            // 1. Check Active Focus Session
            if (activeFocus.isActive && !activeFocus.isPaused) {
                val blockedByFocus = pkg in activeFocus.restrictedPackages ||
                    (activeFocus.restrictionProfile == RestrictionProfile.STRICT && pkg == "com.android.settings")
                if (blockedByFocus) {
                    val mins = activeFocus.remainingSeconds / 60
                    val secs = activeFocus.remainingSeconds % 60
                    overlayManager.showBlocker(
                        blockedPackage = pkg,
                        appLabel = appLabel,
                        profile = activeFocus.restrictionProfile,
                        reasonTitle = "Focus Mode: ${activeFocus.activityName}",
                        remainingText = String.format("%02d:%02d left", mins, secs)
                    )
                    return@launch
                }
            }

            // 2. Check Active Schedules
            for (schedule in activeSchedules) {
                val restricted = schedule.restrictedPackagesCsv
                    .split(",")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .toSet()
                if (restricted.isEmpty() || pkg in restricted) {
                    overlayManager.showBlocker(
                        blockedPackage = pkg,
                        appLabel = appLabel,
                        profile = schedule.restrictionProfile,
                        reasonTitle = "Schedule: ${schedule.name}",
                        remainingText = ScheduleEvaluator.formatTimeRange(schedule)
                    )
                    return@launch
                }
            }

            // 3. Check Website Blocker inside Browsers
            if (pkg in browserPackages && rootNode != null) {
                val urlText = extractBrowserUrl(rootNode, pkg)?.lowercase().orEmpty()
                if (urlText.isNotBlank()) {
                    val sites = blockedWebsiteDao.getEnabledOnce()
                    val isFocusOrScheduleActive = activeFocus.isActive || activeSchedules.isNotEmpty()
                    val matchedSite = sites.firstOrNull { site ->
                        val cleanDomain = site.domain.lowercase()
                            .removePrefix("https://")
                            .removePrefix("http://")
                            .removePrefix("www.")
                            .trimEnd('/')
                        cleanDomain.isNotEmpty() &&
                            urlText.contains(cleanDomain) &&
                            (site.alwaysBlock || isFocusOrScheduleActive)
                    }
                    if (matchedSite != null) {
                        overlayManager.showBlocker(
                            blockedPackage = pkg,
                            appLabel = matchedSite.domain,
                            profile = RestrictionProfile.STANDARD,
                            reasonTitle = "Website Blocked",
                            remainingText = "${matchedSite.domain} is blocked in $appLabel"
                        )
                        return@launch
                    }
                }
            }

            // 4. Check Shorts / Reels Blocker (YouTube Shorts & Instagram Reels)
            if ((pkg == "com.google.android.youtube" || pkg == "com.instagram.android") && rootNode != null) {
                val prefs = prefsRepo.preferencesFlow.first()
                if (prefs.blockShortsReels && isShortsOrReelsVisible(rootNode, pkg)) {
                    overlayManager.showBlocker(
                        blockedPackage = pkg,
                        appLabel = if (pkg == "com.google.android.youtube") "YouTube Shorts" else "Instagram Reels",
                        profile = RestrictionProfile.STANDARD,
                        reasonTitle = "Shorts & Reels Blocker",
                        remainingText = "Protect your attention span!"
                    )
                    return@launch
                }
            }

            // 5. Check Per-App Daily Budgets
            val budget = appBudgetDao.getEnabledOnce().firstOrNull { it.packageName == pkg }
            if (budget != null) {
                val usedMillis = usageStatsRepository.getPackageUsageTodayMillis(pkg)
                val usedMins = (usedMillis / 60_000L).toInt()
                if (usedMins >= budget.dailyLimitMinutes) {
                    overlayManager.showBlocker(
                        blockedPackage = pkg,
                        appLabel = appLabel,
                        profile = RestrictionProfile.STANDARD,
                        reasonTitle = "Daily App Limit Reached",
                        remainingText = "${usedMins}m / ${budget.dailyLimitMinutes}m today"
                    )
                }
            }
        }
    }

    private fun extractBrowserUrl(root: AccessibilityNodeInfo, pkg: String): String? {
        val candidateIds = listOf(
            "$pkg:id/url_bar",
            "$pkg:id/location_bar_edit_text",
            "$pkg:id/mozac_browser_toolbar_url_view",
            "$pkg:id/omnibox_text_field",
            "$pkg:id/search_box_text"
        )
        for (viewId in candidateIds) {
            val nodes = runCatching { root.findAccessibilityNodeInfosByViewId(viewId) }.getOrNull()
            val text = nodes?.firstOrNull()?.text?.toString()
            if (!text.isNullOrBlank()) return text
        }
        return null
    }

    private fun isShortsOrReelsVisible(root: AccessibilityNodeInfo, pkg: String): Boolean {
        val ids = if (pkg == "com.google.android.youtube") {
            listOf(
                "com.google.android.youtube:id/reel_recycler",
                "com.google.android.youtube:id/reel_watch_fragment_root",
                "com.google.android.youtube:id/shorts_player_container"
            )
        } else {
            listOf(
                "com.instagram.android:id/clips_viewer_view_pager",
                "com.instagram.android:id/clips_video_container"
            )
        }
        return ids.any { id ->
            runCatching { root.findAccessibilityNodeInfosByViewId(id)?.isNotEmpty() == true }.getOrDefault(false)
        }
    }

    private fun resolveAppLabel(pkg: String): String = runCatching {
        val ai = packageManager.getApplicationInfo(pkg, 0)
        packageManager.getApplicationLabel(ai).toString()
    }.getOrDefault(pkg.substringAfterLast('.'))

    override fun onInterrupt() {
        overlayManager.dismiss()
    }

    override fun onDestroy() {
        overlayManager.dismiss()
        serviceScope.cancel()
        super.onDestroy()
    }
}
