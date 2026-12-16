package com.offlinequest.app.ui.quests

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.offlinequest.app.core.database.PhotoProofEntity
import com.offlinequest.app.core.database.QuestCategory
import com.offlinequest.app.core.database.QuestEntity
import com.offlinequest.app.core.database.QuestFrequency
import com.offlinequest.app.core.database.QuestVerificationType
import com.offlinequest.app.core.theme.HoneyGold
import com.offlinequest.app.core.theme.SproutGreen
import kotlinx.coroutines.delay
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun QuestsScreen(
    quests: List<QuestEntity>,
    photoProofs: List<PhotoProofEntity>,
    todaySteps: Int,
    onQuestAction: (QuestEntity) -> Unit,
    onOpenCameraForQuest: (QuestEntity) -> Unit,
    onAddSimulatedSteps: () -> Unit,
    onOpenAiCoach: () -> Unit = {},
    onCreateCustomQuest: (
        title: String,
        subtitle: String,
        category: QuestCategory,
        type: QuestVerificationType,
        target: Int,
        freq: QuestFrequency
    ) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Daily", "Weekly", "All", "Journal")
    var showCreateDialog by remember { mutableStateOf(false) }
    var activeTimerQuest by remember { mutableStateOf<QuestEntity?>(null) }

    val dailyQuests = quests.filter { it.frequency == QuestFrequency.DAILY }
    val weeklyQuests = quests.filter { it.frequency == QuestFrequency.WEEKLY }
    val filtered = when (selectedTab) {
        0 -> dailyQuests
        1 -> weeklyQuests
        2 -> quests
        else -> emptyList()
    }

    Scaffold(
        floatingActionButton = {
            if (selectedTab != 3) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Create Custom Quest")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(com.offlinequest.app.core.i18n.LocalAppStrings.current.questsTitle, style = MaterialTheme.typography.headlineMedium)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.DirectionsWalk,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("$todaySteps steps", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(title) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(
                        text = "💡 ${com.offlinequest.app.core.content.MindsetQuotes.dailyQuestPrompt()}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    TextButton(
                        onClick = onOpenAiCoach,
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("✨ Ask Leafy AI for Custom Workout / Diet Plan →")
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (selectedTab == 3) {
                PolaroidJournalList(photoProofs = photoProofs)
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    items(filtered, key = { it.id }) { quest ->
                        QuestItemCard(
                            quest = quest,
                            todaySteps = todaySteps,
                            onAction = {
                                when (quest.verificationType) {
                                    QuestVerificationType.PHOTO -> onOpenCameraForQuest(quest)
                                    QuestVerificationType.TIMER -> activeTimerQuest = quest
                                    else -> onQuestAction(quest)
                                }
                            },
                            onSimulateSteps = onAddSimulatedSteps
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        val completedCount = weeklyQuests.count { it.isCompleted } + dailyQuests.count { it.isCompleted }
                        val totalGoal = (weeklyQuests.size + dailyQuests.size).coerceAtLeast(7)
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Weekly Goal", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "$completedCount / $totalGoal completed",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { (completedCount.toFloat() / totalGoal.toFloat()).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(6.dp)),
                                    color = MaterialTheme.colorScheme.primary,
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateCustomQuestDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { title, subtitle, cat, type, target, freq ->
                onCreateCustomQuest(title, subtitle, cat, type, target, freq)
                showCreateDialog = false
            }
        )
    }

    activeTimerQuest?.let { quest ->
        GuidedQuestTimerDialog(
            quest = quest,
            onComplete = {
                onQuestAction(quest)
                activeTimerQuest = null
            },
            onDismiss = { activeTimerQuest = null }
        )
    }
}

@Composable
private fun QuestItemCard(
    quest: QuestEntity,
    todaySteps: Int,
    onAction: () -> Unit,
    onSimulateSteps: () -> Unit
) {
    val icon = when (quest.iconKey) {
        "grass" -> Icons.Rounded.LocalFlorist
        "walk" -> Icons.AutoMirrored.Rounded.DirectionsWalk
        "workout" -> Icons.Rounded.FitnessCenter
        "book" -> Icons.Rounded.Book
        "water" -> Icons.Rounded.WaterDrop
        "shield" -> Icons.Rounded.Shield
        "eye" -> Icons.Rounded.RemoveRedEye
        "camera" -> Icons.Rounded.CameraAlt
        "timer" -> Icons.Rounded.Timer
        else -> Icons.Rounded.Star
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !quest.isCompleted, onClick = onAction)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            if (quest.isCompleted) SproutGreen.copy(alpha = 0.2f)
                            else MaterialTheme.colorScheme.primaryContainer
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (quest.isCompleted) Icons.Rounded.CheckCircle else icon,
                        contentDescription = null,
                        tint = if (quest.isCompleted) SproutGreen else MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(quest.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        quest.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "+${quest.xpReward} XP",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (quest.isCompleted) SproutGreen else MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "+${quest.coinReward} coins",
                        style = MaterialTheme.typography.labelSmall,
                        color = HoneyGold
                    )
                }
            }

            if (quest.verificationType == QuestVerificationType.STEPS && !quest.isCompleted) {
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { (todaySteps.toFloat() / quest.targetValue.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "$todaySteps / ${quest.targetValue} steps",
                        style = MaterialTheme.typography.labelSmall
                    )
                    TextButton(onClick = onSimulateSteps) {
                        Text("+500 Steps (PC Test)")
                    }
                }
            } else if (quest.verificationType == QuestVerificationType.PHOTO && !quest.isCompleted) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onAction,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Snap Photo Proof")
                }
            } else if (quest.targetValue > 1 && quest.verificationType == QuestVerificationType.CHECK && !quest.isCompleted) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Progress: ${quest.currentProgress} / ${quest.targetValue} (Tap to log)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun PolaroidJournalList(photoProofs: List<PhotoProofEntity>) {
    if (photoProofs.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Rounded.PhotoLibrary,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("No outdoor photos yet", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Complete 'Touch Some Grass' to start your Polaroid scrapbook!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    val formatter = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        items(photoProofs, key = { it.id }) { photo ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    AsyncImage(
                        model = File(photo.filePath),
                        contentDescription = photo.questTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = photo.questTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF1E2B22),
                        fontWeight = FontWeight.Bold
                    )
                    if (photo.caption.isNotBlank()) {
                        Text(
                            text = photo.caption,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF4A5A4F)
                        )
                    }
                    Text(
                        text = formatter.format(Date(photo.capturedAtMillis)),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF6B786E)
                    )
                }
            }
        }
    }
}

