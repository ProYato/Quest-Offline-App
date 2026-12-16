package com.offlinequest.app.system.blocker

import com.offlinequest.app.core.database.RestrictionProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

data class ActiveFocusState(
    val isActive: Boolean = false,
    val isPaused: Boolean = false,
    val isCompleted: Boolean = false,
    val sessionId: Long = 0L,
    val activityName: String = "Study",
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val restrictionProfile: RestrictionProfile = RestrictionProfile.STANDARD,
    val restrictedPackages: Set<String> = emptySet(),
    val xpReward: Int = 100,
    val coinsReward: Int = 35
) {
    val progress: Float
        get() = if (totalSeconds > 0) 1f - (remainingSeconds.toFloat() / totalSeconds.toFloat()) else 0f
}

@Singleton
class FocusStateHolder @Inject constructor() {
    private val _state = MutableStateFlow(ActiveFocusState())
    val state: StateFlow<ActiveFocusState> = _state.asStateFlow()

    // Temporary snooze map: packageName -> epochMillis until snooze expires
    private val snoozedUntil = mutableMapOf<String, Long>()

    fun startSession(
        sessionId: Long,
        activityName: String,
        durationMinutes: Int,
        profile: RestrictionProfile,
        restrictedPackages: Set<String>
    ) {
        val totalSecs = durationMinutes * 60
        snoozedUntil.clear()
        _state.value = ActiveFocusState(
            isActive = true,
            isPaused = false,
            isCompleted = false,
            sessionId = sessionId,
            activityName = activityName,
            totalSeconds = totalSecs,
            remainingSeconds = totalSecs,
            restrictionProfile = profile,
            restrictedPackages = restrictedPackages,
            xpReward = (durationMinutes * 4).coerceAtLeast(30),
            coinsReward = (durationMinutes * 1.4f).toInt().coerceAtLeast(15)
        )
    }

    fun tickOneSecond(): Boolean {
        var finishedNow = false
        _state.update { current ->
            if (!current.isActive || current.isPaused) return@update current
            val next = (current.remainingSeconds - 1).coerceAtLeast(0)
            if (next == 0) {
                finishedNow = true
                current.copy(
                    isActive = false,
                    isCompleted = true,
                    remainingSeconds = 0
                )
            } else {
                current.copy(remainingSeconds = next)
            }
        }
        return finishedNow
    }

    fun togglePause() {
        _state.update { if (it.isActive) it.copy(isPaused = !it.isPaused) else it }
    }

    fun stopSessionEarly() {
        snoozedUntil.clear()
        _state.value = ActiveFocusState()
    }

    fun acknowledgeCompletion() {
        _state.value = ActiveFocusState()
    }

    fun snoozePackage(packageName: String, durationMillis: Long) {
        snoozedUntil[packageName] = System.currentTimeMillis() + durationMillis
    }

    fun isPackageSnoozed(packageName: String): Boolean {
        val until = snoozedUntil[packageName] ?: return false
        if (System.currentTimeMillis() > until) {
            snoozedUntil.remove(packageName)
            return false
        }
        return true
    }
}
