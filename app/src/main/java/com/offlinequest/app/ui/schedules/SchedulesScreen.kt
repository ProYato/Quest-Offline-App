package com.offlinequest.app.ui.schedules

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import com.offlinequest.app.core.database.RestrictionProfile
import com.offlinequest.app.core.database.ScheduleEntity
import com.offlinequest.app.system.scheduler.ScheduleEvaluator

@Composable
fun SchedulesScreen(
    schedules: List<ScheduleEntity>,
    onBack: () -> Unit,
    onToggleSchedule: (ScheduleEntity) -> Unit,
    onAddSchedule: (
        name: String,
        startH: Int,
        startM: Int,
        endH: Int,
        endM: Int,
        daysMask: Int,
        profile: RestrictionProfile
    ) -> Unit,
    onDeleteSchedule: (ScheduleEntity) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text("Schedules", style = MaterialTheme.typography.headlineMedium)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(26.dp)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add Schedule")
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            items(schedules, key = { it.id }) { schedule ->
                val icon = when (schedule.iconKey) {
                    "moon" -> Icons.Rounded.Bedtime
                    "book" -> Icons.Rounded.Book
                    else -> Icons.Rounded.WbSunny
                }
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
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
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(schedule.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                ScheduleEvaluator.formatDaysSummary(schedule.daysOfWeekMask),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                ScheduleEvaluator.formatTimeRange(schedule) +
                                    if (schedule.isOvernight) " (Overnight)" else "",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { onDeleteSchedule(schedule) }) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = schedule.isEnabled,
                            onCheckedChange = { onToggleSchedule(schedule) }
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Overnight schedules are supported automatically.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var startHour by remember { mutableIntStateOf(22) }
        var endHour by remember { mutableIntStateOf(7) }
        var weekdaysOnly by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("New Focus Schedule") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Schedule Name (e.g. Night Detox)") },
                        singleLine = true
                    )
                    Text("Start Hour: ${ScheduleEvaluator.formatTime(startHour, 0)}")
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(7, 9, 14, 21, 22).forEach { h ->
                            FilterChip(
                                selected = startHour == h,
                                onClick = { startHour = h },
                                label = { Text("${h}:00") }
                            )
                        }
                    }
                    Text("End Hour: ${ScheduleEvaluator.formatTime(endHour, 0)}")
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(6, 7, 12, 17, 23).forEach { h ->
                            FilterChip(
                                selected = endHour == h,
                                onClick = { endHour = h },
                                label = { Text("${h}:00") }
                            )
                        }
                    }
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
                }
            },
            confirmButton = {
                Button(onClick = {
                    val mask = if (weekdaysOnly) 0b0011111 else 0b1111111
                    onAddSchedule(name, startHour, 0, endHour, 0, mask, RestrictionProfile.STANDARD)
                    showAddDialog = false
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}
