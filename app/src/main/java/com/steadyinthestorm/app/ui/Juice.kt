package com.steadyinthestorm.app.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.steadyinthestorm.app.ui.LText as Text
import kotlin.math.abs
import kotlin.math.sin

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

/**
 * Apple-style spring press with a subtle tick. Replaces the default ripple on large tap targets.
 */
@Composable
fun Modifier.juicyPress(
    enabled: Boolean = true,
    haptics: SteadyHaptics = rememberSteadyHaptics(),
    onClick: () -> Unit
): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.965f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 420f),
        label = "pressScale"
    )
    LaunchedEffect(pressed) {
        if (pressed && enabled) haptics.tick()
    }
    return this
        .graphicsLayer(scaleX = scale, scaleY = scale)
        .clickable(
            interactionSource = source,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * Three soft bouncing dots for a calm, human "thinking" state.
 */
@Composable
fun TypingDots(color: Color, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "typingDots")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "typingPhase"
    )
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { index ->
            val wave = abs(sin((phase + index / 3f) * Math.PI)).toFloat()
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .graphicsLayer(alpha = 0.25f + 0.75f * wave)
                    .scale(0.75f + 0.35f * wave)
                    .background(color)
            )
        }
    }
}

@Composable
fun CelebrationHalo(visible: Boolean, modifier: Modifier = Modifier) {
    val colors = LocalSteadyColors.current
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.55f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 320f),
        label = "celebrateScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(260),
        label = "celebrateAlpha"
    )
    Box(
        modifier = modifier
            .size(52.dp)
            .graphicsLayer(scaleX = scale, scaleY = scale, alpha = alpha)
            .clip(CircleShape)
            .background(colors.accentSoft),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "✓",
            translate = false,
            color = colors.accent,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
