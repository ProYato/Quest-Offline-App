package com.offlinequest.app.ui.planner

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.offlinequest.app.core.database.NoteEntity
import com.offlinequest.app.core.database.RoutineTaskEntity
import com.offlinequest.app.core.theme.HoneyContainer
import com.offlinequest.app.core.theme.SageContainer
import com.offlinequest.app.core.theme.SoftCoralContainer
import com.offlinequest.app.core.theme.SproutGreen
import com.offlinequest.app.system.scheduler.ScheduleEvaluator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotesAndRoutineScreen(
    routines: List<RoutineTaskEntity>,
    notes: List<NoteEntity>,
    onBack: () -> Unit,
    onToggleRoutineDone: (RoutineTaskEntity) -> Unit,
    onToggleRoutineBot: (RoutineTaskEntity) -> Unit,
    onDeleteRoutine: (RoutineTaskEntity) -> Unit,
    onAddRoutine: (title: String, note: String, hour: Int, minute: Int, daysMask: Int, notifyWithBot: Boolean) -> Unit,
    onSaveNote: (id: Long, title: String, content: String, colorTag: String, isPinned: Boolean) -> Unit,
    onTogglePinNote: (NoteEntity) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddRoutine by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
    var showCreateNote by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (selectedTab == 0) showAddRoutine = true else showCreateNote = true
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text("Planner & Notes", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Leafy Bot reminds you on time",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Daily Routine (${routines.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("My Notes (${notes.size})") }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (selectedTab == 0) {
                if (routines.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            "No routine tasks yet. Tap + to plan your day!",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 84.dp)
                    ) {
                        items(routines, key = { it.id }) { task ->
                            RoutineItemCard(
                                task = task,
                                onToggleDone = { onToggleRoutineDone(task) },
                                onToggleBot = { onToggleRoutineBot(task) },
                                onDelete = { onDeleteRoutine(task) }
                            )
                        }
                    }
                }
            } else {
                if (notes.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            "No notes yet. Tap + to write down your plans!",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 84.dp)
                    ) {
                        items(notes, key = { it.id }) { note ->
                            NoteCard(
                                note = note,
                                onEdit = { editingNote = note },
                                onTogglePin = { onTogglePinNote(note) },
                                onDelete = { onDeleteNote(note) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddRoutine) {
        AddRoutineDialog(
            onDismiss = { showAddRoutine = false },
            onSave = { title, note, h, m, mask, notify ->
                onAddRoutine(title, note, h, m, mask, notify)
                showAddRoutine = false
            }
        )
    }

    if (showCreateNote || editingNote != null) {
        NoteEditorDialog(
            existing = editingNote,
            onDismiss = {
                showCreateNote = false
                editingNote = null
            },
            onSave = { id, title, content, color, pinned ->
                onSaveNote(id, title, content, color, pinned)
                showCreateNote = false
                editingNote = null
            }
        )
    }
}

@Composable
private fun RoutineItemCard(
    task: RoutineTaskEntity,
    onToggleDone: () -> Unit,
    onToggleBot: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleDone)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (task.isCompletedToday) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = "Complete",
                tint = if (task.isCompletedToday) SproutGreen else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ScheduleEvaluator.formatTime(task.hour, task.minute) +
                        " • " + ScheduleEvaluator.formatDaysSummary(task.daysOfWeekMask),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (task.isCompletedToday) TextDecoration.LineThrough else TextDecoration.None
                )
                if (task.note.isNotBlank()) {
                    Text(
                        text = task.note,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onToggleBot) {
                Icon(
                    if (task.notifyWithBot) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                    contentDescription = "Bot Reminder",
                    tint = if (task.notifyWithBot) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun NoteCard(
    note: NoteEntity,
    onEdit: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit
) {
    val bg = when (note.colorTag) {
        "HONEY" -> HoneyContainer
        "SKY" -> Color(0xFFE3EEF7)
        "CORAL" -> SoftCoralContainer
        else -> SageContainer
    }
    val formatter = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = bg,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E2B22),
                    modifier = Modifier.weight(1f)
                )
                Row {
                    IconButton(onClick = onTogglePin, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Rounded.PushPin,
                            contentDescription = "Pin",
                            tint = if (note.isPinned) Color(0xFF355E42) else Color(0xFF7B877E),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete",
                            tint = Color(0xFF5D6A60),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            if (note.content.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF28382D)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = formatter.format(Date(note.updatedAtMillis)),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF5A675D)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddRoutineDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Int, Int, Int, Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var notifyBot by remember { mutableStateOf(true) }
    var weekdaysOnly by remember { mutableStateOf(false) }
    val timePickerState = rememberTimePickerState(initialHour = 17, initialMinute = 30, is24Hour = false)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Daily Routine") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task (e.g. Evening Park Walk)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Bot reminder note (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                TimePicker(state = timePickerState)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !weekdaysOnly,
                        onClick = { weekdaysOnly = false },
                        label = { Text("Every day") }
                    )
                    FilterChip(
                        selected = weekdaysOnly,
                        onClick = { weekdaysOnly = true },
                        label = { Text("Mon – Fri") }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Notify me with Leafy Bot")
                    Switch(checked = notifyBot, onCheckedChange = { notifyBot = it })
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank(),
                onClick = {
                    val mask = if (weekdaysOnly) 0b0011111 else 0b1111111
                    onSave(title, note, timePickerState.hour, timePickerState.minute, mask, notifyBot)
                }
            ) {
                Text("Save & Schedule")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun NoteEditorDialog(
    existing: NoteEntity?,
    onDismiss: () -> Unit,
    onSave: (Long, String, String, String, Boolean) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var content by remember { mutableStateOf(existing?.content ?: "") }
    var colorTag by remember { mutableStateOf(existing?.colorTag ?: "SAGE") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "New Note" else "Edit Note") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Write your plan, checklist, or thoughts...") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("SAGE", "HONEY", "SKY", "CORAL").forEach { tag ->
                        FilterChip(
                            selected = colorTag == tag,
                            onClick = { colorTag = tag },
                            label = { Text(tag.lowercase().replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank() || content.isNotBlank(),
                onClick = {
                    onSave(existing?.id ?: 0L, title, content, colorTag, existing?.isPinned ?: false)
                }
            ) {
                Text("Save Note")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
