package com.offlinequest.app.core.content

import java.time.LocalDate

object MindsetQuotes {

    val homeNudges = listOf(
        "You don't rise to your goals; you fall to the level of your daily habits.",
        "Every 10 minutes off-screen strengthens your focus muscle.",
        "Real dopamine comes from movement, sunlight, and finishing what you started.",
        "Your attention is your most valuable currency. Spend it where it matters.",
        "Small daily wins compound into an unshakeable life."
    )

    val questPrompts = listOf(
        "Action creates motivation — start with just 2 minutes.",
        "If you actually want to level up your real life, prove it with one small quest today.",
        "Discipline is choosing what you want most over what you want right now.",
        "Touch grass, move your body, clear your mind — your future self is watching."
    )

    val blockerReflections = listOf(
        "Pause. Are you opening this intentionally, or on autopilot?",
        "The urge to check your phone peaks in 90 seconds, then fades. Stay with it.",
        "Boredom is not an emergency — it's the doorway to focus and creativity.",
        "Future-you is grateful for every mindless scroll you skip right now."
    )

    val focusCompletionMessages = listOf(
        "You just proved to your brain that YOU are in control, not the algorithm.",
        "Focus is a superpower in a distracted world. You just leveled it up.",
        "One distraction resisted = one vote cast for the person you're becoming."
    )

    fun dailyHomeNudge(): String {
        val idx = (LocalDate.now().toEpochDay() % homeNudges.size).toInt()
        return homeNudges[idx]
    }

    fun dailyQuestPrompt(): String {
        val idx = (LocalDate.now().toEpochDay() % questPrompts.size).toInt()
        return questPrompts[idx]
    }

    fun randomBlockerReflection(): String = blockerReflections.random()

    fun randomCompletionMessage(): String = focusCompletionMessages.random()
}
