package com.offlinequest.app.system.blocker

import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.KeyEvent
import android.view.WindowManager
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.offlinequest.app.core.database.RestrictionProfile
import com.offlinequest.app.core.theme.ForestMintPrimary
import com.offlinequest.app.core.theme.ForestNightBackground
import com.offlinequest.app.core.theme.ForestNightSurface
import com.offlinequest.app.core.theme.HoneyGold
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

private class OverlayLifecycleOwner : LifecycleOwner, SavedStateRegistryOwner {
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    fun onCreate() {
        savedStateController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    }
}

@Singleton
class FocusOverlayManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val focusStateHolder: FocusStateHolder
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var currentView: ComposeView? = null
    private var currentLifecycle: OverlayLifecycleOwner? = null

    @Volatile
    var isOverlayShowing: Boolean = false
        private set

    fun showBlocker(
        blockedPackage: String,
        appLabel: String,
        profile: RestrictionProfile,
        reasonTitle: String,
        remainingText: String
    ) {
        if (!Settings.canDrawOverlays(context)) return
        mainHandler.post {
            if (isOverlayShowing) return@post

            val lifecycleOwner = OverlayLifecycleOwner().apply { onCreate() }
            val goHomeAction: () -> Unit = {
                val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_HOME)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(homeIntent)
                mainHandler.postDelayed({ dismiss() }, 250L)
            }

            val composeView = ComposeView(context).apply {
                isFocusable = true
                isFocusableInTouchMode = true
                setOnKeyListener { _, keyCode, event ->
                    if (keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP) {
                        goHomeAction()
                        true
                    } else {
                        false
                    }
                }
                setViewTreeLifecycleOwner(lifecycleOwner)
                setViewTreeSavedStateRegistryOwner(lifecycleOwner)
                setContent {
                    BlockerOverlayContent(
                        appLabel = appLabel,
                        profile = profile,
                        reasonTitle = reasonTitle,
                        remainingText = remainingText,
                        onReturnToRealLife = goHomeAction,
                        onSnooze = { snoozeMinutes ->
                            focusStateHolder.snoozePackage(
                                blockedPackage,
                                snoozeMinutes * 60_000L
                            )
                            dismiss()
                        }
                    )
                }
            }

            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.CENTER
            }

            runCatching {
                windowManager.addView(composeView, params)
                composeView.requestFocus()
                currentView = composeView
                currentLifecycle = lifecycleOwner
                isOverlayShowing = true
            }
        }
    }

    fun dismiss() {
        mainHandler.post {
            if (!isOverlayShowing) return@post
            runCatching {
                currentView?.let { windowManager.removeViewImmediate(it) }
                currentLifecycle?.onDestroy()
            }
            currentView = null
            currentLifecycle = null
            isOverlayShowing = false
        }
    }
}

@Composable
private fun BlockerOverlayContent(
    appLabel: String,
    profile: RestrictionProfile,
    reasonTitle: String,
    remainingText: String,
    onReturnToRealLife: () -> Unit,
    onSnooze: (Int) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "breathe")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breatheScale"
    )

    var breathingCountdown by remember {
        mutableIntStateOf(if (profile == RestrictionProfile.STANDARD) 10 else 0)
    }

    LaunchedEffect(profile) {
        if (profile == RestrictionProfile.STANDARD) {
            while (breathingCountdown > 0) {
                delay(1000L)
                breathingCountdown--
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(ForestNightBackground, Color(0xFF1A3023))
                )
            )
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .scale(scale)
                    .background(ForestMintPrimary.copy(alpha = 0.22f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .background(ForestNightSurface, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🌿", fontSize = 36.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = reasonTitle,
                color = ForestMintPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$appLabel is Resting",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            val reflection = remember { com.offlinequest.app.core.content.MindsetQuotes.randomBlockerReflection() }
            Text(
                text = if (remainingText.isNotBlank()) {
                    "$reflection\n($remainingText)"
                } else {
                    reflection
                },
                color = Color(0xFFB5C7BC),
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(36.dp))

            Button(
                onClick = onReturnToRealLife,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForestMintPrimary,
                    contentColor = ForestNightBackground
                )
            ) {
                Text(
                    text = "Return to Real Life",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (profile == RestrictionProfile.GENTLE) {
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = { onSnooze(5) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text("Continue for 5 min", color = HoneyGold)
                }
            } else if (profile == RestrictionProfile.STANDARD) {
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = { onSnooze(1) },
                    enabled = breathingCountdown == 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text(
                        text = if (breathingCountdown > 0) {
                            "Breathe... Unlock in ${breathingCountdown}s"
                        } else {
                            "1-Min Emergency Unlock"
                        },
                        color = if (breathingCountdown == 0) HoneyGold else Color.Gray
                    )
                }
            }
        }
    }
}
