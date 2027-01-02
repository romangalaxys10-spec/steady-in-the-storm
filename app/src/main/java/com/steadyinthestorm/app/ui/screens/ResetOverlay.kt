package com.steadyinthestorm.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import com.steadyinthestorm.app.ui.LText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.steadyinthestorm.app.ui.AccentButton
import com.steadyinthestorm.app.ui.EditorialTitle
import com.steadyinthestorm.app.ui.LocalSteadyColors
import com.steadyinthestorm.app.ui.SecondaryButton
import kotlinx.coroutines.delay

@Composable
fun ResetOverlay(
    onDismiss: () -> Unit,
    onComplete: () -> Unit
) {
    val colors = LocalSteadyColors.current
    val haptic = LocalHapticFeedback.current
    var secondsLeft by remember { mutableIntStateOf(30) }
    var inhale by remember { mutableStateOf(true) }
    var finished by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (inhale) 1.18f else 0.82f,
        animationSpec = tween(3800),
        label = "breathScale"
    )

    LaunchedEffect(Unit) {
        for (remaining in 30 downTo 1) {
            secondsLeft = remaining
            inhale = ((30 - remaining) % 8) < 4
            delay(1000)
        }
        secondsLeft = 0
        finished = true
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .background(colors.bgPrimary)
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "30-SECOND RESET",
                        color = colors.accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Close",
                        modifier = Modifier
                            .clickable { onDismiss() }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        color = colors.textMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                EditorialTitle(
                    text = if (finished) "You're steady." else "One breath at a time.",
                    size = 27.sp,
                    lineHeight = 33.sp,
                    textAlign = TextAlign.Center
                )

                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(190.dp)
                            .graphicsLayer(scaleX = scale, scaleY = scale)
                            .clip(CircleShape)
                            .background(colors.accentSoft)
                    )
                    Box(
                        modifier = Modifier
                            .size(136.dp)
                            .clip(CircleShape)
                            .background(colors.accent.copy(alpha = 0.18f))
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (finished) "✓" else "$secondsLeft",
                            translate = false,
                            color = colors.accent,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (!finished) {
                            Text(
                                text = if (inhale) "Breathe in" else "Exhale slowly",
                                color = colors.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Text(
                    text = if (finished) {
                        "Drop your shoulders. You do not have to solve this right now."
                    } else {
                        "Nothing to type. Nothing to decide. Just follow the circle."
                    },
                    color = colors.textSecondary,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(4.dp))
                AccentButton(
                    text = if (finished) "I'm ready" else "Done now",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onComplete()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minHeight = 56.dp
                )
                if (!finished) {
                    SecondaryButton(
                        text = "Skip reset",
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
