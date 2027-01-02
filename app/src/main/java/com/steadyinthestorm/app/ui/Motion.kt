package com.steadyinthestorm.app.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

object SteadyMotion {
    val press = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = 420f
    )
    val emphasized = spring<Float>(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = 380f
    )
}

class SteadyHaptics(
    private val tick: () -> Unit,
    private val success: () -> Unit
) {
    fun tick() = tick.invoke()
    fun success() = success.invoke()
}

@Composable
fun rememberSteadyHaptics(): SteadyHaptics {
    val feedback = LocalHapticFeedback.current
    return remember(feedback) {
        SteadyHaptics(
            tick = { runCatching { feedback.performHapticFeedback(HapticFeedbackType.TextHandleMove) } },
            success = { runCatching { feedback.performHapticFeedback(HapticFeedbackType.LongPress) } }
        )
    }
}

@Composable
fun rememberPressScale(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true,
    haptics: SteadyHaptics = rememberSteadyHaptics()
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.965f else 1f,
        animationSpec = SteadyMotion.press,
        label = "pressScale"
    )
    LaunchedEffect(pressed) {
        if (pressed && enabled) haptics.tick()
    }
    return Modifier.graphicsLayer(scaleX = scale, scaleY = scale)
}
