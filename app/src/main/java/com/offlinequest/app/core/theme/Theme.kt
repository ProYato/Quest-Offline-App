package com.offlinequest.app.core.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = SagePrimary,
    onPrimary = Color.White,
    primaryContainer = SageContainer,
    onPrimaryContainer = TextPrimaryLight,
    secondary = HoneyGold,
    onSecondary = TextPrimaryLight,
    secondaryContainer = HoneyContainer,
    onSecondaryContainer = TextPrimaryLight,
    tertiary = SproutGreen,
    onTertiary = Color.White,
    background = CreamBackground,
    onBackground = TextPrimaryLight,
    surface = CreamSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = SageSurfaceVariant,
    onSurfaceVariant = TextMutedLight,
    outline = DividerLight,
    error = SoftCoral,
    errorContainer = SoftCoralContainer
)

private val DarkColors = darkColorScheme(
    primary = ForestMintPrimary,
    onPrimary = ForestNightBackground,
    primaryContainer = ForestMintContainer,
    onPrimaryContainer = TextPrimaryDark,
    secondary = HoneyGold,
    onSecondary = ForestNightBackground,
    secondaryContainer = Color(0xFF3A321C),
    onSecondaryContainer = HoneyGold,
    tertiary = SproutGreen,
    onTertiary = ForestNightBackground,
    background = ForestNightBackground,
    onBackground = TextPrimaryDark,
    surface = ForestNightSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ForestNightSurfaceVariant,
    onSurfaceVariant = TextMutedDark,
    outline = DividerDark,
    error = SoftCoral,
    errorContainer = Color(0xFF3E221D)
)

val OfflineQuestShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

enum class ThemeMode { LIGHT, DARK, SYSTEM }

@Composable
fun OfflineQuestTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (darkTheme) DarkColors else LightColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = OfflineQuestTypography,
        shapes = OfflineQuestShapes,
        content = content
    )
}
