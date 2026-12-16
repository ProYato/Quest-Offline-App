package com.offlinequest.app.ui.companion

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.offlinequest.app.core.database.HabitatItemEntity
import com.offlinequest.app.core.datastore.UserPreferences
import com.offlinequest.app.core.theme.HoneyGold
import com.offlinequest.app.core.theme.SproutGreen
import com.offlinequest.app.ui.components.CapybaraAvatar
import com.offlinequest.app.ui.components.CapybaraMood
import java.time.LocalTime

@Composable
fun CompanionScreen(
    prefs: UserPreferences,
    habitatItems: List<HabitatItemEntity>,
    onBuyOrToggleItem: (HabitatItemEntity) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Habitat", "Items", "Evolution")
    var petReaction by remember { mutableStateOf(false) }

    val hour = LocalTime.now().hour
    val skyColors = when {
        hour in 6..16 -> listOf(Color(0xFFDDF0E1), Color(0xFFF3F6EA))
        hour in 17..19 -> listOf(Color(0xFFF4D8B8), Color(0xFFE7EDE0))
        else -> listOf(Color(0xFF1A2D22), Color(0xFF284233))
    }

    val placedItems = habitatItems.filter { it.isOwned && it.isPlaced && it.category != "COMPANION" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        // Header with Level & Leaf Coins
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(prefs.selectedCompanion, style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Level ${prefs.level} • ${prefs.xpInCurrentLevel} / ${prefs.xpForNextLevel} XP",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.MonetizationOn,
                        contentDescription = null,
                        tint = HoneyGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${prefs.leafCoins}", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { prefs.xpInCurrentLevel / prefs.xpForNextLevel.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(6.dp)),
            color = MaterialTheme.colorScheme.primary,
            strokeCap = StrokeCap.Round
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Interactive Habitat Stage
        Surface(
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(skyColors))
                    .padding(16.dp)
            ) {
                // Placed decor badges
                Row(
                    modifier = Modifier.align(Alignment.TopStart),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    placedItems.forEach { item ->
                        val emoji = when (item.iconKey) {
                            "plant" -> "🪴"
                            "bench" -> "🪑"
                            "lamp" -> "🏮"
                            "yuzu" -> "🍊"
                            "pond" -> "🪷"
                            else -> "🌿"
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                        ) {
                            Text(
                                text = "$emoji ${item.name}",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.align(Alignment.BottomCenter),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedVisibility(visible = petReaction) {
                        Text(
                            text = "💚 Happy squeak!",
                            style = MaterialTheme.typography.labelLarge,
                            color = SproutGreen
                        )
                    }
                    CapybaraAvatar(
                        companionName = prefs.selectedCompanion,
                        mood = if (petReaction) CapybaraMood.CELEBRATE else CapybaraMood.HAPPY,
                        size = 140.dp,
                        interactive = true,
                        onPet = { petReaction = !petReaction }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (selectedTab) {
            0, 1 -> {
                val displayItems = if (selectedTab == 0) {
                    habitatItems.filter { it.category != "COMPANION" }
                } else habitatItems

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(displayItems, key = { it.id }) { item ->
                        val emoji = when (item.iconKey) {
                            "plant" -> "🪴"
                            "bench" -> "🪑"
                            "lamp" -> "🏮"
                            "yuzu" -> "🍊"
                            "pond" -> "🪷"
                            "sunny" -> "☀️"
                            else -> "🌿"
                        }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(emoji, fontSize = 32.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(item.name, style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(6.dp))
                                Button(
                                    onClick = { onBuyOrToggleItem(item) },
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (item.isOwned) {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            if (item.category == "COMPANION") "Select"
                                            else if (item.isPlaced) "Placed" else "Place"
                                        )
                                    } else {
                                        Icon(
                                            Icons.Rounded.Lock,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("${item.priceCoins}")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                val stages = listOf(
                    Triple(1, "Sprout Capybara", "Levels 1 – 3 • Curious explorer"),
                    Triple(4, "Forest Guardian", "Levels 4 – 7 • Calm & focused"),
                    Triple(8, "Zen Master Capy", "Levels 8+ • Unshakeable peace")
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    stages.forEach { (reqLevel, title, desc) ->
                        val unlocked = prefs.level >= reqLevel
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (unlocked) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        desc,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    if (unlocked) "Unlocked ✓" else "Lv $reqLevel",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (unlocked) SproutGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