@Composable
private fun GuidedQuestTimerDialog(
    quest: QuestEntity,
    onComplete: () -> Unit,
    onDismiss: () -> Unit
) {
    var remainingSeconds by remember { mutableIntStateOf(quest.targetValue * 60) }
    var running by remember { mutableStateOf(true) }

    LaunchedEffect(running) {
        while (running && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
        }
        if (remainingSeconds == 0) {
            onComplete()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(quest.title) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(quest.subtitle, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = String.format("%02d:%02d", remainingSeconds / 60, remainingSeconds % 60),
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        confirmButton = {
            Button(onClick = onComplete) {
                Text("Complete Now")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun CreateCustomQuestDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, QuestCategory, QuestVerificationType, Int, QuestFrequency) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(QuestVerificationType.CHECK) }
    var selectedFreq by remember { mutableStateOf(QuestFrequency.DAILY) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Custom Quest") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Quest title (e.g. Evening Walk)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Short description") },
                    singleLine = true
                )
                Text("Verification", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(
                        listOf(
                            QuestVerificationType.CHECK to "Check-off",
                            QuestVerificationType.PHOTO to "Photo Proof",
                            QuestVerificationType.TIMER to "15m Timer"
                        )
                    ) { (type, label) ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(label) }
                        )
                    }
                }
                Text("Repeat", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedFreq == QuestFrequency.DAILY,
                        onClick = { selectedFreq = QuestFrequency.DAILY },
                        label = { Text("Daily") }
                    )
                    FilterChip(
                        selected = selectedFreq == QuestFrequency.WEEKLY,
                        onClick = { selectedFreq = QuestFrequency.WEEKLY },
                        label = { Text("Weekly") }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank(),
                onClick = {
                    val target = if (selectedType == QuestVerificationType.TIMER) 15 else 1
                    onCreate(title, subtitle, QuestCategory.CUSTOM, selectedType, target, selectedFreq)
                }
            ) {
                Text("Add Quest")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
