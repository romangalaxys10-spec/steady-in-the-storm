package com.steadyinthestorm.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import com.steadyinthestorm.app.ui.LText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.steadyinthestorm.app.ai.AiExecutor
import com.steadyinthestorm.app.data.Defaults
import com.steadyinthestorm.app.data.Script
import com.steadyinthestorm.app.i18n.localizedScript
import com.steadyinthestorm.app.ui.AccentButton
import com.steadyinthestorm.app.ui.LocalAppStrings
import com.steadyinthestorm.app.ui.BodyText
import com.steadyinthestorm.app.ui.EditorialTitle
import com.steadyinthestorm.app.ui.LocalSteadyColors
import com.steadyinthestorm.app.ui.OnAccent
import com.steadyinthestorm.app.ui.SecondaryButton
import com.steadyinthestorm.app.ui.SectionLabel
import com.steadyinthestorm.app.ui.SteadyCard
import com.steadyinthestorm.app.ui.SteadyTextField
import com.steadyinthestorm.app.ui.copyToClipboard
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val BREATH_TOTAL_MS = 15_000L
private const val DAY_MS = 24 * 60 * 60 * 1000L

@Composable
fun SosScreen(
    freezeEnd: Long,
    freezeCompleted: Boolean,
    langMode: String,
    customScripts: List<Script>,
    ai: AiExecutor?,
    aiEnabled: Boolean,
    onOpenCoachSection: (String) -> Unit,
    onOpenAiSetup: () -> Unit,
    onLangModeChange: (String) -> Unit,
    onAddScript: (label: String, en: String, ru: String) -> Unit,
    onDeleteScript: (String) -> Unit,
    onStartFreeze: () -> Unit,
    onCancelFreeze: () -> Unit,
    onFreezeExpired: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val copy: (String) -> Unit = { text ->
        if (copyToClipboard(context, text)) onToast("Copied to clipboard") else onToast("Could not copy text")
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 1080.dp)
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                if (maxWidth >= 720.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        BreathCard(Modifier.weight(1f))
                        FreezeCard(
                            modifier = Modifier.weight(1f),
                            freezeEnd = freezeEnd,
                            freezeCompleted = freezeCompleted,
                            onStartFreeze = {
                                onStartFreeze()
                                onToast("24-hour ultimatum freeze started")
                            },
                            onCancelFreeze = {
                                onCancelFreeze()
                                onToast("Freeze timer cleared")
                            },
                            onFreezeExpired = onFreezeExpired
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        BreathCard(Modifier.fillMaxWidth())
                        FreezeCard(
                            modifier = Modifier.fillMaxWidth(),
                            freezeEnd = freezeEnd,
                            freezeCompleted = freezeCompleted,
                            onStartFreeze = {
                                onStartFreeze()
                                onToast("24-hour ultimatum freeze started")
                            },
                            onCancelFreeze = {
                                onCancelFreeze()
                                onToast("Freeze timer cleared")
                            },
                            onFreezeExpired = onFreezeExpired
                        )
                    }
                }
            }

            AiSosCard(
                ai = ai,
                aiEnabled = aiEnabled,
                onOpenCoachSection = onOpenCoachSection,
                onOpenAiSetup = onOpenAiSetup
            )

            PhrasebookCard(
                langMode = langMode,
                scripts = Defaults.scripts + customScripts,
                onLangModeChange = onLangModeChange,
                onCopy = copy,
                onAddScript = onAddScript,
                onDeleteScript = onDeleteScript,
                onToast = onToast
            )
        }
    }
}

