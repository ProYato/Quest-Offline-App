package com.offlinequest.app.ui.stats

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.offlinequest.app.core.database.AppBudgetEntity
import com.offlinequest.app.core.datastore.UserPreferences
import com.offlinequest.app.core.permissions.PermissionHelper
import com.offlinequest.app.core.theme.SoftCoral
import com.offlinequest.app.core.theme.SproutGreen
import com.offlinequest.app.system.usage.AppUsageItem
import com.offlinequest.app.system.usage.UsageAnalyticsSummary
import com.offlinequest.app.ui.components.WeeklyBarChart
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun AnalyticsScreen(
    prefs: UserPreferences,
    analytics: UsageAnalyticsSummary,
    budgets: List<AppBudgetEntity>,
    onChangeRangeDays: (Int) -> Unit,
    onSetAppBudget: (packageName: String, appName: String, limitMinutes: Int) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Week", "Month", "14 Days")
    var budgetTargetApp by remember { mutableStateOf<AppUsageItem?>(null) }

    val totalMinutesToday = (analytics.todayTotalMillis / 60_000L).toInt()
    val formattedToday = "${totalMinutesToday / 60}h ${totalMinutesToday % 60}m"
    val goalMinutes = (prefs.dailyGoalHours * 60).coerceAtLeast(60)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Text("Analytics", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(10.dp))

        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = {
                        selectedTab = idx
                        val days = when (idx) {
                            1 -> 30
                            2 -> 14
                            else -> 7
                        }
                        onChangeRangeDays(days)
                    },
                    text = { Text(label) }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (!analytics.permissionGranted) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Usage Access Required", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Grant Usage Access so Offline Quest can display your real screen time and most-used apps.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(onClick = { PermissionHelper.openUsageAccessSettings(context) }) {
                        Text("Open Usage Access Settings")
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Screen Time Card (Screen 13)
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    "Screen Time Today",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        formattedToday,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )
                    val delta = analytics.baselineDeltaPercent
                    Text(
                        text = if (delta <= 0) "↓ ${-delta}% vs baseline" else "↑ $delta% vs baseline",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (delta <= 0) SproutGreen else SoftCoral
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                val points = analytics.dailyPoints.takeLast(7)
                if (points.isNotEmpty()) {
                    WeeklyBarChart(
                        labels = points.map {
                            it.date.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault())
                        },
                        valuesMinutes = points.map { (it.totalMillis / 60_000L).toInt() },
                        goalMinutes = goalMinutes
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Most Used Apps", style = MaterialTheme.typography.titleMedium)
        Text(
            "Tap any app to set a daily limit",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(10.dp))

        if (analytics.topAppsToday.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "No app usage recorded yet today. Open Chrome or another app for a minute and return here!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(18.dp)
                )
            }
        } else {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    analytics.topAppsToday.forEach { app ->
                        val budget = budgets.firstOrNull { it.packageName == app.packageName }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { budgetTargetApp = app }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            app.icon?.let { drawable ->
                                Image(
                                    bitmap = drawable.toBitmap(40, 40).asImageBitmap(),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.appName, style = MaterialTheme.typography.titleMedium)
                                if (budget != null) {
                                    Text(
                                        "Daily cap: ${budget.dailyLimitMinutes}m",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            val h = app.durationMinutes / 60
                            val m = app.durationMinutes % 60
                            Text(
                                text = if (h > 0) "${h}h ${m}m" else "${m}m",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }

    budgetTargetApp?.let { app ->
        var selectedLimit by remember { mutableIntStateOf(30) }
        AlertDialog(
            onDismissRequest = { budgetTargetApp = null },
            title = { Text("Daily Limit: ${app.appName}") },
            text = {
                Column {
                    Text("Lock ${app.appName} automatically when daily usage reaches:")
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(15, 30, 45, 60).forEach { mins ->
                            FilterChip(
                                selected = selectedLimit == mins,
                                onClick = { selectedLimit = mins },
                                label = { Text("${mins}m") }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSetAppBudget(app.packageName, app.appName, selectedLimit)
                    budgetTargetApp = null
                }) {
                    Icon(Icons.Rounded.HourglassBottom, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Set Limit")
                }
            },
            dismissButton = {
                TextButton(onClick = { budgetTargetApp = null }) { Text("Cancel") }
            }
        )
    }
}
