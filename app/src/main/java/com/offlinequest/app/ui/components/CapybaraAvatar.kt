package com.offlinequest.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.offlinequest.app.core.theme.CapybaraFur
import com.offlinequest.app.core.theme.CapybaraFurDark
import com.offlinequest.app.core.theme.CapybaraNose
import com.offlinequest.app.core.theme.HoneyGold
import com.offlinequest.app.core.theme.SproutGreen
import com.offlinequest.app.core.theme.YuzuOrange

enum class CapybaraMood {
    IDLE, HAPPY, SLEEPING, CELEBRATE
}

@Composable
fun CapybaraAvatar(
    companionName: String = "Leafy",
    mood: CapybaraMood = CapybaraMood.HAPPY,
    size: Dp = 120.dp,
    interactive: Boolean = false,
    onPet: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var petBounceToggle by remember { mutableStateOf(false) }

    val transition = rememberInfiniteTransition(label = "capy")
    val breathe by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (mood == CapybaraMood.SLEEPING) 2400 else 1600,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )
    val leafSway by transition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "leafSway"
    )

    val isSunny = companionName.equals("Sunny", ignoreCase = true)
    val furMain = if (isSunny) Color(0xFFDDA15E) else CapybaraFur
    val furShade = if (isSunny) Color(0xFFBC7B37) else CapybaraFurDark

    val interactionSource = remember { MutableInteractionSource() }

    Canvas(
        modifier = modifier
            .size(size)
            .then(
                if (interactive) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) {
                        petBounceToggle = !petBounceToggle
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onPet?.invoke()
                    }
                } else Modifier
            )
    ) {
        val w = this.size.width
        val h = this.size.height
        val bobY = if (mood == CapybaraMood.CELEBRATE) -breathe * h * 0.06f else -breathe * h * 0.02f

        // Soft ground shadow
        drawOval(
            color = Color(0x22000000),
            topLeft = Offset(w * 0.18f, h * 0.86f),
            size = Size(w * 0.64f, h * 0.10f)
        )

        // Back leaves / grass tuft
        drawOval(
            color = SproutGreen.copy(alpha = 0.35f),
            topLeft = Offset(w * 0.08f, h * 0.72f),
            size = Size(w * 0.28f, h * 0.16f)
        )
        drawOval(
            color = SproutGreen.copy(alpha = 0.35f),
            topLeft = Offset(w * 0.64f, h * 0.72f),
            size = Size(w * 0.28f, h * 0.16f)
        )

        // Body
        drawRoundRect(
            color = furMain,
            topLeft = Offset(w * 0.22f, h * 0.42f + bobY),
            size = Size(w * 0.56f, h * 0.46f),
            cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
        )

        // Belly highlight
        drawOval(
            color = furMain.copy(alpha = 0.65f).let { Color(0xFFE2B383) },
            topLeft = Offset(w * 0.31f, h * 0.56f + bobY),
            size = Size(w * 0.38f, h * 0.28f)
        )

        // Ears
        drawOval(
            color = furShade,
            topLeft = Offset(w * 0.26f, h * 0.25f + bobY),
            size = Size(w * 0.12f, h * 0.13f)
        )
        drawOval(
            color = furShade,
            topLeft = Offset(w * 0.62f, h * 0.25f + bobY),
            size = Size(w * 0.12f, h * 0.13f)
        )

        // Head
        drawRoundRect(
            color = furMain,
            topLeft = Offset(w * 0.24f, h * 0.26f + bobY),
            size = Size(w * 0.52f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
        )

        // Snout patch
        drawRoundRect(
            color = furShade.copy(alpha = 0.5f),
            topLeft = Offset(w * 0.36f, h * 0.41f + bobY),
            size = Size(w * 0.28f, h * 0.16f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )

        // Rosy cheeks
        drawCircle(
            color = Color(0x55E76F51),
            radius = w * 0.045f,
            center = Offset(w * 0.31f, h * 0.45f + bobY)
        )
        drawCircle(
            color = Color(0x55E76F51),
            radius = w * 0.045f,
            center = Offset(w * 0.69f, h * 0.45f + bobY)
        )

        // Eyes
        when (mood) {
            CapybaraMood.SLEEPING -> {
                drawArc(
                    color = CapybaraNose,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(w * 0.33f, h * 0.36f + bobY),
                    size = Size(w * 0.08f, h * 0.05f),
                    style = Stroke(width = w * 0.025f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = CapybaraNose,
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(w * 0.59f, h * 0.36f + bobY),
                    size = Size(w * 0.08f, h * 0.05f),
                    style = Stroke(width = w * 0.025f, cap = StrokeCap.Round)
                )
            }
            CapybaraMood.CELEBRATE -> {
                // Happy ^ ^ eyes
                drawArc(
                    color = CapybaraNose,
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(w * 0.33f, h * 0.36f + bobY),
                    size = Size(w * 0.08f, h * 0.06f),
                    style = Stroke(width = w * 0.028f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = CapybaraNose,
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(w * 0.59f, h * 0.36f + bobY),
                    size = Size(w * 0.08f, h * 0.06f),
                    style = Stroke(width = w * 0.028f, cap = StrokeCap.Round)
                )
            }
            else -> {
                drawCircle(
                    color = CapybaraNose,
                    radius = w * 0.032f,
                    center = Offset(w * 0.37f, h * 0.38f + bobY)
                )
                drawCircle(
                    color = CapybaraNose,
                    radius = w * 0.032f,
                    center = Offset(w * 0.63f, h * 0.38f + bobY)
                )
                // Eye shine
                drawCircle(
                    color = Color.White,
                    radius = w * 0.011f,
                    center = Offset(w * 0.36f, h * 0.37f + bobY)
                )
                drawCircle(
                    color = Color.White,
                    radius = w * 0.011f,
                    center = Offset(w * 0.62f, h * 0.37f + bobY)
                )
            }
        }

        // Nose & cute mouth
        drawOval(
            color = CapybaraNose,
            topLeft = Offset(w * 0.46f, h * 0.43f + bobY),
            size = Size(w * 0.08f, h * 0.05f)
        )
        drawLine(
            color = CapybaraNose,
            start = Offset(w * 0.50f, h * 0.48f + bobY),
            end = Offset(w * 0.50f, h * 0.52f + bobY),
            strokeWidth = w * 0.02f,
            cap = StrokeCap.Round
        )

        // Head accessory: Leafy's Sprout OR Sunny's Yuzu Orange
        if (isSunny) {
            drawCircle(
                color = YuzuOrange,
                radius = w * 0.08f,
                center = Offset(w * 0.50f, h * 0.21f + bobY)
            )
            drawOval(
                color = SproutGreen,
                topLeft = Offset(w * 0.49f, h * 0.11f + bobY),
                size = Size(w * 0.09f, h * 0.05f)
            )
        } else {
            rotate(degrees = leafSway, pivot = Offset(w * 0.50f, h * 0.26f + bobY)) {
                drawLine(
                    color = Color(0xFF3E6B48),
                    start = Offset(w * 0.50f, h * 0.26f + bobY),
                    end = Offset(w * 0.50f, h * 0.15f + bobY),
                    strokeWidth = w * 0.025f,
                    cap = StrokeCap.Round
                )
                val leafPath = Path().apply {
                    moveTo(w * 0.50f, h * 0.17f + bobY)
                    quadraticTo(w * 0.64f, h * 0.08f + bobY, w * 0.62f, h * 0.19f + bobY)
                    quadraticTo(w * 0.56f, h * 0.23f + bobY, w * 0.50f, h * 0.17f + bobY)
                }
                drawPath(leafPath, color = SproutGreen)
                val leafLeft = Path().apply {
                    moveTo(w * 0.50f, h * 0.18f + bobY)
                    quadraticTo(w * 0.37f, h * 0.11f + bobY, w * 0.40f, h * 0.20f + bobY)
                    quadraticTo(w * 0.45f, h * 0.23f + bobY, w * 0.50f, h * 0.18f + bobY)
                }
                drawPath(leafLeft, color = Color(0xFF74C69D))
            }
        }

        // Little paws
        drawOval(
            color = furShade,
            topLeft = Offset(w * 0.30f, h * 0.80f),
            size = Size(w * 0.12f, h * 0.08f)
        )
        drawOval(
            color = furShade,
            topLeft = Offset(w * 0.58f, h * 0.80f),
            size = Size(w * 0.12f, h * 0.08f)
        )

        if (mood == CapybaraMood.CELEBRATE) {
            drawCircle(
                color = HoneyGold,
                radius = w * 0.025f,
                center = Offset(w * 0.18f, h * 0.22f + bobY)
            )
            drawCircle(
                color = SproutGreen,
                radius = w * 0.022f,
                center = Offset(w * 0.83f, h * 0.24f + bobY)
            )
        }
    }
}
