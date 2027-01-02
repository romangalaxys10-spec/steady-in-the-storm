package com.steadyinthestorm.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import com.steadyinthestorm.app.ui.LText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.abs
import kotlin.math.sin

enum class DotMood { IDLE, THINKING, LISTENING, SPEAKING }

/**
 * A small living presence for the coach / therapist.
 * Inspired by character-led chats (OpenAI Dot): a soft pebble with eyes,
 * the therapist emoji as a badge, and a name pill. Original drawing.
 */
@Composable
fun SteadyDot(
    emoji: String,
    name: String,
    mood: DotMood = DotMood.IDLE,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    showName: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val colors = LocalSteadyColors.current
    val haptics = rememberSteadyHaptics()

    val bob = rememberInfiniteTransition(label = "dotBob")
    val bobY by bob.animateFloat(
        initialValue = -1.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotBobY"
    )
    val speakPulse by bob.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (mood == DotMood.SPEAKING) 380 else 1700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotSpeak"
    )

    val eyeOpen = remember { Animatable(1f) }
    LaunchedEffect(mood) {
        while (isActive) {
            delay(if (mood == DotMood.THINKING) 850 else 2400)
            eyeOpen.animateTo(0.08f, tween(70))
            eyeOpen.animateTo(1f, tween(110))
            if (mood == DotMood.THINKING) {
                delay(160)
                eyeOpen.animateTo(0.08f, tween(60))
                eyeOpen.animateTo(1f, tween(90))
            }
        }
    }

    val breathe by animateFloatAsState(
        targetValue = when (mood) {
            DotMood.LISTENING -> 1.08f
            DotMood.SPEAKING -> speakPulse
            DotMood.THINKING -> 0.96f
            DotMood.IDLE -> 1f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 220f),
        label = "dotBreathe"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .offset(y = bobY.dp)
                .then(
                    if (onClick != null) {
                        Modifier.juicyPress(haptics = haptics, onClick = onClick)
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .size(size)
                    .graphicsLayer {
                        scaleX = breathe
                        scaleY = breathe
                    }
            ) {
                val w = this.size.width
                val h = this.size.height
                drawPath(
                    path = pebblePath(w, h),
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.accent.copy(alpha = if (colors.isDark) 0.26f else 0.18f),
                            colors.bgElevated
                        ),
                        center = Offset(w * 0.38f, h * 0.28f),
                        radius = w * 0.9f
                    )
                )
                drawPath(
                    path = Path().apply {
                        moveTo(w * 0.26f, h * 0.18f)
                        cubicTo(w * 0.40f, h * 0.08f, w * 0.64f, h * 0.10f, w * 0.74f, h * 0.24f)
                        cubicTo(w * 0.60f, h * 0.16f, w * 0.38f, h * 0.15f, w * 0.26f, h * 0.18f)
                        close()
                    },
                    color = Color.White.copy(alpha = if (colors.isDark) 0.07f else 0.40f)
                )

                val eyeY = h * 0.44f
                val eyeGap = w * 0.16f
                val eyeW = w * 0.11f
                val eyeH = (h * 0.15f * eyeOpen.value).coerceAtLeast(w * 0.02f)
                val lookX = when (mood) {
                    DotMood.THINKING -> w * 0.035f
                    DotMood.LISTENING -> -w * 0.015f
                    else -> 0f
                }
                val ink = colors.textPrimary
                translate(left = lookX) {
                    drawRoundRect(
                        color = ink,
                        topLeft = Offset(w * 0.5f - eyeGap - eyeW / 2f, eyeY - eyeH / 2f),
                        size = Size(eyeW, eyeH),
                        cornerRadius = CornerRadius(eyeW / 2f, eyeW / 2f)
                    )
                    drawRoundRect(
                        color = ink,
                        topLeft = Offset(w * 0.5f + eyeGap - eyeW / 2f, eyeY - eyeH / 2f),
                        size = Size(eyeW, eyeH),
                        cornerRadius = CornerRadius(eyeW / 2f, eyeW / 2f)
                    )
                }

                val mouthY = h * 0.62f
                when (mood) {
                    DotMood.SPEAKING -> {
                        val r = w * 0.06f * (1f + 0.35f * abs(sin(bobY * 2.4f)))
                        drawCircle(ink, radius = r, center = Offset(w * 0.5f, mouthY))
                    }
                    DotMood.THINKING -> {
                        drawCircle(ink, radius = w * 0.035f, center = Offset(w * 0.5f, mouthY))
                    }
                    else -> {
                        drawRoundRect(
                            color = ink,
                            topLeft = Offset(w * 0.41f, mouthY),
                            size = Size(w * 0.18f, h * 0.04f),
                            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                        )
                    }
                }
            }

            Text(
                text = emoji.ifBlank { "🧭" },
                translate = false,
                fontSize = (size.value * 0.28f).sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = size * 0.10f)
            )
        }

        if (showName) {
            Spacer(Modifier.height(size * 0.14f))
            Surface(
                shape = RoundedCornerShape(50),
                color = colors.bgElevated,
                contentColor = colors.textPrimary,
                border = BorderStroke(1.dp, colors.borderMuted)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (mood == DotMood.THINKING) {
                        TypingDots(color = colors.accent)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "thinking",
                            color = colors.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    } else {
                        Text(
                            text = name.ifBlank { "Steady" },
                            color = colors.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

private fun pebblePath(w: Float, h: Float): Path = Path().apply {
    moveTo(w * 0.50f, h * 0.05f)
    cubicTo(w * 0.68f, h * 0.01f, w * 0.88f, h * 0.14f, w * 0.93f, h * 0.38f)
    cubicTo(w * 0.98f, h * 0.62f, w * 0.82f, h * 0.94f, w * 0.50f, h * 0.96f)
    cubicTo(w * 0.18f, h * 0.94f, w * 0.02f, h * 0.62f, w * 0.07f, h * 0.38f)
    cubicTo(w * 0.12f, h * 0.14f, w * 0.32f, h * 0.01f, w * 0.50f, h * 0.05f)
    close()
}

@Composable
fun DotCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSteadyColors.current
    Surface(
        modifier = modifier
            .size(46.dp)
            .juicyPress(onClick = onClick),
        shape = CircleShape,
        color = colors.bgElevated,
        contentColor = colors.textPrimary,
        border = BorderStroke(1.dp, colors.borderMuted)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier
                .padding(12.dp)
                .size(20.dp)
        )
    }
}

@Composable
fun chatClockLabel(timestamp: Long): String {
    val locale = LocalAppStrings.current.appLanguage.locale
    val cal = remember(timestamp) {
        java.util.Calendar.getInstance(locale).apply { timeInMillis = timestamp }
    }
    val now = remember(timestamp) { java.util.Calendar.getInstance(locale) }
    val sameDay = now.get(java.util.Calendar.DAY_OF_YEAR) == cal.get(java.util.Calendar.DAY_OF_YEAR) &&
        now.get(java.util.Calendar.YEAR) == cal.get(java.util.Calendar.YEAR)
    val yesterdayCal = (java.util.Calendar.getInstance(locale)).apply {
        add(java.util.Calendar.DAY_OF_YEAR, -1)
    }
    val yesterday = yesterdayCal.get(java.util.Calendar.DAY_OF_YEAR) == cal.get(java.util.Calendar.DAY_OF_YEAR) &&
        yesterdayCal.get(java.util.Calendar.YEAR) == cal.get(java.util.Calendar.YEAR)
    val clock = java.text.SimpleDateFormat("h:mm a", locale).format(java.util.Date(timestamp))
    return when {
        sameDay -> "Today $clock"
        yesterday -> "Yesterday $clock"
        else -> java.text.SimpleDateFormat("MMM d, h:mm a", locale).format(java.util.Date(timestamp))
    }
}
