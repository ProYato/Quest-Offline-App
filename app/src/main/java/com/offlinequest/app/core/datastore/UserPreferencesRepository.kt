package com.offlinequest.app.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.offlinequest.app.core.theme.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "offline_quest_prefs")

enum class AiProvider { AUTO_DEFAULT, GEMINI, OPENAI }

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val userName: String = "Explorer",
    val userAge: String = "",
    val userGoalsCsv: String = "",
    val userFeelingsCsv: String = "",
    val preferredQuestTime: String = "Evening",
    val dailyGoalHours: Int = 5,
    val selectedCompanion: String = "Leafy",
    val totalXp: Int = 240,
    val leafCoins: Int = 180,
    val currentStreak: Int = 3,
    val bestStreak: Int = 3,
    val lastActiveEpochDay: Long = 0L,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val notificationsEnabled: Boolean = true,
    val quietHoursStartHour: Int = 22,
    val quietHoursEndHour: Int = 7,
    val simulatedStepsOffset: Int = 0,
    val isProUnlocked: Boolean = false,
    val aiEnabled: Boolean = true,
    val aiProvider: AiProvider = AiProvider.AUTO_DEFAULT,
    val geminiApiKey: String = "",
    val openAiApiKey: String = "",
    val blockShortsReels: Boolean = false,
    val appLanguage: String = "English"
) {
    val level: Int
        get() = (totalXp / 300) + 1

    val xpInCurrentLevel: Int
        get() = totalXp % 300

    val xpForNextLevel: Int
        get() = 300

    val streakMultiplier: Float
        get() = when {
            currentStreak >= 14 -> 2.0f
            currentStreak >= 7 -> 1.5f
            currentStreak >= 3 -> 1.2f
            else -> 1.0f
        }
}

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val USER_NAME = stringPreferencesKey("user_name")
        val DAILY_GOAL_HOURS = intPreferencesKey("daily_goal_hours")
        val SELECTED_COMPANION = stringPreferencesKey("selected_companion")
        val TOTAL_XP = intPreferencesKey("total_xp")
        val LEAF_COINS = intPreferencesKey("leaf_coins")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val BEST_STREAK = intPreferencesKey("best_streak")
        val LAST_ACTIVE_EPOCH_DAY = longPreferencesKey("last_active_epoch_day")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val QUIET_START = intPreferencesKey("quiet_start")
        val QUIET_END = intPreferencesKey("quiet_end")
        val SIMULATED_STEPS = intPreferencesKey("simulated_steps")
        val PRO_UNLOCKED = booleanPreferencesKey("pro_unlocked")
        val AI_ENABLED = booleanPreferencesKey("ai_enabled")
        val AI_PROVIDER = stringPreferencesKey("ai_provider")
        val GEMINI_API_KEY = stringPreferencesKey("gemini_api_key")
        val OPENAI_API_KEY = stringPreferencesKey("openai_api_key")
        val USER_AGE = stringPreferencesKey("user_age")
        val USER_GOALS = stringPreferencesKey("user_goals")
        val USER_FEELINGS = stringPreferencesKey("user_feelings")
        val PREFERRED_TIME = stringPreferencesKey("preferred_time")
        val BLOCK_SHORTS_REELS = booleanPreferencesKey("block_shorts_reels")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            userName = prefs[Keys.USER_NAME] ?: "Explorer",
            userAge = prefs[Keys.USER_AGE] ?: "",
            userGoalsCsv = prefs[Keys.USER_GOALS] ?: "",
            userFeelingsCsv = prefs[Keys.USER_FEELINGS] ?: "",
            preferredQuestTime = prefs[Keys.PREFERRED_TIME] ?: "Evening",
            dailyGoalHours = prefs[Keys.DAILY_GOAL_HOURS] ?: 5,
            selectedCompanion = prefs[Keys.SELECTED_COMPANION] ?: "Leafy",
            totalXp = prefs[Keys.TOTAL_XP] ?: 240,
            leafCoins = prefs[Keys.LEAF_COINS] ?: 180,
            currentStreak = prefs[Keys.CURRENT_STREAK] ?: 3,
            bestStreak = prefs[Keys.BEST_STREAK] ?: 3,
            lastActiveEpochDay = prefs[Keys.LAST_ACTIVE_EPOCH_DAY] ?: 0L,
            themeMode = prefs[Keys.THEME_MODE]?.let {
                runCatching { ThemeMode.valueOf(it) }.getOrNull()
            } ?: ThemeMode.LIGHT,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            quietHoursStartHour = prefs[Keys.QUIET_START] ?: 22,
            quietHoursEndHour = prefs[Keys.QUIET_END] ?: 7,
            simulatedStepsOffset = prefs[Keys.SIMULATED_STEPS] ?: 0,
            isProUnlocked = prefs[Keys.PRO_UNLOCKED] ?: false,
            aiEnabled = prefs[Keys.AI_ENABLED] ?: true,
            aiProvider = prefs[Keys.AI_PROVIDER]?.let {
                runCatching { AiProvider.valueOf(it) }.getOrNull()
            } ?: AiProvider.AUTO_DEFAULT,
            geminiApiKey = prefs[Keys.GEMINI_API_KEY] ?: "",
            openAiApiKey = prefs[Keys.OPENAI_API_KEY] ?: "",
            blockShortsReels = prefs[Keys.BLOCK_SHORTS_REELS] ?: false,
            appLanguage = prefs[Keys.APP_LANGUAGE] ?: "English"
        )
    }

    suspend fun completeOnboarding(
        userName: String,
        userAge: String,
        goals: Set<String>,
        feelings: Set<String>,
        preferredTime: String,
        dailyGoalHours: Int,
        companion: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = true
            prefs[Keys.USER_NAME] = userName.trim().ifEmpty { "Explorer" }
            prefs[Keys.USER_AGE] = userAge.trim()
            prefs[Keys.USER_GOALS] = goals.joinToString(", ")
            prefs[Keys.USER_FEELINGS] = feelings.joinToString(", ")
            prefs[Keys.PREFERRED_TIME] = preferredTime
            prefs[Keys.DAILY_GOAL_HOURS] = dailyGoalHours
            prefs[Keys.SELECTED_COMPANION] = companion
        }
    }

    suspend fun setDailyGoalHours(hours: Int) {
        context.dataStore.edit { it[Keys.DAILY_GOAL_HOURS] = hours.coerceIn(1, 12) }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = name.ifBlank { "Explorer" } }
    }

    suspend fun setSelectedCompanion(name: String) {
        context.dataStore.edit { it[Keys.SELECTED_COMPANION] = name }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setProUnlocked(unlocked: Boolean) {
        context.dataStore.edit { it[Keys.PRO_UNLOCKED] = unlocked }
    }

    suspend fun setAiEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AI_ENABLED] = enabled }
    }

    suspend fun setAiProvider(provider: AiProvider) {
        context.dataStore.edit { it[Keys.AI_PROVIDER] = provider.name }
    }

    suspend fun setGeminiApiKey(key: String) {
        context.dataStore.edit { it[Keys.GEMINI_API_KEY] = key.trim() }
    }

    suspend fun setOpenAiApiKey(key: String) {
        context.dataStore.edit { it[Keys.OPENAI_API_KEY] = key.trim() }
    }

    suspend fun setBlockShortsReels(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BLOCK_SHORTS_REELS] = enabled }
    }

    suspend fun setAppLanguage(language: String) {
        context.dataStore.edit { it[Keys.APP_LANGUAGE] = language }
    }

    suspend fun addRewards(baseXp: Int, baseCoins: Int) {
        val today = LocalDate.now().toEpochDay()
        context.dataStore.edit { prefs ->
            val currentStreak = prefs[Keys.CURRENT_STREAK] ?: 1
            val lastDay = prefs[Keys.LAST_ACTIVE_EPOCH_DAY] ?: 0L
            val newStreak = when {
                lastDay == today -> currentStreak
                lastDay == today - 1 -> currentStreak + 1
                else -> 1
            }
            val multiplier = when {
                newStreak >= 14 -> 2.0f
                newStreak >= 7 -> 1.5f
                newStreak >= 3 -> 1.2f
                else -> 1.0f
            }
            val finalXp = (baseXp * multiplier).toInt()
            val finalCoins = (baseCoins * multiplier).toInt()
            prefs[Keys.TOTAL_XP] = (prefs[Keys.TOTAL_XP] ?: 240) + finalXp
            prefs[Keys.LEAF_COINS] = (prefs[Keys.LEAF_COINS] ?: 180) + finalCoins
            prefs[Keys.CURRENT_STREAK] = newStreak
            prefs[Keys.BEST_STREAK] = maxOf(prefs[Keys.BEST_STREAK] ?: newStreak, newStreak)
            prefs[Keys.LAST_ACTIVE_EPOCH_DAY] = today
        }
    }

    suspend fun spendCoins(amount: Int): Boolean {
        var success = false
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.LEAF_COINS] ?: 0
            if (current >= amount) {
                prefs[Keys.LEAF_COINS] = current - amount
                success = true
            }
        }
        return success
    }

    suspend fun addSimulatedSteps(delta: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SIMULATED_STEPS] = (prefs[Keys.SIMULATED_STEPS] ?: 0) + delta
        }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}
