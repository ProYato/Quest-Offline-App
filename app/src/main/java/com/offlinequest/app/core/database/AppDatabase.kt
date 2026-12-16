package com.offlinequest.app.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        QuestEntity::class,
        FocusSessionEntity::class,
        ScheduleEntity::class,
        PhotoProofEntity::class,
        HabitatItemEntity::class,
        AppBudgetEntity::class,
        NoteEntity::class,
        RoutineTaskEntity::class,
        ChatMessageEntity::class,
        BlockedWebsiteEntity::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun questDao(): QuestDao
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun photoProofDao(): PhotoProofDao
    abstract fun habitatDao(): HabitatDao
    abstract fun appBudgetDao(): AppBudgetDao
    abstract fun noteDao(): NoteDao
    abstract fun routineTaskDao(): RoutineTaskDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun blockedWebsiteDao(): BlockedWebsiteDao

    companion object {
        const val DB_NAME = "offline_quest.db"

        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, DB_NAME)
                .fallbackToDestructiveMigration()
                .build()
    }
}

object SeedData {
    val defaultQuests = listOf(
        QuestEntity(
            title = "Focus for 25 minutes",
            subtitle = "Complete a distraction-free focus session",
            category = QuestCategory.FOCUS,
            frequency = QuestFrequency.DAILY,
            verificationType = QuestVerificationType.TIMER,
            targetValue = 25,
            xpReward = 100,
            coinReward = 35,
            iconKey = "timer"
        ),
        QuestEntity(
            title = "Touch Some Grass",
            subtitle = "Go outside to a park or garden & snap a photo proof",
            category = QuestCategory.OUTDOOR,
            frequency = QuestFrequency.DAILY,
            verificationType = QuestVerificationType.PHOTO,
            targetValue = 1,
            xpReward = 120,
            coinReward = 45,
            iconKey = "grass"
        ),
        QuestEntity(
            title = "Park Walk (2,000 Steps)",
            subtitle = "Take a refreshing offline walk outdoors",
            category = QuestCategory.OUTDOOR,
            frequency = QuestFrequency.DAILY,
            verificationType = QuestVerificationType.STEPS,
            targetValue = 2000,
            xpReward = 110,
            coinReward = 40,
            iconKey = "walk"
        ),
        QuestEntity(
            title = "Daily Quick Workout",
            subtitle = "10 min pushups, squats, or stretching",
            category = QuestCategory.WORKOUT,
            frequency = QuestFrequency.DAILY,
            verificationType = QuestVerificationType.TIMER,
            targetValue = 10,
            xpReward = 90,
            coinReward = 30,
            iconKey = "workout"
        ),
        QuestEntity(
            title = "Read for 15 minutes",
            subtitle = "Offline book or article reading",
            category = QuestCategory.WELLNESS,
            frequency = QuestFrequency.DAILY,
            verificationType = QuestVerificationType.TIMER,
            targetValue = 15,
            xpReward = 60,
            coinReward = 25,
            iconKey = "book"
        ),
        QuestEntity(
            title = "Hydration Check-in",
            subtitle = "Log 6 glasses of water today",
            category = QuestCategory.WELLNESS,
            frequency = QuestFrequency.DAILY,
            verificationType = QuestVerificationType.CHECK,
            targetValue = 6,
            xpReward = 50,
            coinReward = 20,
            iconKey = "water"
        ),
        QuestEntity(
            title = "Keep social apps under 1h",
            subtitle = "Daily digital detox limit",
            category = QuestCategory.DIGITAL_DETOX,
            frequency = QuestFrequency.DAILY,
            verificationType = QuestVerificationType.USAGE_CAP,
            targetValue = 60,
            xpReward = 85,
            coinReward = 30,
            iconKey = "shield"
        ),
        QuestEntity(
            title = "Eye Rest (20-20-20)",
            subtitle = "Look 20 ft away for 20 seconds",
            category = QuestCategory.WELLNESS,
            frequency = QuestFrequency.DAILY,
            verificationType = QuestVerificationType.CHECK,
            targetValue = 1,
            xpReward = 40,
            coinReward = 15,
            iconKey = "eye"
        ),
        QuestEntity(
            title = "Complete 3 focus sessions",
            subtitle = "Weekly deep work milestone",
            category = QuestCategory.FOCUS,
            frequency = QuestFrequency.WEEKLY,
            verificationType = QuestVerificationType.CHECK,
            targetValue = 3,
            xpReward = 200,
            coinReward = 80,
            iconKey = "star"
        ),
        QuestEntity(
            title = "3 Outdoor Photo Adventures",
            subtitle = "Capture 3 nature moments this week",
            category = QuestCategory.OUTDOOR,
            frequency = QuestFrequency.WEEKLY,
            verificationType = QuestVerificationType.CHECK,
            targetValue = 3,
            xpReward = 250,
            coinReward = 100,
            iconKey = "camera"
        )
    )

    val defaultSchedules = listOf(
        ScheduleEntity(
            name = "Morning Focus",
            iconKey = "sun",
            startHour = 7,
            startMinute = 0,
            endHour = 9,
            endMinute = 0,
            daysOfWeekMask = 0b0011111, // Mon–Fri
            restrictionProfile = RestrictionProfile.STANDARD,
            isEnabled = true
        ),
        ScheduleEntity(
            name = "Evening Digital Detox",
            iconKey = "moon",
            startHour = 21,
            startMinute = 0,
            endHour = 23,
            endMinute = 0,
            daysOfWeekMask = 0b1111111, // Daily
            restrictionProfile = RestrictionProfile.STANDARD,
            isEnabled = true
        ),
        ScheduleEntity(
            name = "Study Time",
            iconKey = "book",
            startHour = 10,
            startMinute = 0,
            endHour = 12,
            endMinute = 0,
            daysOfWeekMask = 0b1100000, // Sat–Sun
            restrictionProfile = RestrictionProfile.GENTLE,
            isEnabled = false
        )
    )

    val defaultHabitatItems = listOf(
        HabitatItemEntity("plant", "Sprout Fern", "PLANT", 100, isOwned = true, isPlaced = true, iconKey = "plant"),
        HabitatItemEntity("bench", "Wooden Bench", "FURNITURE", 200, isOwned = false, isPlaced = false, iconKey = "bench"),
        HabitatItemEntity("lamp", "Cozy Lantern", "FURNITURE", 300, isOwned = false, isPlaced = false, iconKey = "lamp"),
        HabitatItemEntity("yuzu", "Yuzu Citrus Tub", "FURNITURE", 450, isOwned = false, isPlaced = false, iconKey = "yuzu"),
        HabitatItemEntity("pond", "Lotus Pond", "PLANT", 500, isOwned = false, isPlaced = false, iconKey = "pond"),
        HabitatItemEntity("sunny", "Sunny Capybara", "COMPANION", 600, isOwned = false, isPlaced = false, iconKey = "sunny")
    )
}
