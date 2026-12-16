package com.offlinequest.app.core.datastore

import org.junit.Assert.assertEquals
import org.junit.Test

class UserPreferencesTest {

    @Test
    fun levelAndMultiplierCalculations_areAccurate() {
        val prefs = UserPreferences(totalXp = 650, currentStreak = 7)
        assertEquals(3, prefs.level)
        assertEquals(50, prefs.xpInCurrentLevel)
        assertEquals(1.5f, prefs.streakMultiplier, 0.001f)

        val highStreak = UserPreferences(totalXp = 240, currentStreak = 14)
        assertEquals(1, highStreak.level)
        assertEquals(2.0f, highStreak.streakMultiplier, 0.001f)
    }
}
