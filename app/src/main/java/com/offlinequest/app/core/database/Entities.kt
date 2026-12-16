package com.offlinequest.app.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class QuestCategory {
    FOCUS, OUTDOOR, WORKOUT, WELLNESS, DIGITAL_DETOX, CUSTOM
}

enum class QuestFrequency {
    DAILY, WEEKLY, ONCE
}

enum class QuestVerificationType {
    CHECK, TIMER, PHOTO, STEPS, USAGE_CAP
}

enum class RestrictionProfile {
    GENTLE, STANDARD, STRICT
}

@Entity(tableName = "quests")
data class QuestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subtitle: String,
    val category: QuestCategory,
    val frequency: QuestFrequency,
    val verificationType: QuestVerificationType,
    val targetValue: Int = 1, // e.g., 25 minutes, 2000 steps, 4 glasses, 60 min cap
    val currentProgress: Int = 0,
    val xpReward: Int = 50,
    val coinReward: Int = 20,
    val isCompleted: Boolean = false,
    val lastCompletedEpochDay: Long = 0L,
    val isCustom: Boolean = false,
    val iconKey: String = "leaf"
)

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val activity: String,
    val durationMinutes: Int,
    val restrictionProfile: RestrictionProfile,
    val restrictedPackagesCsv: String,
    val startedAtMillis: Long,
    val endedAtMillis: Long = 0L,
    val completed: Boolean = false,
    val xpEarned: Int = 0,
    val coinsEarned: Int = 0,
    val moodTag: String? = null
)

@Entity(tableName = "schedules")
data class ScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val iconKey: String = "sun",
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int,
    val endMinute: Int,
    val daysOfWeekMask: Int, // Bitmask: bit 0 = Mon .. bit 6 = Sun (0b1111111 = 127)
    val restrictionProfile: RestrictionProfile = RestrictionProfile.STANDARD,
    val restrictedPackagesCsv: String = "",
    val isEnabled: Boolean = true
) {
    val isOvernight: Boolean
        get() = (startHour * 60 + startMinute) > (endHour * 60 + endMinute)
}

@Entity(tableName = "photo_proofs")
data class PhotoProofEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val questId: Long,
    val questTitle: String,
    val filePath: String,
    val caption: String = "",
    val capturedAtMillis: Long
)

@Entity(tableName = "habitat_items")
data class HabitatItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String, // "PLANT", "FURNITURE", "COMPANION"
    val priceCoins: Int,
    val isOwned: Boolean = false,
    val isPlaced: Boolean = false,
    val iconKey: String
)

@Entity(tableName = "app_budgets")
data class AppBudgetEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val dailyLimitMinutes: Int,
    val isEnabled: Boolean = true
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val colorTag: String = "SAGE", // SAGE, HONEY, SKY, CORAL
    val isPinned: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "routine_tasks")
data class RoutineTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val note: String = "",
    val hour: Int,
    val minute: Int,
    val daysOfWeekMask: Int = 0b1111111,
    val notifyWithBot: Boolean = true,
    val isEnabled: Boolean = true,
    val isCompletedToday: Boolean = false,
    val lastCompletedEpochDay: Long = 0L
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val isUser: Boolean,
    val text: String,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "blocked_websites")
data class BlockedWebsiteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val domain: String, // e.g. "youtube.com", "reddit.com"
    val isEnabled: Boolean = true,
    val alwaysBlock: Boolean = true // true = always, false = during Focus/Schedule only
)
