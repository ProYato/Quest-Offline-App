package com.offlinequest.app.ui.blocker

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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.offlinequest.app.core.database.AppBudgetEntity
import com.offlinequest.app.core.database.BlockedWebsiteEntity

@Composable
fun BlockerHubScreen(
    websites: List<BlockedWebsiteEntity>,
    appBudgets: List<AppBudgetEntity>,
    blockShortsReels: Boolean,
    onBack: () -> Unit,
    onToggleShortsReels: (Boolean) -> Unit,
    onToggleWebsite: (BlockedWebsiteEntity) -> Unit,
    onToggleWebsiteMode: (BlockedWebsiteEntity) -> Unit,
    onAddWebsite: (domain: String, alwaysBlock: Boolean) -> Unit,
    onDeleteWebsite: (BlockedWebsiteEntity) -> Unit,
    onDeleteBudget: (AppBudgetEntity) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Website")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 84.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Column {
                        Text(
                            com.offlinequest.app.core.i18n.LocalAppStrings.current.websiteBlockerTitle,
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            "Block distracting sites in Chrome, Brave, Edge & more",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Shorts & Reels Blocker Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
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
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.SlowMotionVideo,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Block Shorts & Reels", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "Auto-blocks YouTube Shorts & Instagram Reels",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = blockShortsReels, onCheckedChange = onToggleShortsReels)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Blocked Websites", style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Custom Website")
                    }
                }
            }

            items(websites, key = { it.id }) { site ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WebsiteBrandIcon(domain = site.domain)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(site.domain, style = MaterialTheme.typography.titleMedium)
                            TextButton(
                                onClick = { onToggleWebsiteMode(site) },
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(
                                    if (site.alwaysBlock) "Mode: Always Blocked (Tap to change)"
                                    else "Mode: Focus / Schedule Only",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                        IconButton(onClick = { onDeleteWebsite(site) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete")
                        }
                        Switch(checked = site.isEnabled, onCheckedChange = { onToggleWebsite(site) })
                    }
                }
            }

            if (appBudgets.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("App Daily Limits", style = MaterialTheme.typography.titleMedium)
                }
                items(appBudgets, key = { it.packageName }) { budget ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(budget.appName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Daily cap: ${budget.dailyLimitMinutes} min",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteBudget(budget) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove Limit")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var domainInput by remember { mutableStateOf("") }
        var alwaysBlock by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Block a Website") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = domainInput,
                        onValueChange = { domainInput = it },
                        label = { Text("Domain (e.g. youtube.com)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = alwaysBlock,
                            onClick = { alwaysBlock = true },
                            label = { Text("Always") }
                        )
                        FilterChip(
                            selected = !alwaysBlock,
                            onClick = { alwaysBlock = false },
                            label = { Text("Focus Only") }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = domainInput.isNotBlank(),
                    onClick = {
                        onAddWebsite(domainInput, alwaysBlock)
                        showAddDialog = false
                    }
                ) {
                    Text("Add Website")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun WebsiteBrandIcon(domain: String) {
    val d = domain.lowercase()
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier.size(40.dp),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.size(40.dp)) {
            val w = size.width
            val h = size.height
            when {
                d.contains("youtube") -> {
                    drawRoundRect(
                        color = androidx.compose.ui.graphics.Color(0xFFFF0000),
                        size = size,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx(), 12.dp.toPx())
                    )
                    val playPath = androidx.compose.ui.graphics.Path().apply {
                        moveTo(w * 0.40f, h * 0.30f)
                        lineTo(w * 0.72f, h * 0.50f)
                        lineTo(w * 0.40f, h * 0.70f)
                        close()
                    }
                    drawPath(playPath, color = androidx.compose.ui.graphics.Color.White)
                }
                d.contains("instagram") -> {
                    drawRoundRect(
                        brush = androidx.compose.ui.graphics.Brush.linearGradient(
                            listOf(
                                androidx.compose.ui.graphics.Color(0xFFF58529),
                                androidx.compose.ui.graphics.Color(0xFFDD2A7B),
                                androidx.compose.ui.graphics.Color(0xFF8134AF)
                            )
                        ),
                        size = size,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx(), 12.dp.toPx())
                    )
                    drawRoundRect(
                        color = androidx.compose.ui.graphics.Color.White,
                        topLeft = androidx.compose.ui.geometry.Offset(w * 0.22f, h * 0.22f),
                        size = androidx.compose.ui.geometry.Size(w * 0.56f, h * 0.56f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(7.dp.toPx(), 7.dp.toPx()),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.4.dp.toPx())
                    )
                    drawCircle(
                        color = androidx.compose.ui.graphics.Color.White,
                        radius = w * 0.13f,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.2.dp.toPx())
                    )
                }
                d.contains("reddit") -> {
                    drawCircle(color = androidx.compose.ui.graphics.Color(0xFFFF4500))
                    drawCircle(
                        color = androidx.compose.ui.graphics.Color.White,
                        radius = w * 0.26f,
                        center = androidx.compose.ui.geometry.Offset(w * 0.50f, h * 0.56f)
                    )
                    drawCircle(
                        color = androidx.compose.ui.graphics.Color(0xFFFF4500),
                        radius = w * 0.055f,
                        center = androidx.compose.ui.geometry.Offset(w * 0.41f, h * 0.54f)
                    )
                    drawCircle(
                        color = androidx.compose.ui.graphics.Color(0xFFFF4500),
                        radius = w * 0.055f,
                        center = androidx.compose.ui.geometry.Offset(w * 0.59f, h * 0.54f)
                    )
                }
                d.contains("x.com") || d.contains("twitter") -> {
                    drawRoundRect(
                        color = androidx.compose.ui.graphics.Color(0xFF14171A),
                        size = size,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx(), 12.dp.toPx())
                    )
                    drawLine(
                        color = androidx.compose.ui.graphics.Color.White,
                        start = androidx.compose.ui.geometry.Offset(w * 0.28f, h * 0.28f),
                        end = androidx.compose.ui.geometry.Offset(w * 0.72f, h * 0.72f),
                        strokeWidth = 3.dp.toPx(),
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                    drawLine(
                        color = androidx.compose.ui.graphics.Color.White,
                        start = androidx.compose.ui.geometry.Offset(w * 0.72f, h * 0.28f),
                        end = androidx.compose.ui.geometry.Offset(w * 0.28f, h * 0.72f),
                        strokeWidth = 3.dp.toPx(),
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                }
                d.contains("facebook") -> {
                    drawCircle(color = androidx.compose.ui.graphics.Color(0xFF1877F2))
                }
                else -> {
                    drawCircle(color = primary.copy(alpha = 0.16f))
                }
            }
        }
        if (d.contains("facebook")) {
            Text(
                text = "f",
                color = androidx.compose.ui.graphics.Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
        } else if (!d.contains("youtube") && !d.contains("instagram") && !d.contains("reddit") && !d.contains("x.com") && !d.contains("twitter")) {
            Icon(
                Icons.Rounded.Language,
                contentDescription = null,
                tint = primary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