@Composable
private fun AiSosCard(
    ai: AiExecutor?,
    aiEnabled: Boolean,
    onOpenCoachSection: (String) -> Unit,
    onOpenAiSetup: () -> Unit
) {
    val colors = LocalSteadyColors.current
    SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(24.dp)) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val wide = maxWidth >= 640.dp
            if (wide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        AiSosCopy(ai = ai, aiEnabled = aiEnabled)
                    }
                    AccentButton(
                        text = if (ai != null) "Open Quick SOS Coach" else "Set up AI",
                        onClick = {
                            if (ai != null) onOpenCoachSection(COACH_SOS) else onOpenAiSetup()
                        }
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AiSosCopy(ai = ai, aiEnabled = aiEnabled)
                    AccentButton(
                        text = if (ai != null) "Open Quick SOS Coach" else "Set up AI",
                        onClick = {
                            if (ai != null) onOpenCoachSection(COACH_SOS) else onOpenAiSetup()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        if (ai == null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "The timers and phrasebook above still work without AI.",
                color = colors.textMuted,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun AiSosCopy(ai: AiExecutor?, aiEnabled: Boolean) {
    val colors = LocalSteadyColors.current
    SectionLabel("AI SOS Coach")
    Spacer(Modifier.height(4.dp))
    EditorialTitle(
        text = if (ai != null) "Need words for right now?" else if (aiEnabled) "AI is on, but no model is ready" else "A quick plan for the hardest minute",
        size = 20.sp,
        lineHeight = 26.sp
    )
    Spacer(Modifier.height(5.dp))
    BodyText(
        text = if (ai != null) {
            "Describe the moment and get a five-step plan: regulate now, what is in your control, exact words, what not to do, and your next 30 minutes. Your saved memory is used when it helps."
        } else {
            "Turn on AI mode and choose a provider or an on-device model to get a quick plan and exact words for this moment."
        },
        color = colors.textSecondary,
        size = 13.sp,
        lineHeight = 20.sp
    )
}

@Composable
private fun BreathCard(modifier: Modifier = Modifier) {
    val colors = LocalSteadyColors.current
    var running by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var endAt by remember { mutableStateOf(0L) }
    var remainingMs by remember { mutableStateOf(BREATH_TOTAL_MS) }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        while (true) {
            val left = (endAt - System.currentTimeMillis()).coerceAtLeast(0L)
            remainingMs = left
            if (left == 0L) {
                running = false
                finished = true
                break
            }
            delay(40)
        }
    }

    fun resetTimer() {
        running = false
        finished = false
        remainingMs = BREATH_TOTAL_MS
        endAt = 0L
    }

    val cue = when {
        running -> "Slow Nasal Exhale"
        finished -> "Urge Passed"
        else -> "Ready"
    }
    val buttonLabel = when {
        running -> "Stop"
        finished -> "Restart 15s"
        else -> "Start 15s Exhale"
    }

    SteadyCard(modifier = modifier, contentPadding = PaddingValues(24.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SectionLabel("Rule 04 Live Tool")
            Spacer(Modifier.height(5.dp))
            EditorialTitle(
                text = "15-Second Zero-JADE Breath",
                modifier = Modifier.fillMaxWidth(),
                size = 21.sp,
                lineHeight = 27.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(5.dp))
            BodyText(
                text = "Close your mouth after your single sentence. Ride out the 15-second urge to defend or over-explain.",
                modifier = Modifier.widthIn(max = 310.dp),
                color = colors.textMuted,
                size = 12.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(18.dp))

            Box(modifier = Modifier.size(184.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(176.dp)) {
                    val strokeWidth = 10.dp.toPx()
                    val radius = (size.minDimension - strokeWidth) / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)
                    drawCircle(
                        color = colors.bgSubtle,
                        radius = radius,
                        center = center,
                        style = Stroke(width = strokeWidth)
                    )
                    val fraction = (remainingMs.toFloat() / BREATH_TOTAL_MS.toFloat()).coerceIn(0f, 1f)
                    if (fraction > 0f) {
                        drawArc(
                            color = colors.accent,
                            startAngle = -90f,
                            sweepAngle = 360f * fraction,
                            useCenter = false,
                            topLeft = Offset(center.x - radius, center.y - radius),
                            size = Size(radius * 2f, radius * 2f),
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = String.format(Locale.US, "%.1f", remainingMs / 1000f),
                        color = colors.textPrimary,
                        style = TextStyle(
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        )
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = cue.uppercase(Locale.US),
                        color = colors.accent,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 340.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AccentButton(
                    text = buttonLabel,
                    onClick = {
                        if (running) {
                            resetTimer()
                        } else {
                            finished = false
                            remainingMs = BREATH_TOTAL_MS
                            endAt = System.currentTimeMillis() + BREATH_TOTAL_MS
                            running = true
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = "Reset",
                    onClick = { resetTimer() }
                )
            }
        }
    }
}

@Composable
private fun FreezeCard(
    freezeEnd: Long,
    freezeCompleted: Boolean,
    onStartFreeze: () -> Unit,
    onCancelFreeze: () -> Unit,
    onFreezeExpired: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSteadyColors.current
    var now by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(freezeEnd) {
        now = System.currentTimeMillis()
        if (freezeEnd > now) {
            while (true) {
                delay(250)
                now = System.currentTimeMillis()
                if (now >= freezeEnd) {
                    onFreezeExpired()
                    break
                }
            }
        }
    }

    val active = freezeEnd > now
    val remainingSec = if (active) ((freezeEnd - now) / 1000L).coerceAtLeast(0L) else 0L
    val hours = remainingSec / 3600L
    val minutes = (remainingSec % 3600L) / 60L
    val seconds = remainingSec % 60L
    val countdown = if (active) {
        String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    } else if (freezeCompleted) {
        "00:00:00"
    } else {
        "24:00:00"
    }
    val label = when {
        active -> "Freeze Active"
        freezeCompleted -> "Freeze Window Complete"
        else -> "No Active Freeze"
    }
    val helper = when {
        active -> "Unlocks: ${formatUnlock(freezeEnd)}"
        freezeCompleted -> "24 hours have passed. You may discuss calmly if needed."
        else -> "Tap below to start a 24-hour cooling-off window."
    }

    SteadyCard(modifier = modifier, contentPadding = PaddingValues(24.dp)) {
        Column(modifier = Modifier.fillMaxWidth()) {
            SectionLabel("Rule 03 Live Tool")
            Spacer(Modifier.height(5.dp))
            EditorialTitle("24-Hour Ultimatum Freeze", size = 21.sp, lineHeight = 27.sp)
            Spacer(Modifier.height(5.dp))
            BodyText(
                text = "Lock out impulsive breakup, moving, or money decisions for a full 24 hours. Persists across restarts.",
                color = colors.textMuted,
                size = 12.sp,
                lineHeight = 18.sp
            )
            Spacer(Modifier.height(18.dp))

            SteadyCard(
                modifier = Modifier.fillMaxWidth(),
                subtle = true,
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = label.uppercase(Locale.US),
                        color = colors.textMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = countdown,
                        color = colors.textPrimary,
                        style = TextStyle(
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                            letterSpacing = (-0.5).sp
                        )
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = helper,
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AccentButton(
                    text = if (active) "Reset to 24h" else "Start 24-Hour Freeze",
                    onClick = onStartFreeze,
                    modifier = Modifier.weight(1f)
                )
                if (active) {
                    SecondaryButton(
                        text = "Cancel",
                        onClick = onCancelFreeze
                    )
                }
            }
        }
    }
}

@Composable
private fun formatUnlock(end: Long): String {
    val locale = LocalAppStrings.current.appLanguage.locale
    return try {
        LocalDateTime.ofInstant(Instant.ofEpochMilli(end), ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("EEE, MMM d, HH:mm", locale))
    } catch (e: Exception) {
        ""
    }
}

@Composable
private fun PhrasebookCard(
    langMode: String,
    scripts: List<Script>,
    onLangModeChange: (String) -> Unit,
    onCopy: (String) -> Unit,
    onAddScript: (label: String, en: String, ru: String) -> Unit,
    onDeleteScript: (String) -> Unit,
    onToast: (String) -> Unit
) {
    val colors = LocalSteadyColors.current
    var label by remember { mutableStateOf("") }
    var english by remember { mutableStateOf("") }
    var russian by remember { mutableStateOf("") }

    SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(24.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val wide = maxWidth >= 620.dp
                if (wide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SectionLabel("Zero-Hook Scripts")
                        Spacer(Modifier.height(4.dp))
                        EditorialTitle("BIFF & Broken Record Phrasebook", size = 21.sp, lineHeight = 27.sp)
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionLabel("Zero-Hook Scripts")
                        EditorialTitle("BIFF & Broken Record Phrasebook", size = 21.sp, lineHeight = 27.sp)
                    }
                }
            }

            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val twoColumns = maxWidth >= 620.dp
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    scripts.chunked(if (twoColumns) 2 else 1).forEach { rowScripts ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            rowScripts.forEach { script ->
                                ScriptCard(
                                    script = script,
                                    onCopy = onCopy,
                                    onDelete = { onDeleteScript(script.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowScripts.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.borderMuted)
            )

            Text(
                text = "Add Custom Script",
                color = colors.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            val submit = {
                if (label.isBlank() || english.isBlank()) {
                    onToast("Add a label and an English script")
                } else {
                    onAddScript(label.trim(), english.trim(), russian.trim())
                    label = ""
                    english = ""
                    russian = ""
                    onToast("Custom script saved")
                }
            }

            BoxWithConstraints(Modifier.fillMaxWidth()) {
                if (maxWidth >= 700.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        SteadyTextField(
                            value = label,
                            onValueChange = { label = it },
                            placeholder = "Label (e.g. Noise Rule)",
                            modifier = Modifier.weight(0.9f)
                        )
                        SteadyTextField(
                            value = english,
                            onValueChange = { english = it },
                            placeholder = "English script",
                            modifier = Modifier.weight(1.6f)
                        )
                        SteadyTextField(
                            value = russian,
                            onValueChange = { russian = it },
                            placeholder = "Russian (optional)",
                            modifier = Modifier.weight(1.2f)
                        )
                        AccentButton(
                            text = "Add",
                            onClick = submit,
                            modifier = Modifier.width(92.dp)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SteadyTextField(
                            value = label,
                            onValueChange = { label = it },
                            placeholder = "Label (e.g. Noise Rule)",
                            modifier = Modifier.fillMaxWidth()
                        )
                        SteadyTextField(
                            value = english,
                            onValueChange = { english = it },
                            placeholder = "English script",
                            modifier = Modifier.fillMaxWidth()
                        )
                        SteadyTextField(
                            value = russian,
                            onValueChange = { russian = it },
                            placeholder = "Russian (optional)",
                            modifier = Modifier.fillMaxWidth()
                        )
                        AccentButton(
                            text = "Add",
                            onClick = submit,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageSelector(
    langMode: String,
    onLangModeChange: (String) -> Unit
) {
    val colors = LocalSteadyColors.current
    val options = listOf("both" to "Both", "en" to "English", "ru" to "Russian")
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.bgSubtle,
        border = BorderStroke(1.dp, colors.borderMuted)
    ) {
        Row(modifier = Modifier.padding(4.dp)) {
            options.forEach { (value, title) ->
                val selected = langMode == value
                Box(
                    modifier = Modifier
                        .background(
                            color = if (selected) colors.accent else androidx.compose.ui.graphics.Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { onLangModeChange(value) }
                        .padding(horizontal = 13.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        color = if (selected) OnAccent else colors.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ScriptCard(
    script: Script,
    onCopy: (String) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSteadyColors.current
    val appLanguage = LocalAppStrings.current.language
    val scriptText = localizedScript(script, appLanguage)
    val isCustom = script.id.startsWith("usr-")

    SteadyCard(
        modifier = modifier,
        subtle = true,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionLabel(script.label, modifier = Modifier.weight(1f), size = 11.sp)
            if (isCustom) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Delete",
                    modifier = Modifier
                        .clickable { onDelete() }
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    color = colors.textMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        if (scriptText.isNotBlank()) {
            Spacer(Modifier.height(9.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                BodyText(
                    text = scriptText,
                    modifier = Modifier.weight(1f),
                    color = colors.textPrimary,
                    size = 14.sp,
                    lineHeight = 21.sp
                )
                SecondaryButton(
                    text = "Copy",
                    onClick = { onCopy(scriptText) },
                    minHeight = 36.dp
                )
            }
        }
    }
}
