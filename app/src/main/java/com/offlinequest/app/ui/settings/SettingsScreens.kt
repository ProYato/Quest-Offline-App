package com.offlinequest.app.ui.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.offlinequest.app.BuildConfig
import com.offlinequest.app.core.datastore.UserPreferences
import com.offlinequest.app.core.permissions.PermissionHelper
import com.offlinequest.app.core.permissions.PermissionStatus
import com.offlinequest.app.core.theme.HoneyGold
import com.offlinequest.app.core.theme.SoftCoral
import com.offlinequest.app.core.theme.SproutGreen
import com.offlinequest.app.core.theme.ThemeMode
import com.offlinequest.app.ui.onboarding.PermissionRowCard

@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    permissions: PermissionStatus,
    onBack: () -> Unit,
    onSetUserName: (String) -> Unit,
    onSetLanguage: (String) -> Unit,
    onSetGoalHours: (Int) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetNotifications: (Boolean) -> Unit,
    onSetAiEnabled: (Boolean) -> Unit,
    onSetAiProvider: (com.offlinequest.app.core.datastore.AiProvider) -> Unit,
    onSaveGeminiKey: (String) -> Unit,
    onSaveOpenAiKey: (String) -> Unit,
    onTestAiConnection: () -> Unit,
    onOpenSchedules: () -> Unit,
    onOpenPrivacyDetails: () -> Unit,
    onOpenProPreview: () -> Unit,
    onRefreshPermissions: () -> Unit,
    onExportData: () -> Unit,
    onShareApk: () -> Unit,
    onDeleteAllData: () -> Unit,
    onSimulateSteps: () -> Unit
) {
    val context = LocalContext.current
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showNameDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { onRefreshPermissions() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        val strings = com.offlinequest.app.core.i18n.LocalAppStrings.current
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text(strings.settingsTitle, style = MaterialTheme.typography.headlineMedium)
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(strings.appPreferences, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showNameDialog = true }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.displayName, style = MaterialTheme.typography.bodyLarge)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            prefs.userName,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showLanguageDialog = true }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.languageLabel, style = MaterialTheme.typography.bodyLarge)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            prefs.appLanguage,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                    }
                }
                Text("Daily Screen Time Goal: ${prefs.dailyGoalHours}h", style = MaterialTheme.typography.bodyLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(2, 3, 4, 5, 6, 8).forEach { hr ->
                        FilterChip(
                            selected = prefs.dailyGoalHours == hr,
                            onClick = { onSetGoalHours(hr) },
                            label = { Text("${hr}h") }
                        )
                    }
                }

                Text("Theme", style = MaterialTheme.typography.bodyLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = prefs.themeMode == mode,
                            onClick = { onSetThemeMode(mode) },
                            label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Notifications", style = MaterialTheme.typography.bodyLarge)
                    Switch(
                        checked = prefs.notificationsEnabled,
                        onCheckedChange = onSetNotifications
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenSchedules)
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Focus Schedules & Quiet Hours", style = MaterialTheme.typography.bodyLarge)
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Permissions", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        PermissionRowCard(
            icon = Icons.Rounded.AccessTime,
            title = "Usage Access",
            subtitle = "Screen time & top apps",
            granted = permissions.usageAccessGranted,
            onClick = { PermissionHelper.openUsageAccessSettings(context) }
        )
        Spacer(modifier = Modifier.height(8.dp))
        PermissionRowCard(
            icon = Icons.Rounded.Shield,
            title = "Display Over Apps",
            subtitle = "App Lock blocker overlay",
            granted = permissions.overlayGranted,
            onClick = { PermissionHelper.openOverlaySettings(context) }
        )
        Spacer(modifier = Modifier.height(8.dp))
        PermissionRowCard(
            icon = Icons.Rounded.Lock,
            title = "App Lock Accessibility",
            subtitle = "Instant app-switch restriction",
            granted = permissions.accessibilityGranted,
            onClick = { PermissionHelper.openAccessibilitySettings(context) }
        )
        Spacer(modifier = Modifier.height(8.dp))
        PermissionRowCard(
            icon = Icons.Rounded.Notifications,
            title = "Notifications",
            subtitle = "Focus timer & reminders",
            granted = permissions.notificationsGranted,
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))
        Text("AI Companion (Optional)", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        AiSettingsCard(
            prefs = prefs,
            onSetAiEnabled = onSetAiEnabled,
            onSetAiProvider = onSetAiProvider,
            onSaveGeminiKey = onSaveGeminiKey,
            onSaveOpenAiKey = onSaveOpenAiKey,
            onTestAiConnection = onTestAiConnection
        )

        Spacer(modifier = Modifier.height(16.dp))
        Text("Data & Privacy", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenPrivacyDetails)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Privacy Details", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onExportData)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Export Data (JSON)", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onShareApk)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        androidx.compose.material.icons.Icons.Rounded.Share,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Share Offline Quest APK", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDeleteConfirm = true }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = SoftCoral)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Delete All Data",
                        style = MaterialTheme.typography.bodyLarge,
                        color = SoftCoral,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenProPreview)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = HoneyGold)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Supporter / Pro Features", style = MaterialTheme.typography.titleMedium)
                    Text("Offline preview • All features earnable", style = MaterialTheme.typography.bodyMedium)
                }
                Icon(Icons.Rounded.ChevronRight, contentDescription = null)
            }
        }

        if (BuildConfig.DEBUG) {
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("PC Emulator Testing Tools (Debug)", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = onSimulateSteps, modifier = Modifier.fillMaxWidth()) {
                        Text("Simulate +500 Park Walk Steps")
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete All Data?") },
            text = { Text("This will permanently erase your focus logs, quest photos, schedules, and XP on this device.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = SoftCoral),
                    onClick = {
                        onDeleteAllData()
                        showDeleteConfirm = false
                    }
                ) {
                    Text("Delete Everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showNameDialog) {
        var nameInput by remember { mutableStateOf(prefs.userName) }
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("Set Your Name") },
            text = {
                androidx.compose.material3.OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSetUserName(nameInput)
                    showNameDialog = false
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showLanguageDialog) {
        val languages = listOf(
            "English" to "🇺🇸",
            "Hinglish" to "🇮🇳",
            "Hindi (हिन्दी)" to "🇮🇳",
            "Spanish" to "🇪🇸"
        )
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text("Choose Language") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    languages.forEach { (lang, flag) ->
                        val selected = prefs.appLanguage == lang
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSetLanguage(lang)
                                    showLanguageDialog = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(flag)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(lang, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                if (selected) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SproutGreen)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun AiSettingsCard(
    prefs: UserPreferences,
    onSetAiEnabled: (Boolean) -> Unit,
    onSetAiProvider: (com.offlinequest.app.core.datastore.AiProvider) -> Unit,
    onSaveGeminiKey: (String) -> Unit,
    onSaveOpenAiKey: (String) -> Unit,
    onTestAiConnection: () -> Unit
) {
    var keyVisible by remember { mutableStateOf(false) }
    var geminiInput by remember(prefs.geminiApiKey) { mutableStateOf(prefs.geminiApiKey) }
    var openAiInput by remember(prefs.openAiApiKey) { mutableStateOf(prefs.openAiApiKey) }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("AI Mode", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Off = 100% offline • On = chat using your own key",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = prefs.aiEnabled, onCheckedChange = onSetAiEnabled)
            }

            if (prefs.aiEnabled) {
                Text("AI Engine", style = MaterialTheme.typography.labelLarge)
                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(com.offlinequest.app.core.datastore.AiProvider.entries.size) { idx ->
                        val provider = com.offlinequest.app.core.datastore.AiProvider.entries[idx]
                        FilterChip(
                            selected = prefs.aiProvider == provider,
                            onClick = { onSetAiProvider(provider) },
                            label = {
                                Text(
                                    when (provider) {
                                        com.offlinequest.app.core.datastore.AiProvider.AUTO_DEFAULT -> "Leafy AI (Built-in)"
                                        com.offlinequest.app.core.datastore.AiProvider.GEMINI -> "Custom Gemini"
                                        com.offlinequest.app.core.datastore.AiProvider.OPENAI -> "Custom OpenAI"
                                    }
                                )
                            }
                        )
                    }
                }

                if (prefs.aiProvider == com.offlinequest.app.core.datastore.AiProvider.AUTO_DEFAULT) {
                    Text(
                        "Built-in AI is active and ready! Your chat history & profile stay private on your device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(onClick = onTestAiConnection, modifier = Modifier.fillMaxWidth()) {
                        Text("Test Leafy AI")
                    }
                } else {
                    val isGemini = prefs.aiProvider == com.offlinequest.app.core.datastore.AiProvider.GEMINI
                    androidx.compose.material3.OutlinedTextField(
                        value = if (isGemini) geminiInput else openAiInput,
                        onValueChange = { if (isGemini) geminiInput = it else openAiInput = it },
                        label = { Text(if (isGemini) "Gemini API Key (AIza...)" else "OpenAI API Key (sk-...)") },
                        singleLine = true,
                        visualTransformation = if (keyVisible) androidx.compose.ui.text.input.VisualTransformation.None
                        else androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        trailingIcon = {
                            TextButton(onClick = { keyVisible = !keyVisible }) {
                                Text(if (keyVisible) "Hide" else "Show")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = if (isGemini) {
                            "Create a free key at aistudio.google.com — stored only on your device."
                        } else {
                            "Create your key at platform.openai.com — stored only on your device."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (isGemini) onSaveGeminiKey(geminiInput) else onSaveOpenAiKey(openAiInput)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Save Key")
                        }
                        androidx.compose.material3.OutlinedButton(
                            onClick = onTestAiConnection,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Test AI")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PrivacyDetailsScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text("Privacy & Data", style = MaterialTheme.typography.headlineMedium)
        }
        Spacer(modifier = Modifier.height(14.dp))

        PrivacySectionCard(
            title = "What we collect (On-Device Only)",
            items = listOf(
                "Screen time (with Usage Access permission)",
                "App usage durations",
                "Local quest progress, schedules & photo proofs"
            )
        )
        Spacer(modifier = Modifier.height(12.dp))
        PrivacySectionCard(
            title = "What we NEVER collect",
            items = listOf(
                "Personal messages or notifications content",
                "Contacts or location GPS history",
                "Browsing history or cloud analytics (No INTERNET permission)"
            )
        )
    }
}

@Composable
private fun PrivacySectionCard(title: String, items: List<String>) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            items.forEach { line ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SproutGreen)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(line, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun ProPreviewScreen(
    isProUnlocked: Boolean,
    onTogglePro: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text("Offline Quest Pro", style = MaterialTheme.typography.headlineMedium)
        }

        Spacer(modifier = Modifier.height(20.dp))
        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = HoneyGold)
        Spacer(modifier = Modifier.height(10.dp))
        Text("More companions. More insights.", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(20.dp))

        val perks = listOf(
            "Extra companions & habitat skins",
            "Advanced 30-day analytics",
            "Unlimited schedule presets",
            "Encrypted JSON backup & restore",
            "Exclusive ambient soundscapes"
        )
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                perks.forEach { perk ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SproutGreen)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(perk, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { onTogglePro(!isProUnlocked) },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(28.dp)
        ) {
            Text(
                if (isProUnlocked) "Pro Preview Active ✓ (Tap to Disable)"
                else "Unlock Local Pro Preview (Free)"
            )
        }
    }
}
