package com.steadyinthestorm.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.steadyinthestorm.app.i18n.AppLanguage
import com.steadyinthestorm.app.ui.AccentButton
import com.steadyinthestorm.app.ui.CelebrationHalo
import com.steadyinthestorm.app.ui.EditorialTitle
import com.steadyinthestorm.app.ui.LighthouseIllustration
import com.steadyinthestorm.app.ui.LocalSteadyColors
import com.steadyinthestorm.app.ui.SecondaryButton
import com.steadyinthestorm.app.ui.juicyPress
import com.steadyinthestorm.app.ui.rememberSteadyHaptics
import kotlinx.coroutines.delay

object OnboardingDecisions {
    const val CALM = "calm"
    const val REPLY = "reply"
    const val PATTERN = "pattern"
    const val HABIT = "habit"

    fun shouldShow(done: Boolean, hasSettings: Boolean, hasUserContent: Boolean): Boolean =
        !done && !hasSettings && !hasUserContent

    fun startTab(intention: String): String = when (intention) {
        REPLY, PATTERN -> "coach"
        HABIT -> "loop"
        else -> "sos"
    }

    fun startCoachSection(intention: String): String = when (intention) {
        REPLY -> "reply"
        PATTERN -> "debrief"
        else -> "chat"
    }
}

