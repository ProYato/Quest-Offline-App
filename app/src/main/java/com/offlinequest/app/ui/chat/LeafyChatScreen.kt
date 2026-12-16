package com.offlinequest.app.ui.chat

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.offlinequest.app.core.database.ChatMessageEntity
import com.offlinequest.app.core.datastore.AiProvider
import com.offlinequest.app.core.datastore.UserPreferences
import com.offlinequest.app.ui.components.CapybaraAvatar
import com.offlinequest.app.ui.components.CapybaraMood

@Composable
fun LeafyChatScreen(
    prefs: UserPreferences,
    messages: List<ChatMessageEntity>,
    isLoading: Boolean,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onSaveToNotes: (title: String, content: String) -> Unit,
    onAddAsQuest: (title: String) -> Unit,
    onClearChat: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val isReady = prefs.aiEnabled && (
        prefs.aiProvider == AiProvider.AUTO_DEFAULT ||
            (prefs.aiProvider == AiProvider.GEMINI && prefs.geminiApiKey.isNotBlank()) ||
            (prefs.aiProvider == AiProvider.OPENAI && prefs.openAiApiKey.isNotBlank())
        )

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            CapybaraAvatar(
                companionName = prefs.selectedCompanion,
                mood = if (isLoading) CapybaraMood.CELEBRATE else CapybaraMood.HAPPY,
                size = 42.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            val strings = com.offlinequest.app.core.i18n.LocalAppStrings.current
            Column(modifier = Modifier.weight(1f)) {
                Text("${prefs.selectedCompanion} ${strings.aiCoachTitle}", style = MaterialTheme.typography.titleLarge)
                Text(
                    if (isReady) {
                        when (prefs.aiProvider) {
                            AiProvider.AUTO_DEFAULT -> "Leafy AI • Ready"
                            AiProvider.GEMINI -> "Gemini • Custom Key"
                            AiProvider.OPENAI -> "OpenAI • Custom Key"
                        }
                    } else "Offline Mode (AI Disabled)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (messages.isNotEmpty()) {
                IconButton(onClick = onClearChat) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear Chat")
                }
            }
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Rounded.Settings, contentDescription = "AI Settings")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (!isReady) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "AI Companion is Optional",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            if (!prefs.aiEnabled) {
                                "Turn on AI Mode in Settings to chat with ${prefs.selectedCompanion}."
                            } else {
                                "AI Mode is ON! Add your ${prefs.aiProvider.name} API key in Settings to start chatting."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onOpenSettings, shape = RoundedCornerShape(24.dp)) {
                            Text("Open AI Settings")
                        }
                    }
                }
            }
            return
        }

        // Chat Messages
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Hey ${prefs.userName}! I'm ${prefs.selectedCompanion} 🌿 Ask me for a custom workout plan, a diet plan, your daily routine, or fun outdoor quests!",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                val isError = !msg.isUser && (msg.text.startsWith("Leafy AI error") || msg.text.startsWith("Gemini error") || msg.text.startsWith("OpenAI error") || msg.text.startsWith("AI request failed"))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (msg.isUser) Alignment.End else Alignment.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 20.dp,
                            topEnd = 20.dp,
                            bottomStart = if (msg.isUser) 20.dp else 6.dp,
                            bottomEnd = if (msg.isUser) 6.dp else 20.dp
                        ),
                        color = when {
                            msg.isUser -> MaterialTheme.colorScheme.primary
                            isError -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.surface
                        },
                        tonalElevation = if (msg.isUser) 0.dp else 1.dp,
                        modifier = if (msg.isUser) {
                            Modifier.widthIn(max = 280.dp)
                        } else {
                            Modifier.fillMaxWidth(0.94f)
                        }
                    ) {
                        if (msg.isUser) {
                            Text(
                                text = msg.text,
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(14.dp)
                            )
                        } else {
                            MarkdownMessageContent(
                                markdown = msg.text,
                                textColor = if (isError) MaterialTheme.colorScheme.onErrorContainer
                                else MaterialTheme.colorScheme.onSurface,
                                accentColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }

                    if (!msg.isUser && !isError) {
                        val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
                        var copied by remember(msg.id) { mutableStateOf(false) }
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            item {
                                AssistChip(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(msg.text))
                                        copied = true
                                    },
                                    label = { Text(if (copied) "✓ Copied" else "📋 Copy") }
                                )
                            }
                            item {
                                AssistChip(
                                    onClick = {
                                        val cleanTitle = msg.text.lineSequence()
                                            .firstOrNull { it.isNotBlank() }
                                            ?.replace(Regex("[#*`]+"), "")
                                            ?.trim()
                                            ?.take(36) ?: "Leafy AI Plan"
                                        onSaveToNotes(cleanTitle, msg.text.replace(Regex("[#*`]+"), ""))
                                    },
                                    label = { Text("📌 Save to Notes") }
                                )
                            }
                            item {
                                AssistChip(
                                    onClick = {
                                        val cleanTitle = msg.text.lineSequence()
                                            .firstOrNull { it.isNotBlank() }
                                            ?.replace(Regex("[#*`]+"), "")
                                            ?.trim()
                                            ?.take(42) ?: "AI Wellness Quest"
                                        onAddAsQuest(cleanTitle)
                                    },
                                    label = { Text("➕ Add Quest") }
                                )
                            }
                        }
                    }
                }
            }

            if (isLoading) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("${prefs.selectedCompanion} is thinking...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // Quick Prompt Chips (Workout, Diet, Routine, Quests)
        val prompts = listOf(
            "🏋️ Custom workout plan for me" to "Create a personalized 15-20 min home/park workout plan for my age, goals, and preferred time.",
            "🥗 Diet plan for my goal" to "Create a simple, practical daily diet & hydration plan that matches my workout and goals.",
            "📅 Plan my daily routine" to "Build a balanced daily offline routine around my preferred time with focus blocks and breaks.",
            "🌿 Fun park quests" to "Suggest 3 fun outdoor 'touch some grass' quests I can do today.",
            "📵 Stop doomscrolling" to "Give me a quick mindset reset and 10-minute action to stop scrolling right now."
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 6.dp)
        ) {
            items(prompts) { (label, fullPrompt) ->
                AssistChip(
                    onClick = { onSendMessage(fullPrompt) },
                    label = { Text(label) }
                )
            }
        }

        // Input Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text(com.offlinequest.app.core.i18n.LocalAppStrings.current.askAnything) },
                shape = RoundedCornerShape(24.dp),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    val toSend = input
                    input = ""
                    onSendMessage(toSend)
                },
                enabled = input.isNotBlank() && !isLoading,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "Send",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Composable
