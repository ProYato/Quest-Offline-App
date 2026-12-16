package com.offlinequest.app.ui.focus

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.offlinequest.app.core.database.RestrictionProfile
import com.offlinequest.app.core.datastore.UserPreferences
import com.offlinequest.app.core.theme.ForestMintPrimary
import com.offlinequest.app.core.theme.ForestNightBackground
import com.offlinequest.app.core.theme.HoneyGold
import com.offlinequest.app.core.theme.SproutGreen
import com.offlinequest.app.system.audio.AmbientSoundscape
import com.offlinequest.app.system.blocker.ActiveFocusState
import com.offlinequest.app.system.usage.InstalledAppInfo
import com.offlinequest.app.ui.components.AnimatedTickerText
import com.offlinequest.app.ui.components.CapybaraAvatar
import com.offlinequest.app.ui.components.CapybaraMood
import com.offlinequest.app.ui.components.ConfettiBurstOverlay
import com.offlinequest.app.ui.components.HoldToEndButton

@Composable
fun FocusRootScreen(
    activeState: ActiveFocusState,
    prefs: UserPreferences,
    installedApps: List<InstalledAppInfo>,
    currentSoundscape: AmbientSoundscape,
    onStartSession: (String, Int, RestrictionProfile, Set<String>) -> Unit,
    onTogglePause: () -> Unit,
    onEndEarly: () -> Unit,
    onSelectSoundscape: (AmbientSoundscape) -> Unit,
    onAcknowledgeComplete: (String?) -> Unit,
    onOpenSchedules: () -> Unit,
    onOpenBlockerHub: () -> Unit = {}
) {
    when {
        activeState.isCompleted -> {
            FocusCompletedScreen(
                state = activeState,
                prefs = prefs,
                onContinue = onAcknowledgeComplete
            )
        }
        activeState.isActive -> {
            ActiveFocusScreen(
                state = activeState,
                companionName = prefs.selectedCompanion,
                currentSoundscape = currentSoundscape,
                onTogglePause = onTogglePause,
                onEndEarly = onEndEarly,
                onSelectSoundscape = onSelectSoundscape
            )
        }
        else -> {
            FocusSetupScreen(
                installedApps = installedApps,
                onStartSession = onStartSession,
                onOpenSchedules = onOpenSchedules,
                onOpenBlockerHub = onOpenBlockerHub
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusSetupScreen(
    installedApps: List<InstalledAppInfo>,
    onStartSession: (String, Int, RestrictionProfile, Set<String>) -> Unit,
    onOpenSchedules: () -> Unit,
    onOpenBlockerHub: () -> Unit = {}
) {
    val durations = listOf(10, 15, 25, 45, 60)
    var selectedDuration by remember { mutableIntStateOf(25) }

    val activities = listOf(
        "Study" to Icons.Rounded.School,
        "Coding" to Icons.Rounded.Code,
        "Reading" to Icons.Rounded.Book,
        "Exercise" to Icons.Rounded.FitnessCenter,
        "Sleep Prep" to Icons.Rounded.Bedtime,
        "Custom" to Icons.Rounded.Tune
    )
    var selectedActivity by remember { mutableStateOf("Study") }
    var customActivityName by remember { mutableStateOf("") }
    var selectedProfile by remember { mutableStateOf(RestrictionProfile.STANDARD) }
    var selectedPackages by remember {
        mutableStateOf(
            installedApps
                .filter {
                    it.packageName.contains("youtube", true) ||
                        it.packageName.contains("instagram", true) ||
                        it.packageName.contains("chrome", true)
                }
                .map { it.packageName }
                .toSet()
        )
    }
    var showAppPicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(com.offlinequest.app.core.i18n.LocalAppStrings.current.focusSessionTitle, style = MaterialTheme.typography.headlineMedium)
            Row {
                TextButton(onClick = onOpenBlockerHub) {
                    Text("Websites")
                }
                TextButton(onClick = onOpenSchedules) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Schedules")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text("Duration (min)", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            durations.forEach { mins ->
                FilterChip(
                    selected = selectedDuration == mins,
                    onClick = { selectedDuration = mins },
                    label = { Text("$mins") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Activity", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                activities.forEach { (name, icon) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedActivity = name }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = if (selectedActivity == name) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            name,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        if (selectedActivity == name) {
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        if (selectedActivity == "Custom") {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = customActivityName,
                onValueChange = { customActivityName = it },
                label = { Text("Custom activity name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Restriction Profile", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RestrictionProfile.entries.forEach { profile ->
                FilterChip(
                    selected = selectedProfile == profile,
                    onClick = { selectedProfile = profile },
                    label = {
                        Text(profile.name.lowercase().replaceFirstChar { it.uppercase() })
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Apps to Restrict", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showAppPicker = true }
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Apps, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    "Select Apps",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "${selectedPackages.size} apps",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        Button(
            onClick = {
                val finalActivity = if (selectedActivity == "Custom") {
                    customActivityName.ifBlank { "Custom Focus" }
                } else selectedActivity
                onStartSession(finalActivity, selectedDuration, selectedProfile, selectedPackages)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(28.dp)
        ) {
            Text(com.offlinequest.app.core.i18n.LocalAppStrings.current.startSessionBtn, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(modifier = Modifier.height(20.dp))
    }

    if (showAppPicker) {
        ModalBottomSheet(onDismissRequest = { showAppPicker = false }) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text("Select Apps to Restrict", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(modifier = Modifier.height(380.dp)) {
                    items(installedApps, key = { it.packageName }) { app ->
                        val checked = app.packageName in selectedPackages
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedPackages = if (checked) {
                                        selectedPackages - app.packageName
                                    } else {
                                        selectedPackages + app.packageName
                                    }
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            app.icon?.let { drawable ->
                                Image(
                                    bitmap = drawable.toBitmap(40, 40).asImageBitmap(),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                            }
                            Text(
                                app.appName,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { isChecked ->
                                    selectedPackages = if (isChecked) {
                                        selectedPackages + app.packageName
                                    } else {
                                        selectedPackages - app.packageName
                                    }
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { showAppPicker = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Done (${selectedPackages.size} selected)")
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActiveFocusScreen(
    state: ActiveFocusState,
    companionName: String,
    currentSoundscape: AmbientSoundscape,
    onTogglePause: () -> Unit,
    onEndEarly: () -> Unit,
    onSelectSoundscape: (AmbientSoundscape) -> Unit
) {
    val mins = state.remainingSeconds / 60
    val secs = state.remainingSeconds % 60
    val formattedTimer = String.format("%02d:%02d", mins, secs)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF21402B), ForestNightBackground)
                )
            )
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Focus Time",
                color = Color.White.copy(alpha = 0.9f),
                style = MaterialTheme.typography.titleLarge
            )

            // Circular countdown ring
            Box(
                modifier = Modifier.size(220.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 10.dp.toPx()
                    drawArc(
                        color = Color.White.copy(alpha = 0.16f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = ForestMintPrimary,
                        startAngle = -90f,
                        sweepAngle = 360f * (1f - state.progress),
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                AnimatedTickerText(
                    text = formattedTimer,
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 48.sp),
                    color = Color.White
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = state.activityName,
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Restriction: ${state.restrictionProfile.name.lowercase().replaceFirstChar { it.uppercase() }}",
                    color = Color(0xFFB7CEBF),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(10.dp))
                CapybaraAvatar(
                    companionName = companionName,
                    mood = CapybaraMood.SLEEPING,
                    size = 125.dp
                )
            }

            // Ambient Soundscape Mixer
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = ForestMintPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Ambient Soundscape",
                        color = Color(0xFFB7CEBF),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AmbientSoundscape.entries.forEach { sound ->
                        FilterChip(
                            selected = currentSoundscape == sound,
                            onClick = { onSelectSoundscape(sound) },
                            label = { Text(sound.label, fontSize = 11.sp) }
                        )
                    }
                }
            }

            // Restricted notice + Controls
            Column(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.1f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${state.restrictedPackages.size} apps restricted • Calls & messages remain accessible",
                        color = Color(0xFFD5E5DA),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onTogglePause,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = ForestNightBackground
                        )
                    ) {
                        Icon(
                            if (state.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (state.isPaused) "Resume" else "Pause")
                    }
                    HoldToEndButton(
                        onConfirmedEnd = onEndEarly,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun FocusCompletedScreen(
    state: ActiveFocusState,
    prefs: UserPreferences,
    onContinue: (String?) -> Unit
) {
    var selectedMood by remember { mutableStateOf<String?>(null) }
    val moods = listOf("Calm", "Energized", "Proud", "Tired")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ConfettiBurstOverlay()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            CapybaraAvatar(
                companionName = prefs.selectedCompanion,
                mood = CapybaraMood.CELEBRATE,
                size = 160.dp
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Well Done!", style = MaterialTheme.typography.headlineLarge)
                Spacer(modifier = Modifier.height(6.dp))
                val winQuote = remember { com.offlinequest.app.core.content.MindsetQuotes.randomCompletionMessage() }
                Text(
                    text = winQuote,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("${state.totalSeconds / 60} min", style = MaterialTheme.typography.titleLarge)
                        Text("Duration", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("+${state.xpReward} XP", style = MaterialTheme.typography.titleLarge, color = SproutGreen)
                        Text("+${state.coinsReward} Coins", style = MaterialTheme.typography.bodyMedium, color = HoneyGold)
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Level ${prefs.level} • ${prefs.xpInCurrentLevel} / ${prefs.xpForNextLevel} XP",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { prefs.xpInCurrentLevel / prefs.xpForNextLevel.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("How do you feel?", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    moods.forEach { mood ->
                        FilterChip(
                            selected = selectedMood == mood,
                            onClick = { selectedMood = mood },
                            label = { Text(mood) }
                        )
                    }
                }
            }

            Button(
                onClick = { onContinue(selectedMood) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text("Continue", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
