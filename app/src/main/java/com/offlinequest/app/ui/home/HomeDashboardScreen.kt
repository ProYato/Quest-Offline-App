package com.offlinequest.app.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.offlinequest.app.core.database.QuestEntity
import com.offlinequest.app.core.datastore.UserPreferences
import com.offlinequest.app.core.permissions.PermissionStatus
import com.offlinequest.app.core.theme.SoftCoral
import com.offlinequest.app.core.theme.SproutGreen
import com.offlinequest.app.core.theme.ThemeMode
import com.offlinequest.app.system.usage.UsageAnalyticsSummary
import com.offlinequest.app.ui.components.AnimatedScreenTimeRing
import com.offlinequest.app.ui.components.BaselineSparklineBars
import com.offlinequest.app.ui.components.CapybaraAvatar
import com.offlinequest.app.ui.components.CapybaraMood
import com.offlinequest.app.ui.components.bounceClick
import java.time.LocalTime

@Composable
fun HomeDashboardScreen(
    prefs: UserPreferences,
    analytics: UsageAnalyticsSummary,
    permissions: PermissionStatus,
    featuredQuest: QuestEntity?,
    onStartFocusClick: () -> Unit,
    onQuestClick: () -> Unit,
    onPlannerClick: () -> Unit,
    onChatClick: () -> Unit,
    onCompanionClick: () -> Unit,
    onStatsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onToggleTheme: () -> Unit
) {
    val strings = com.offlinequest.app.core.i18n.LocalAppStrings.current
    val hour = LocalTime.now().hour
    val greeting = when {
        hour < 12 -> strings.goodMorning
        hour < 17 -> strings.goodAfternoon
        else -> strings.goodEvening
    }

    val totalMinutesToday = (analytics.todayTotalMillis / 60_000L).toInt()
    val goalMinutes = (prefs.dailyGoalHours * 60).coerceAtLeast(60)
    val progress = (totalMinutesToday.toFloat() / goalMinutes.toFloat()).coerceIn(0f, 1.2f)
    val pct = ((totalMinutesToday.toFloat() / goalMinutes.toFloat()) * 100).toInt()
    val formattedTime = "${totalMinutesToday / 60}h ${totalMinutesToday % 60}m"
    val isDark = prefs.themeMode == ThemeMode.DARK

    // Staggered entrance animation (Duolingo / Finch feel)
    var cardsVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { cardsVisible = true }

    // Pulsing Streak Flame
    val streakTransition = rememberInfiniteTransition(label = "streakPulse")
    val flameScale by streakTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.16f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flameScale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$greeting, ${prefs.userName}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.tagline,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.LocalFireDepartment,
                            contentDescription = "Streak",
                            tint = SoftCoral,
                            modifier = Modifier
                                .size(15.dp)
                                .scale(flameScale)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            "${prefs.currentStreak}d",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                IconButton(onClick = onChatClick, modifier = Modifier.size(34.dp)) {
                    Icon(
                        androidx.compose.material.icons.Icons.Rounded.AutoAwesome,
                        contentDescription = "Leafy AI Coach",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onPlannerClick, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.EditNote, contentDescription = "Routine & Notes")
                }
                IconButton(onClick = onToggleTheme, modifier = Modifier.size(36.dp)) {
                    Icon(
                        if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = "Toggle Dark Mode"
                    )
                }
                IconButton(onClick = onSettingsClick, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                }
            }
        }

        // Hero Screen Time Card
        AnimatedVisibility(
            visible = cardsVisible,
            enter = fadeIn(tween(300)) + slideInVertically(
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)
            ) { 30 }
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedScreenTimeRing(
                        progress = progress,
                        centerTitle = formattedTime,
                        centerSubtitle = strings.screenTimeToday,
                        percentageLabel = "$pct%",
                        size = 160.dp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.AccessTime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${strings.dailyGoal}: ${prefs.dailyGoalHours}h",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.comparedToBaseline,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val delta = analytics.baselineDeltaPercent
                        val deltaText = if (delta <= 0) "↓ ${-delta}%" else "↑ $delta%"
                        Text(
                            text = deltaText,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (delta <= 0) SproutGreen else SoftCoral
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val minsList = analytics.dailyPoints.map { (it.totalMillis / 60_000L).toInt() }
                    BaselineSparklineBars(
                        valuesMinutes = minsList,
                        goalMinutes = goalMinutes
                    )
                }
            }
        }

        // Companion Mood Card with Leafy Speech Bubble
        val companionBrush = if (isDark) {
            Brush.horizontalGradient(listOf(Color(0xFF283A2E), Color(0xFF34472F)))
        } else {
            Brush.horizontalGradient(listOf(Color(0xFFFDF4D6), Color(0xFFFBE9A6)))
        }
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.Transparent,
            modifier = Modifier
                .fillMaxWidth()
                .bounceClick(onClick = onCompanionClick)
                .clip(RoundedCornerShape(22.dp))
                .background(companionBrush)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CapybaraAvatar(
                    companionName = prefs.selectedCompanion,
                    mood = if (progress < 0.85f) CapybaraMood.HAPPY else CapybaraMood.IDLE,
                    size = 62.dp
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (progress < 0.85f) {
                            "\"${com.offlinequest.app.core.content.MindsetQuotes.dailyHomeNudge()}\""
                        } else {
                            "\"Pause & breathe — your attention belongs to you.\""
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${prefs.selectedCompanion} • Lv ${prefs.level} (${prefs.totalXp} XP • ${prefs.streakMultiplier}x)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Today's Quest Card
        if (featuredQuest != null) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .bounceClick(onClick = onQuestClick)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        strings.todaysQuest,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Spa,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(featuredQuest.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                featuredQuest.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        Text(
                            "+${featuredQuest.xpReward} XP",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Primary CTA Button
        Button(
            onClick = onStartFocusClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .bounceClick(onClick = onStartFocusClick),
            shape = RoundedCornerShape(26.dp)
        ) {
            Text(strings.startFocusSession, style = MaterialTheme.typography.titleMedium)
        }

        // Most Used Apps Today Preview Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .bounceClick(onClick = onStatsClick)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        strings.mostUsedApps,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        strings.seeAll,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (analytics.topAppsToday.isEmpty()) {
                    Text(
                        if (permissions.usageAccessGranted) {
                            "No app usage recorded yet today."
                        } else {
                            "Enable Usage Access in Settings to see top apps."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    analytics.topAppsToday.take(3).forEach { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            app.icon?.let { drawable ->
                                Image(
                                    bitmap = drawable.toBitmap(36, 36).asImageBitmap(),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                            }
                            Text(
                                app.appName,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                            val h = app.durationMinutes / 60
                            val m = app.durationMinutes % 60
                            Text(
                                text = if (h > 0) "${h}h ${m}m" else "${m}m",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}
