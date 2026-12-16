package com.offlinequest.app.ui.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.offlinequest.app.core.permissions.PermissionHelper
import com.offlinequest.app.core.permissions.PermissionStatus
import com.offlinequest.app.core.theme.SproutGreen
import com.offlinequest.app.ui.components.CapybaraAvatar
import com.offlinequest.app.ui.components.CapybaraMood

@Composable
fun OnboardingFlow(
    permissions: PermissionStatus,
    onRefreshPermissions: () -> Unit,
    onComplete: (
        userName: String,
        userAge: String,
        goals: Set<String>,
        feelings: Set<String>,
        preferredTime: String,
        dailyGoalHours: Int,
        companion: String
    ) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var userName by remember { mutableStateOf("") }
    var userAge by remember { mutableStateOf("") }
    var selectedGoals by remember { mutableStateOf(setOf("Reduce phone addiction")) }
    var selectedFeelings by remember { mutableStateOf(setOf("Feeling healthy")) }
    var preferredTime by remember { mutableStateOf("Evening") }
    var dailyGoalHours by remember { mutableIntStateOf(5) }
    var selectedCompanion by remember { mutableStateOf("Leafy") }

    val totalSteps = 9
    val progress by animateFloatAsState(
        targetValue = (step + 1) / totalSteps.toFloat(),
        animationSpec = tween(350),
        label = "onboardProgress"
    )

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (step > 0) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 10.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round
                )
            }

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    (fadeIn() + slideInHorizontally { it / 4 })
                        .togetherWith(fadeOut() + slideOutHorizontally { -it / 4 })
                },
                label = "onboardingStep",
                modifier = Modifier.weight(1f)
            ) { currentStep ->
                when (currentStep) {
                    0 -> SplashStep(onStart = { step = 1 })
                    1 -> IntroStep(onNext = { step = 2 })
                    2 -> MultiSelectStep(
                        title = "What do you want to achieve?",
                        subtitle = "Select all that apply — Leafy & AI will personalize your quests.",
                        options = listOf(
                            "Reduce phone addiction" to "📵",
                            "Build daily workout & walk habit" to "🏃",
                            "Deep focus for study / work" to "🎯",
                            "Spend more time outdoors" to "🌿",
                            "Better sleep & digital detox" to "🌙"
                        ),
                        selected = selectedGoals,
                        onToggle = { item ->
                            selectedGoals = if (item in selectedGoals) selectedGoals - item else selectedGoals + item
                        },
                        onNext = { step = 3 }
                    )
                    3 -> MultiSelectStep(
                        title = "What feeling are you looking for?",
                        subtitle = "Choose what motivates you most.",
                        options = listOf(
                            "Being strong & energized" to "💪",
                            "Feeling healthy" to "🍏",
                            "A sense of achievement" to "🥇",
                            "Calm & stress-free mind" to "🧘",
                            "Having real-life fun" to "🎉"
                        ),
                        selected = selectedFeelings,
                        onToggle = { item ->
                            selectedFeelings = if (item in selectedFeelings) selectedFeelings - item else selectedFeelings + item
                        },
                        onNext = { step = 4 }
                    )
                    4 -> SingleSelectStep(
                        title = "When do you prefer workouts or park walks?",
                        options = listOf("Morning", "Mid-day", "Afternoon", "Evening"),
                        selected = preferredTime,
                        onSelect = { preferredTime = it },
                        onNext = { step = 5 }
                    )
                    5 -> PrivacyStep(onNext = { step = 6 })
                    6 -> GoalStep(
                        userName = userName,
                        onNameChange = { userName = it },
                        userAge = userAge,
                        onAgeChange = { userAge = it.filter { ch -> ch.isDigit() }.take(3) },
                        goalHours = dailyGoalHours,
                        onGoalChange = { dailyGoalHours = it },
                        onNext = { step = 7 }
                    )
                    7 -> CompanionStep(
                        selected = selectedCompanion,
                        onSelect = { selectedCompanion = it },
                        onNext = { step = 8 }
                    )
                    8 -> PermissionsStep(
                        permissions = permissions,
                        onRefreshPermissions = onRefreshPermissions,
                        onFinish = {
                            onComplete(
                                userName,
                                userAge,
                                selectedGoals,
                                selectedFeelings,
                                preferredTime,
                                dailyGoalHours,
                                selectedCompanion
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MultiSelectStep(
    title: String,
    subtitle: String,
    options: List<Pair<String, String>>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState()).weight(1f)) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(18.dp))

            options.forEach { (label, emoji) ->
                val isSelected = label in selected
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surface,
                    border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clickable { onToggle(label) }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Text(emoji, style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }

        Button(
            onClick = onNext,
            enabled = selected.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(28.dp)
        ) {
            Text("Continue", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun SingleSelectStep(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(22.dp))

            options.forEach { option ->
                val isSelected = option == selected
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surface,
                    border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clickable { onSelect(option) }
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(option, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        if (isSelected) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(28.dp)
        ) {
            Text("Continue", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun SplashStep(onStart: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "🌱", style = MaterialTheme.typography.displayLarge)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Offline Quest",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Make room for real life.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        CapybaraAvatar(companionName = "Leafy", mood = CapybaraMood.HAPPY, size = 210.dp)

        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onStart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text("Get Started", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "100% Local-First • No Account Required",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun IntroStep(onNext: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Offline Quest",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Less screen time,\nmore real life.",
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Reduce phone addiction with focus sessions, real-world outdoor quests, and your cozy capybara companion.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }

        CapybaraAvatar(companionName = "Leafy", mood = CapybaraMood.CELEBRATE, size = 190.dp)

        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(28.dp)
        ) {
            Text("Next", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun PrivacyStep(onNext: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Your Privacy Matters",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(22.dp))

            PrivacyCard(
                icon = Icons.Rounded.Security,
                title = "Local-First Storage",
                subtitle = "All usage stats, focus logs, notes, and quest photos stay on your device."
            )
            Spacer(modifier = Modifier.height(14.dp))
            PrivacyCard(
                icon = Icons.Rounded.PhoneAndroid,
                title = "Optional AI Companion",
                subtitle = "Turn AI Mode ON or OFF anytime in Settings — zero cloud sign-ups."
            )
            Spacer(modifier = Modifier.height(14.dp))
            PrivacyCard(
                icon = Icons.Rounded.DeleteOutline,
                title = "Full Control",
                subtitle = "Export your JSON backup or delete all data anytime in 1 tap."
            )
        }

        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(28.dp)
        ) {
            Text("Got It", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun PrivacyCard(icon: ImageVector, title: String, subtitle: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun GoalStep(
    userName: String,
    onNameChange: (String) -> Unit,
    userAge: String,
    onAgeChange: (String) -> Unit,
    goalHours: Int,
    onGoalChange: (Int) -> Unit,
    onNext: () -> Unit
) {
    val presets = listOf(1, 2, 3, 4, 5, 6, 8)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Personalize Your Quest", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "Tell Leafy about yourself & set your daily screen time goal.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = userName,
                    onValueChange = onNameChange,
                    label = { Text("Your Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(2f)
                )
                OutlinedTextField(
                    value = userAge,
                    onValueChange = onAgeChange,
                    label = { Text("Age") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 16.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { if (goalHours > 1) onGoalChange(goalHours - 1) }) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "Decrease")
                    }
                    Text(
                        text = "$goalHours hours / day",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { if (goalHours < 10) onGoalChange(goalHours + 1) }) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "Increase")
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                presets.forEach { hr ->
                    FilterChip(
                        selected = goalHours == hr,
                        onClick = { onGoalChange(hr) },
                        label = { Text("${hr}h") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(28.dp)
        ) {
            Text("Next", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun CompanionStep(
    selected: String,
    onSelect: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(12.dp))
            Text("Choose Your Companion", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Your journey is better with a friend. Pick your first companion!",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(28.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelect("Leafy") }
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CapybaraAvatar(companionName = "Leafy", mood = CapybaraMood.HAPPY, size = 110.dp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Leafy", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "(Starter)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            CapybaraAvatar(companionName = "Sunny", mood = CapybaraMood.IDLE, size = 110.dp)
                            Icon(
                                Icons.Rounded.Lock,
                                contentDescription = "Locked",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Sunny", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Unlock with Coins",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(28.dp)
        ) {
            Text("Next", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun PermissionsStep(
    permissions: PermissionStatus,
    onRefreshPermissions: () -> Unit,
    onFinish: () -> Unit
) {
    val context = LocalContext.current
    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { onRefreshPermissions() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Allow Permissions", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Enable these so screen time tracking and App Lock work accurately on your device.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(18.dp))

        PermissionRowCard(
            icon = Icons.Rounded.AccessTime,
            title = "Usage Access",
            subtitle = "For real screen time & top apps data",
            granted = permissions.usageAccessGranted,
            onClick = { PermissionHelper.openUsageAccessSettings(context) }
        )
        Spacer(modifier = Modifier.height(10.dp))
        PermissionRowCard(
            icon = Icons.Rounded.Shield,
            title = "Display Over Apps",
            subtitle = "For cozy Capybara focus blocker screen",
            granted = permissions.overlayGranted,
            onClick = { PermissionHelper.openOverlaySettings(context) }
        )
        Spacer(modifier = Modifier.height(10.dp))
        PermissionRowCard(
            icon = Icons.Rounded.Lock,
            title = "App Lock Accessibility",
            subtitle = "Detects restricted apps during Focus Mode",
            granted = permissions.accessibilityGranted,
            onClick = { PermissionHelper.openAccessibilitySettings(context) }
        )
        Spacer(modifier = Modifier.height(10.dp))
        PermissionRowCard(
            icon = Icons.Rounded.Notifications,
            title = "Notifications",
            subtitle = "For focus timer & Leafy Bot reminders",
            granted = permissions.notificationsGranted,
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onFinish,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(28.dp)
        ) {
            Text(
                if (permissions.allCoreGranted) "Continue to Dashboard" else "Allow & Continue",
                style = MaterialTheme.typography.titleMedium
            )
        }
        TextButton(onClick = onFinish) {
            Text("Skip for now")
        }
    }
}

@Composable
fun PermissionRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (granted) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = "Granted", tint = SproutGreen)
            } else {
                Text(
                    "Enable",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