private fun MarkdownMessageContent(
    markdown: String,
    textColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val lines = remember(markdown) { markdown.lines() }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        lines.forEach { rawLine ->
            val line = rawLine.trim()
            when {
                line.isEmpty() -> Spacer(modifier = Modifier.height(2.dp))
                line == "---" || line == "***" || line.matches(Regex("^\\|?[-:\\s|]+\\|?$")) -> {
                    HorizontalDivider(
                        color = textColor.copy(alpha = 0.14f),
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
                line.startsWith("### ") || line.startsWith("## ") || line.startsWith("# ") -> {
                    val headingText = line.replace(Regex("^#{1,3}\\s*"), "")
                    Text(
                        text = parseInlineMarkdown(headingText),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                line.startsWith("|") && line.endsWith("|") -> {
                    val cells = line.split("|")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                    if (cells.isNotEmpty()) {
                        val formatted = cells.joinToString("  •  ")
                        Text(
                            text = parseInlineMarkdown(formatted),
                            style = MaterialTheme.typography.bodyMedium,
                            color = textColor
                        )
                    }
                }
                line.startsWith("- ") || line.startsWith("* ") -> {
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = parseInlineMarkdown(line.drop(2)),
                            style = MaterialTheme.typography.bodyLarge,
                            color = textColor
                        )
                    }
                }
                else -> {
                    Text(
                        text = parseInlineMarkdown(line),
                        style = MaterialTheme.typography.bodyLarge,
                        color = textColor
                    )
                }
            }
        }
    }
}

private fun parseInlineMarkdown(text: String): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < text.length) {
        when {
            text.startsWith("**", i) -> {
                val end = text.indexOf("**", i + 2)
                if (end != -1) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(text.substring(i + 2, end))
                    }
                    i = end + 2
                } else {
                    append(text[i])
                    i++
                }
            }
            text[i] == '*' -> {
                val end = text.indexOf('*', i + 1)
                if (end != -1) {
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                        append(text.substring(i + 1, end))
                    }
                    i = end + 1
                } else {
                    append(text[i])
                    i++
                }
            }
            text[i] == '`' -> {
                val end = text.indexOf('`', i + 1)
                if (end != -1) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Medium)) {
                        append(text.substring(i + 1, end))
                    }
                    i = end + 1
                } else {
                    append(text[i])
                    i++
                }
            }
            else -> {
                append(text[i])
                i++
            }
        }
    }
}