@Composable
fun OnboardingWizard(
    initialLanguage: String,
    onLanguagePreview: (String) -> Unit,
    onFinish: (languageCode: String, intention: String) -> Unit
) {
    val colors = LocalSteadyColors.current
    val haptics = rememberSteadyHaptics()
    var step by rememberSaveable { mutableIntStateOf(0) }
    var language by rememberSaveable(initialLanguage) { mutableStateOf(initialLanguage) }
    var intention by rememberSaveable { mutableStateOf(OnboardingDecisions.CALM) }
    val totalSteps = 4

    Dialog(
        onDismissRequest = { onFinish(language, intention) },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.bgPrimary)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp)
                    .align(Alignment.Center),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${step + 1} / $totalSteps",
                        color = colors.accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Skip",
                        modifier = Modifier
                            .clickable { onFinish(language, intention) }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        color = colors.textMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.bgSubtle)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((step + 1) / totalSteps.toFloat())
                            .fillMaxSize()
                            .background(colors.accent)
                    )
                }

                AnimatedContent(
                    modifier = Modifier.weight(1f),
                    targetState = step,
                    transitionSpec = {
                        (fadeIn(tween(220)) + slideInHorizontally { it / 10 }) togetherWith
                            (fadeOut(tween(160)) + slideOutHorizontally { -it / 10 })
                    },
                    label = "onboardingStep"
                ) { current ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        when (current) {
                            0 -> WelcomeStep()
                            1 -> LanguageStep(selected = language) { chosen ->
                                language = chosen
                                onLanguagePreview(chosen)
                                haptics.tick()
                            }
                            2 -> IntentionStep(selected = intention) { chosen ->
                                intention = chosen
                                haptics.tick()
                            }
                            else -> ReadyStep(language = language, intention = intention)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (step > 0) {
                        SecondaryButton(
                            text = "Back",
                            onClick = {
                                haptics.tick()
                                step = maxOf(0, step - 1)
                            },
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                    AccentButton(
                        text = when (step) {
                            0 -> "Begin"
                            3 -> "Open my space"
                            else -> "Continue"
                        },
                        onClick = {
                            if (step < totalSteps - 1) {
                                haptics.tick()
                                step += 1
                            } else {
                                haptics.success()
                                onFinish(language, intention)
                            }
                        },
                        modifier = Modifier.weight(1.2f),
                        minHeight = 56.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeStep() {
    val colors = LocalSteadyColors.current
    var expand by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            expand = !expand
            delay(3200)
        }
    }
    val scale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (expand) 1.12f else 0.9f,
        animationSpec = androidx.compose.animation.core.tween(3000),
        label = "welcomeBreath"
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .graphicsLayer(scaleX = scale, scaleY = scale)
                    .clip(CircleShape)
                    .background(colors.accentSoft)
            )
            LighthouseIllustration(Modifier.size(130.dp))
        }
        EditorialTitle(
            text = "A quiet place for hard moments.",
            size = 28.sp,
            lineHeight = 35.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = "No account. Works offline. Your words stay on this phone.",
            color = colors.textSecondary,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            textAlign = TextAlign.Center
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Private", "Offline", "6 languages").forEach { label ->
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(50),
                    color = colors.bgSubtle
                ) {
                    Text(
                        text = label,
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = colors.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        Text(
            text = "Three quick choices make this space yours.",
            color = colors.textMuted,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun LanguageStep(selected: String, onSelect: (String) -> Unit) {
    val colors = LocalSteadyColors.current
    EditorialTitle("Choose your language", size = 25.sp, lineHeight = 31.sp)
    Text(
        text = "You can change this anytime in the top bar.",
        color = colors.textMuted,
        fontSize = 13.sp
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AppLanguage.all.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { lang ->
                    val active = lang.code == selected
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .juicyPress { onSelect(lang.code) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (active) colors.accentSoft else colors.bgSubtle,
                        border = BorderStroke(
                            1.dp,
                            if (active) colors.accent else colors.borderMuted
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp)
                        ) {
                            Text(
                                text = lang.nativeName,
                                translate = false,
                                color = if (active) colors.accent else colors.textPrimary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = lang.englishName,
                                color = colors.textMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class IntentionOption(
    val id: String,
    val emoji: String,
    val title: String,
    val subtitle: String
)

private val intentionOptions = listOf(
    IntentionOption(OnboardingDecisions.CALM, "🫁", "Calm down fast", "Breathe, pause, get a plan"),
    IntentionOption(OnboardingDecisions.REPLY, "💬", "Say the right thing", "Turn a hostile message into a clean reply"),
    IntentionOption(OnboardingDecisions.PATTERN, "🧭", "See the pattern", "Understand the loop and your next move"),
    IntentionOption(OnboardingDecisions.HABIT, "✨", "Build a steady habit", "Two calm minutes each day")
)

@Composable
private fun IntentionStep(selected: String, onSelect: (String) -> Unit) {
    val colors = LocalSteadyColors.current
    EditorialTitle("What brings you here?", size = 25.sp, lineHeight = 31.sp)
    Text(
        text = "Pick one. We will open the right tool for you.",
        color = colors.textMuted,
        fontSize = 13.sp
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        intentionOptions.forEach { option ->
            val active = option.id == selected
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .juicyPress { onSelect(option.id) },
                shape = RoundedCornerShape(16.dp),
                color = if (active) colors.accentSoft else colors.bgSubtle,
                border = BorderStroke(1.dp, if (active) colors.accent else colors.borderMuted)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = option.emoji, translate = false, fontSize = 26.sp)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = option.title,
                            color = if (active) colors.accent else colors.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = option.subtitle,
                            color = colors.textMuted,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                    if (active) {
                        Text(
                            text = "✓",
                            translate = false,
                            color = colors.accent,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadyStep(language: String, intention: String) {
    val colors = LocalSteadyColors.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        CelebrationHalo(visible = true)
        EditorialTitle(
            text = "Your space is ready.",
            size = 28.sp,
            lineHeight = 35.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = "One tap now. No pressure, no account.",
            color = colors.textSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SummaryRow("Language", AppLanguage.fromCode(language).nativeName, translateValue = false)
            val startLabel = intentionOptions.firstOrNull { it.id == intention }?.title ?: "Calm down fast"
            SummaryRow("Opens at", startLabel)
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, translateValue: Boolean = true) {
    val colors = LocalSteadyColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = colors.bgSubtle
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, color = colors.textMuted, fontSize = 13.sp)
            Text(
                text = value,
                translate = translateValue,
                color = colors.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
