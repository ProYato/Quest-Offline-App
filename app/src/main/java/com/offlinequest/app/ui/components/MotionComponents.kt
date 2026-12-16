package com.offlinequest.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.offlinequest.app.core.theme.HoneyGold
import com.offlinequest.app.core.theme.SoftCoral
import com.offlinequest.app.core.theme.SproutGreen
import com.offlinequest.app.core.theme.YuzuOrange
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun AnimatedScreenTimeRing(
    progress: Float,
    centerTitle: String,
    centerSubtitle: String,
    percentageLabel: String,
    size: Dp = 190.dp,
    ringColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "ringProgress"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 14.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(this.size.width - strokeWidth, this.size.height - strokeWidth)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = if (progress > 0.95f) SoftCoral else ringColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AnimatedTickerText(
                text = centerTitle,
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = centerSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = percentageLabel,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (progress > 0.95f) SoftCoral else ringColor
            )
        }
    }
}

@Composable
fun AnimatedTickerText(
    text: String,
    style: androidx.compose.ui.text.TextStyle,
    color: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            (fadeIn(tween(220)) + slideInVertically { it / 3 })
                .togetherWith(fadeOut(tween(180)) + slideOutVertically { -it / 3 })
        },
        label = "ticker",
        modifier = modifier
    ) { target ->
        Text(text = target, style = style, color = color)
    }
}

@Composable
fun WeeklyBarChart(
    labels: List<String>,
    valuesMinutes: List<Int>,
    goalMinutes: Int,
    modifier: Modifier = Modifier
) {
    val maxVal = maxOf(valuesMinutes.maxOrNull() ?: 60, goalMinutes, 60).toFloat()
    val primary = MaterialTheme.colorScheme.primary
    val muted = MaterialTheme.colorScheme.surfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            valuesMinutes.forEachIndexed { idx, mins ->
                val targetRatio = (mins / maxVal).coerceIn(0.05f, 1f)
                val animatedRatio by animateFloatAsState(
                    targetValue = targetRatio,
                    animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
                    label = "bar$idx"
                )
                val isOverGoal = mins > goalMinutes
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier.weight(1f)
                ) {
                    Canvas(
                        modifier = Modifier
                            .size(width = 16.dp, height = 84.dp)
                    ) {
                        drawRoundRect(
                            color = muted,
                            topLeft = Offset.Zero,
                            size = size,
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                        )
                        val barH = size.height * animatedRatio
                        drawRoundRect(
                            color = if (isOverGoal) SoftCoral else primary,
                            topLeft = Offset(0f, size.height - barH),
                            size = Size(size.width, barH),
                            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                        )
                    }
                    Text(
                        text = labels.getOrElse(idx) { "" },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BaselineSparklineBars(
    valuesMinutes: List<Int>,
    goalMinutes: Int,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val bars = if (valuesMinutes.size >= 14) {
        valuesMinutes.takeLast(18)
    } else {
        // Pad cleanly to 18 slim bars so the visual rhythm matches the mockup
        val padded = List(18 - valuesMinutes.size) { (goalMinutes * 0.45f).toInt() } + valuesMinutes
        padded
    }
    val maxVal = maxOf(bars.maxOrNull() ?: 60, goalMinutes, 60).toFloat()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        bars.forEachIndexed { idx, mins ->
            val ratio = (mins / maxVal).coerceIn(0.18f, 1f)
            val animatedRatio by animateFloatAsState(
                targetValue = ratio,
                animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
                label = "spark$idx"
            )
            val alpha = if (idx >= bars.size - 4) 0.45f else 0.9f
            Canvas(
                modifier = Modifier
                    .width(5.dp)
                    .height(32.dp)
            ) {
                val barH = size.height * animatedRatio
                drawRoundRect(
                    color = primary.copy(alpha = alpha),
                    topLeft = Offset(0f, size.height - barH),
                    size = Size(size.width, barH),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                )
            }
        }
    }
}

@Composable
fun HoldToEndButton(
    onConfirmedEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var isHolding by remember { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = HoneyGold,
        modifier = modifier
            .height(48.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isHolding = true
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val job = scope.launch {
                            progress.animateTo(1f, animationSpec = tween(1500))
                            if (progress.value >= 0.99f) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onConfirmedEnd()
                            }
                        }
                        tryAwaitRelease()
                        isHolding = false
                        job.cancel()
                        scope.launch { progress.animateTo(0f, animationSpec = tween(250)) }
                    }
                )
            }
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (progress.value > 0f) {
                    drawRect(
                        color = SoftCoral.copy(alpha = 0.85f),
                        size = Size(size.width * progress.value, size.height)
                    )
                }
            }
            Text(
                text = if (isHolding) "Keep holding..." else "Hold to End",
                style = MaterialTheme.typography.labelLarge,
                color = if (progress.value > 0.5f) Color.White else Color(0xFF1E2B22),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ConfettiBurstOverlay(modifier: Modifier = Modifier) {
    val particles = remember {
        List(36) {
            Triple(
                Random.nextFloat() * 360f,
                Random.nextFloat() * 0.7f + 0.3f,
                listOf(SproutGreen, HoneyGold, YuzuOrange, Color(0xFF74C69D), Color(0xFF52B788)).random()
            )
        }
    }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progress.animateTo(1f, animationSpec = tween(1400))
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height * 0.32f)
        val radiusMax = size.minDimension * 0.55f
        val alpha = (1f - progress.value).coerceIn(0f, 1f)

        particles.forEach { (angleDeg, speed, color) ->
            val rad = Math.toRadians(angleDeg.toDouble())
            val dist = radiusMax * progress.value * speed
            val x = center.x + (cos(rad) * dist).toFloat()
            val y = center.y + (sin(rad) * dist).toFloat() + (progress.value * progress.value * 90f)
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = 5.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}

@Composable
fun Modifier.bounceClick(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier {
    val haptic = LocalHapticFeedback.current
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bounceScale"
    )
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(enabled) {
            if (!enabled) return@pointerInput
            detectTapGestures(
                onPress = {
                    pressed = true
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    val released = tryAwaitRelease()
                    pressed = false
                    if (released) onClick()
                }
            )
        }
}
