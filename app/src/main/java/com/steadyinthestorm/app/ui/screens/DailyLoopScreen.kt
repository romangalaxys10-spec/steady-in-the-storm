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
import androidx.compose.foundation.border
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.steadyinthestorm.app.ai.AiException
import com.steadyinthestorm.app.ai.AiExecutor
import com.steadyinthestorm.app.ai.AiMessage
import com.steadyinthestorm.app.ai.AppDatabase
import com.steadyinthestorm.app.ai.EVENING_FEATURE
import com.steadyinthestorm.app.ai.EVENING_FEATURE_LOCAL
import com.steadyinthestorm.app.ai.MORNING_FEATURE
import com.steadyinthestorm.app.ai.MORNING_FEATURE_LOCAL
import com.steadyinthestorm.app.ai.HumanizeText
import com.steadyinthestorm.app.ai.MemoryEntry
import com.steadyinthestorm.app.ai.SteadyInsights
import com.steadyinthestorm.app.ai.systemPrompt
import com.steadyinthestorm.app.data.Audit
import com.steadyinthestorm.app.data.Defaults
import com.steadyinthestorm.app.data.Morning
import com.steadyinthestorm.app.data.todayKey
import com.steadyinthestorm.app.i18n.AppLanguage
import com.steadyinthestorm.app.ui.AccentButton
import com.steadyinthestorm.app.ui.LocalAppStrings
import com.steadyinthestorm.app.ui.AuditCheckRow
import com.steadyinthestorm.app.ui.BodyText
import com.steadyinthestorm.app.ui.CelebrationHalo
import com.steadyinthestorm.app.ui.EditorialTitle
import com.steadyinthestorm.app.ui.juicyPress
import com.steadyinthestorm.app.ui.rememberSteadyHaptics
import com.steadyinthestorm.app.ui.LakeCompassIllustration
import com.steadyinthestorm.app.ui.LocalSteadyColors
import com.steadyinthestorm.app.ui.SecondaryButton
import com.steadyinthestorm.app.ui.SectionLabel
import com.steadyinthestorm.app.ui.SteadyCard
import com.steadyinthestorm.app.ui.SteadyTextField
import com.steadyinthestorm.app.ui.VoiceTextField
import com.steadyinthestorm.app.ui.copyToClipboard
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch

@Composable
fun DailyLoopScreen(
    mornings: Map<String, Morning>,
    audits: Map<String, Audit>,
    memories: List<MemoryEntry>,
    ai: AiExecutor?,
    db: AppDatabase,
    onOpenAiSetup: () -> Unit,
    onMemoriesChanged: () -> Unit,
    onSaveMorning: (friction: String, anchor: String) -> Unit,
    onSaveAudit: (tone: Boolean, oneshot: Boolean, freeze: Boolean, jade: Boolean, note: String) -> Unit,
    onClearData: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = remember { todayKey() }
    val todayMorning = mornings[today]
    val todayAudit = audits[today]

    var friction by remember(today, todayMorning) {
        mutableStateOf(
            todayMorning?.friction?.takeIf { it in Defaults.frictions } ?: Defaults.frictions.first()
        )
    }
    var anchor by remember(today, todayMorning) {
        mutableStateOf(
            todayMorning?.anchor?.takeIf { it in Defaults.anchors } ?: Defaults.anchors.first()
        )
    }
    var tone by remember(today, todayAudit) { mutableStateOf(todayAudit?.tone ?: false) }
    var oneshot by remember(today, todayAudit) { mutableStateOf(todayAudit?.oneshot ?: false) }
    var freeze by remember(today, todayAudit) { mutableStateOf(todayAudit?.freeze ?: false) }
    var jade by remember(today, todayAudit) { mutableStateOf(todayAudit?.jade ?: false) }
    var note by remember(today, todayAudit) { mutableStateOf(todayAudit?.note ?: "") }

    var activeStep by rememberSaveable(today) {
        mutableStateOf(if (todayMorning == null) 0 else 1)
    }
    var showWhy by remember { mutableStateOf(false) }
    var showMorningAi by remember { mutableStateOf(false) }
    var showEveningAi by remember { mutableStateOf(false) }
    var showLog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }

    val morningDone = todayMorning != null
    val eveningDone = todayAudit != null
    val doneCount = (if (morningDone) 1 else 0) + (if (eveningDone) 1 else 0)
    val summary = remember(audits, memories, today) { SteadyInsights.summarize(audits, memories, today) }
    val haptics = rememberSteadyHaptics()
    var celebrate by remember(today) { mutableStateOf(false) }
    var previousDone by remember(today) { mutableIntStateOf(doneCount) }
    LaunchedEffect(doneCount) {
        if (doneCount == 2 && previousDone < 2) {
            celebrate = true
            haptics.success()
        }
        previousDone = doneCount
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 1080.dp)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SteadySummaryCard(summary = summary)

            LoopHeader(
                today = today,
                doneCount = doneCount,
                celebrate = celebrate,
                morningDone = morningDone,
                eveningDone = eveningDone,
                activeStep = activeStep,
                onStepChange = { activeStep = it },
                showWhy = showWhy,
                onWhyChange = { showWhy = it }
            )

            BoxWithConstraints(Modifier.fillMaxWidth()) {
                if (maxWidth >= 760.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        MorningStepCard(
                            modifier = Modifier.weight(1f),
                            friction = friction,
                            onFrictionChange = { friction = it },
                            anchor = anchor,
                            onAnchorChange = { anchor = it },
                            saved = morningDone,
                            today = today,
                            ai = ai,
                            db = db,
                            showAi = showMorningAi,
                            onShowAiChange = { showMorningAi = it },
                            onMemoriesChanged = onMemoriesChanged,
                            onToast = onToast,
                            onOpenAiSetup = onOpenAiSetup,
                            onComplete = {
                                onSaveMorning(friction, anchor)
                                onToast("Morning done")
                            },
                            onNext = { activeStep = 1 }
                        )
                        EveningStepCard(
                            modifier = Modifier.weight(1f),
                            tone = tone,
                            onToneChange = { tone = it },
                            oneshot = oneshot,
                            onOneshotChange = { oneshot = it },
                            freeze = freeze,
                            onFreezeChange = { freeze = it },
                            jade = jade,
                            onJadeChange = { jade = it },
                            note = note,
                            onNoteChange = { note = it },
                            saved = eveningDone,
                            today = today,
                            ai = ai,
                            morning = todayMorning,
                            db = db,
                            showAi = showEveningAi,
                            onShowAiChange = { showEveningAi = it },
                            onMemoriesChanged = onMemoriesChanged,
                            onToast = onToast,
                            onOpenAiSetup = onOpenAiSetup,
                            onSave = {
                                onSaveAudit(tone, oneshot, freeze, jade, note.trim())
                                onToast("Evening done")
                            }
                        )
                    }
                } else {
                    AnimatedContent(
                        targetState = activeStep,
                        transitionSpec = {
                            (fadeIn(animationSpec = tween(180)) + slideInHorizontally { it / 12 }) togetherWith
                                (fadeOut(animationSpec = tween(140)) + slideOutHorizontally { -it / 12 })
                        },
                        label = "dailyStep"
                    ) { step ->
                    if (step == 0) {
                    MorningStepCard(
                        modifier = Modifier.fillMaxWidth(),
                        friction = friction,
                        onFrictionChange = { friction = it },
                        anchor = anchor,
                        onAnchorChange = { anchor = it },
                        saved = morningDone,
                        today = today,
                        ai = ai,
                        db = db,
                        showAi = showMorningAi,
                        onShowAiChange = { showMorningAi = it },
                        onMemoriesChanged = onMemoriesChanged,
                        onToast = onToast,
                        onOpenAiSetup = onOpenAiSetup,
                        onComplete = {
                            haptics.success()
                            onSaveMorning(friction, anchor)
                            activeStep = 1
                            onToast("Morning done. Next: evening check")
                        },
                        onNext = { activeStep = 1 }
                    )
                } else {
                    EveningStepCard(
                        modifier = Modifier.fillMaxWidth(),
                        tone = tone,
                        onToneChange = { tone = it },
                        oneshot = oneshot,
                        onOneshotChange = { oneshot = it },
                        freeze = freeze,
                        onFreezeChange = { freeze = it },
                        jade = jade,
                        onJadeChange = { jade = it },
                        note = note,
                        onNoteChange = { note = it },
                        saved = eveningDone,
                        today = today,
                        ai = ai,
                        morning = todayMorning,
                        db = db,
                        showAi = showEveningAi,
                        onShowAiChange = { showEveningAi = it },
                        onMemoriesChanged = onMemoriesChanged,
                        onToast = onToast,
                        onOpenAiSetup = onOpenAiSetup,
                        onSave = {
                            haptics.success()
                            onSaveAudit(tone, oneshot, freeze, jade, note.trim())
                            onToast("Both steps done today")
                        }
                    )
                    }
                    }
                }
            }

            SecondaryButton(
                text = if (showLog) "Hide past days" else "See past days",
                onClick = { showLog = !showLog },
                modifier = Modifier.fillMaxWidth(),
                minHeight = 44.dp
            )
            if (showLog) {
                AuditLogCard(
                    audits = audits,
                    onExportEmpty = { onToast("No saved entries to export") },
                    onExported = { onToast("Markdown log copied to clipboard") },
                    onExportFailed = { onToast("Could not export log") },
                    onClearRequested = { showClearDialog = true }
                )
            }
        }
    }

    if (showClearDialog) {
        ClearDataDialog(
            onDismiss = { showClearDialog = false },
            onConfirm = {
                showClearDialog = false
                onClearData()
                onToast("All local data cleared")
            }
        )
    }
}

@Composable
private fun LoopHeader(
    today: String,
    doneCount: Int,
    celebrate: Boolean,
    morningDone: Boolean,
    eveningDone: Boolean,
    activeStep: Int,
    onStepChange: (Int) -> Unit,
    showWhy: Boolean,
    onWhyChange: (Boolean) -> Unit
) {
    val colors = LocalSteadyColors.current
    val appLanguage = LocalAppStrings.current.language
    val formattedDate = remember(today, appLanguage) {
        try {
            LocalDate.parse(today)
                .format(
                    DateTimeFormatter.ofPattern(
                        "EEE, MMM d",
                        AppLanguage.fromCode(appLanguage).locale
                    )
                )
        } catch (_: Exception) {
            today
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = colors.bgSubtle,
                border = BorderStroke(1.dp, colors.borderMuted)
            ) {
                Text(
                    text = formattedDate,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                CelebrationHalo(visible = celebrate && doneCount == 2)
                Text(
                    text = if (doneCount == 2) "2 of 2 done. That counts." else "$doneCount of 2 done today",
                    color = colors.accent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            EditorialTitle("Today's 2-minute loop", size = 26.sp, lineHeight = 32.sp)
            Text(
                text = "One tap now. One tap tonight.",
                color = colors.textSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp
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
                    .fillMaxWidth(doneCount / 2f)
                    .fillMaxSize()
                    .background(colors.accent)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StepTab(
                modifier = Modifier.weight(1f),
                number = "1",
                title = "Morning",
                time = "30 sec",
                done = morningDone,
                active = activeStep == 0,
                onClick = { onStepChange(0) }
            )
            StepTab(
                modifier = Modifier.weight(1f),
                number = "2",
                title = "Evening",
                time = "90 sec",
                done = eveningDone,
                active = activeStep == 1,
                onClick = { onStepChange(1) }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = if (showWhy) "Hide why" else "Why this helps",
                modifier = Modifier
                    .clickable { onWhyChange(!showWhy) }
                    .padding(vertical = 4.dp, horizontal = 6.dp),
                color = colors.textMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (showWhy) {
            SteadyCard(contentPadding = PaddingValues(18.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BodyText(
                        text = "Rules become automatic when practiced in calm moments. 30 seconds in the morning, 90 seconds at night. No self-punishment.",
                        size = 14.sp,
                        lineHeight = 21.sp
                    )
                    LakeCompassIllustration(
                        Modifier
                            .widthIn(max = 240.dp)
                            .align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}

@Composable
private fun StepTab(
    number: String,
    title: String,
    time: String,
    done: Boolean,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSteadyColors.current
    Surface(
        modifier = modifier.juicyPress(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = when {
            active -> colors.accentSoft
            done -> colors.bgSubtle
            else -> colors.bgPrimary
        },
        contentColor = colors.textPrimary,
        border = BorderStroke(
            1.dp,
            when {
                active || done -> colors.accent.copy(alpha = 0.6f)
                else -> colors.borderMuted
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (done) colors.accent else colors.bgSubtle),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (done) "✓" else number,
                    translate = false,
                    color = if (done) colors.onAccent else colors.textMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(9.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = if (active) colors.accent else colors.textPrimary,
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = time,
                    color = colors.textMuted,
                    fontSize = 11.sp,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@Composable
private fun StepBadge(step: String, time: String, done: Boolean) {
    val colors = LocalSteadyColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        SectionLabel(step)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(
                shape = RoundedCornerShape(50),
                color = colors.bgSubtle,
                border = BorderStroke(1.dp, colors.borderMuted)
            ) {
                Text(
                    text = time,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    color = colors.textMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (done) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = colors.accentSoft
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "✓",
                            translate = false,
                            color = colors.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Done",
                            modifier = Modifier.padding(start = 3.dp),
                            color = colors.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChoiceOptionList(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    val colors = LocalSteadyColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            val isSelected = option == selected
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .juicyPress { onSelect(option) },
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) colors.accentSoft else colors.bgSubtle,
                contentColor = colors.textPrimary,
                border = BorderStroke(
                    1.dp,
                    if (isSelected) colors.accent else colors.borderMuted
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (isSelected) colors.accent else Color.Transparent)
                            .then(
                                if (isSelected) Modifier
                                else Modifier.border(1.5.dp, colors.border, RoundedCornerShape(50))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Text(
                                text = "✓",
                                translate = false,
                                color = colors.onAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.width(11.dp))
                    Text(
                        text = option,
                        modifier = Modifier.weight(1f),
                        color = if (isSelected) colors.textPrimary else colors.textSecondary,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
private fun StepDoneBanner(
    message: String,
    nextLabel: String? = null,
    onNext: (() -> Unit)? = null
) {
    val colors = LocalSteadyColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = colors.accentSoft,
        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "✓",
                    translate = false,
                    color = colors.accent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = message,
                    modifier = Modifier.padding(start = 6.dp),
                    color = colors.accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            if (nextLabel != null && onNext != null) {
                SecondaryButton(
                    text = nextLabel,
                    onClick = onNext,
                    modifier = Modifier.fillMaxWidth(),
                    minHeight = 42.dp
                )
            }
        }
    }
}

@Composable
private fun MorningStepCard(
    friction: String,
    onFrictionChange: (String) -> Unit,
    anchor: String,
    onAnchorChange: (String) -> Unit,
    saved: Boolean,
    today: String,
    ai: AiExecutor?,
    db: AppDatabase,
    showAi: Boolean,
    onShowAiChange: (Boolean) -> Unit,
    onMemoriesChanged: () -> Unit,
    onToast: (String) -> Unit,
    onOpenAiSetup: () -> Unit,
    onComplete: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSteadyColors.current
    SteadyCard(modifier = modifier, contentPadding = PaddingValues(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            StepBadge("STEP 1 OF 2", "30 sec", saved)
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                EditorialTitle("What might set you off today?", size = 22.sp, lineHeight = 28.sp)
                Text(
                    text = "Tap one. That's it.",
                    color = colors.textMuted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
            ChoiceOptionList(Defaults.frictions, friction, onFrictionChange)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "What will your body do?",
                    color = colors.textSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                ChoiceOptionList(Defaults.anchors, anchor, onAnchorChange)
            }

            AccentButton(
                text = if (saved) "Update my plan" else "Save my plan",
                onClick = onComplete,
                modifier = Modifier.fillMaxWidth(),
                minHeight = 54.dp
            )

            if (saved) {
                StepDoneBanner("Morning done", nextLabel = "Next: Evening check", onNext = onNext)
            }

            SecondaryButton(
                text = if (showAi) "Hide AI plan" else "Want an AI plan? (optional)",
                onClick = { onShowAiChange(!showAi) },
                modifier = Modifier.fillMaxWidth(),
                minHeight = 44.dp
            )
            if (showAi) {
                DailyAiSection(
                    mode = "morning",
                    ai = ai,
                    today = today,
                    morningFriction = friction,
                    morningAnchor = anchor,
                    morning = null,
                    tone = false,
                    oneshot = false,
                    freeze = false,
                    jade = false,
                    note = "",
                    db = db,
                    onMemoriesChanged = onMemoriesChanged,
                    onToast = onToast,
                    onOpenAiSetup = onOpenAiSetup
                )
            }
        }
    }
}

@Composable
private fun EveningStepCard(
    tone: Boolean,
    onToneChange: (Boolean) -> Unit,
    oneshot: Boolean,
    onOneshotChange: (Boolean) -> Unit,
    freeze: Boolean,
    onFreezeChange: (Boolean) -> Unit,
    jade: Boolean,
    onJadeChange: (Boolean) -> Unit,
    note: String,
    onNoteChange: (String) -> Unit,
    saved: Boolean,
    onSave: () -> Unit,
    today: String,
    ai: AiExecutor?,
    morning: Morning?,
    db: AppDatabase,
    showAi: Boolean,
    onShowAiChange: (Boolean) -> Unit,
    onMemoriesChanged: () -> Unit,
    onToast: (String) -> Unit,
    onOpenAiSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSteadyColors.current
    SteadyCard(modifier = modifier, contentPadding = PaddingValues(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            StepBadge("STEP 2 OF 2", "90 sec", saved)
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                EditorialTitle("How did today go?", size = 22.sp, lineHeight = 28.sp)
                Text(
                    text = "Tap what you did. Missing one is fine.",
                    color = colors.textMuted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AuditCheckRow(checked = tone, onCheckedChange = onToneChange, label = "Kept my tone")
                AuditCheckRow(checked = oneshot, onCheckedChange = onOneshotChange, label = "Did one fix, then stopped")
                AuditCheckRow(checked = freeze, onCheckedChange = onFreezeChange, label = "No big decisions while heated")
                AuditCheckRow(checked = jade, onCheckedChange = onJadeChange, label = "Didn't justify or over-explain")
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "One thing that tripped me (optional)",
                    color = colors.textSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                VoiceTextField(
                    value = note,
                    onValueChange = onNoteChange,
                    placeholder = "Just a few words, no self-blame...",
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    minLines = 1,
                    maxLines = 3,
                    onStatus = onToast
                )
            }

            AccentButton(
                text = if (saved) "Update tonight's check" else "Save tonight's check",
                onClick = onSave,
                modifier = Modifier.fillMaxWidth(),
                minHeight = 54.dp
            )

            if (saved) {
                StepDoneBanner("Saved. Both steps done today")
            }

            SecondaryButton(
                text = if (showAi) "Hide AI review" else "Want an AI review? (optional)",
                onClick = { onShowAiChange(!showAi) },
                modifier = Modifier.fillMaxWidth(),
                minHeight = 44.dp
            )
            if (showAi) {
                DailyAiSection(
                    mode = "evening",
                    ai = ai,
                    today = today,
                    morningFriction = morning?.friction ?: "",
                    morningAnchor = morning?.anchor ?: "",
                    morning = morning,
                    tone = tone,
                    oneshot = oneshot,
                    freeze = freeze,
                    jade = jade,
                    note = note,
                    db = db,
                    onMemoriesChanged = onMemoriesChanged,
                    onToast = onToast,
                    onOpenAiSetup = onOpenAiSetup
                )
            }
        }
    }
}

@Composable
private fun DailyAiSection(
    mode: String,
    ai: AiExecutor?,
    today: String,
    morningFriction: String,
    morningAnchor: String,
    morning: Morning?,
    tone: Boolean,
    oneshot: Boolean,
    freeze: Boolean,
    jade: Boolean,
    note: String,
    db: AppDatabase,
    onMemoriesChanged: () -> Unit,
    onToast: (String) -> Unit,
    onOpenAiSetup: () -> Unit
) {
    val colors = LocalSteadyColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isMorning = mode == "morning"
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<String?>(null) }

    val run: () -> Unit = run@{
        if (loading) return@run
        val currentAi = ai ?: return@run
        loading = true
        error = null
        result = null
        scope.launch {
            try {
                val userMessage = if (isMorning) {
                    buildString {
                        append("Date: ").append(today)
                        append("\nExpected friction today: ").append(morningFriction)
                        append("\nPhysical anchor I chose: ").append(morningAnchor)
                        append("\nCreate my 30-second premeditatio plan for today.")
                    }
                } else {
                    buildString {
                        append("Date: ").append(today)
                        if (morning != null) {
                            append("\nMorning plan: expected friction = ").append(morning.friction)
                            append("; anchor = ").append(morning.anchor)
                        } else {
                            append("\nMorning rehearsal: not saved today.")
                        }
                        append("\nEvening audit:\n")
                        append("- Held the Tone Gate: ").append(if (tone) "Yes" else "No").append("\n")
                        append("- Stopped after One-Shot Fix: ").append(if (oneshot) "Yes" else "No").append("\n")
                        append("- Enforced 24-Hour Freeze (or N/A): ").append(if (freeze) "Yes" else "No").append("\n")
                        append("- Avoided JADE: ").append(if (jade) "Yes" else "No").append("\n")
                        append("- What trigger bypassed a rule today: ").append(note.trim().ifBlank { "No note" })
                        append("\nWrite my evening review.")
                    }
                }
                val system = if (isMorning) {
                    systemPrompt(currentAi, MORNING_FEATURE, MORNING_FEATURE_LOCAL)
                } else {
                    systemPrompt(currentAi, EVENING_FEATURE, EVENING_FEATURE_LOCAL)
                }
                val rawReply = currentAi.generate(
                    systemPrompt = system,
                    messages = listOf(AiMessage("user", userMessage)),
                    maxTokens = if (currentAi.isLocal) 650 else 2048
                )
                val reply = HumanizeText.cleanReply(rawReply)
                if (reply.isBlank()) throw AiException("The model returned an empty response.")
                result = reply
                loading = false
                db.addInsight(
                    kind = if (isMorning) "Morning Plan" else "Evening Review",
                    title = (if (isMorning) "Morning Plan · " else "Evening Review · ") + today,
                    situation = userMessage,
                    content = reply
                )
            } catch (e: Exception) {
                loading = false
                error = e.message ?: "Something went wrong. Try again."
            }
        }
    }

    if (ai == null) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = colors.bgSubtle,
            contentColor = colors.textPrimary,
            border = BorderStroke(1.dp, colors.borderMuted)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isMorning) "AI MORNING PLAN" else "AI EVENING REVIEW",
                    color = colors.accent,
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp
                )
                Text(
                    text = if (isMorning) {
                        "Turn on AI for a personal 30-second plan with if-then triggers and exact words, built from your choices above and your memory."
                    } else {
                        "Turn on AI for a warm, honest review of this audit with one adjustment for tomorrow, built from your answers and your memory."
                    },
                    color = colors.textSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
                SecondaryButton(
                    text = "Set up AI",
                    onClick = onOpenAiSetup,
                    modifier = Modifier.fillMaxWidth(),
                    minHeight = 40.dp
                )
            }
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SecondaryButton(
            text = when {
                loading -> "Working..."
                isMorning -> "Build my AI morning plan"
                else -> "Get my AI evening review"
            },
            onClick = run,
            modifier = Modifier.fillMaxWidth(),
            minHeight = 42.dp
        )
        if (loading) {
            AiLoadingCard(
                text = if (ai.isLocal) "Running the on-device model..." else "Steady is writing this with your memory and today's answers..."
            )
        }
        error?.let { AiErrorCard(message = it) }
        result?.let { reply ->
            AiResultCard(
                title = if (isMorning) "Morning Plan" else "Evening Review",
                content = reply,
                onCopy = {
                    if (copyToClipboard(context, reply)) onToast("Copied to clipboard")
                    else onToast("Could not copy text")
                },
                savedLabel = "Saved to AI Coach > Saved"
            )
        }
    }
}

@Composable
private fun AuditLogCard(
    audits: Map<String, Audit>,
    onExportEmpty: () -> Unit,
    onExported: () -> Unit,
    onExportFailed: () -> Unit,
    onClearRequested: () -> Unit
) {
    val colors = LocalSteadyColors.current
    val context = LocalContext.current
    val dates = remember(audits) { audits.keys.sorted().reversed() }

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
                        Column(modifier = Modifier.weight(1f)) {
                            EditorialTitle("Saved Audit Log", size = 20.sp, lineHeight = 26.sp)
                            Spacer(Modifier.height(3.dp))
                            BodyText(
                                text = "Only real entries saved by you are shown here.",
                                color = colors.textMuted,
                                size = 12.sp,
                                lineHeight = 18.sp
                            )
                        }
                        SecondaryButton(
                            text = "Export Log (Markdown)",
                            onClick = {
                                if (audits.isEmpty()) {
                                    onExportEmpty()
                                } else {
                                    val markdown = buildMarkdownLog(audits)
                                    if (copyToClipboard(context, markdown)) onExported() else onExportFailed()
                                }
                            }
                        )
                        SecondaryButton(
                            text = "Clear Data",
                            onClick = onClearRequested,
                            contentColor = colors.accent
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column {
                            EditorialTitle("Saved Audit Log", size = 20.sp, lineHeight = 26.sp)
                            Spacer(Modifier.height(3.dp))
                            BodyText(
                                text = "Only real entries saved by you are shown here.",
                                color = colors.textMuted,
                                size = 12.sp,
                                lineHeight = 18.sp
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SecondaryButton(
                                text = "Export Log (Markdown)",
                                onClick = {
                                    if (audits.isEmpty()) {
                                        onExportEmpty()
                                    } else {
                                        val markdown = buildMarkdownLog(audits)
                                        if (copyToClipboard(context, markdown)) onExported() else onExportFailed()
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            SecondaryButton(
                                text = "Clear Data",
                                onClick = onClearRequested,
                                contentColor = colors.accent,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (dates.isEmpty()) {
                SteadyCard(
                    modifier = Modifier.fillMaxWidth(),
                    subtle = true,
                    contentPadding = PaddingValues(24.dp)
                ) {
                    Text(
                        text = "No audit entries saved yet. Complete your first evening audit above to begin tracking.",
                        modifier = Modifier.fillMaxWidth(),
                        color = colors.textMuted,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    dates.forEach { date ->
                        audits[date]?.let { entry ->
                            AuditEntryCard(entry)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuditEntryCard(entry: Audit) {
    val colors = LocalSteadyColors.current
    SteadyCard(
        modifier = Modifier.fillMaxWidth(),
        subtle = true,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = entry.date,
                color = colors.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "AUDIT",
                color = colors.textMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusMark("Tone", entry.tone, Modifier.weight(1f))
            StatusMark("1-Shot", entry.oneshot, Modifier.weight(1f))
            StatusMark("24h", entry.freeze, Modifier.weight(1f))
            StatusMark("No JADE", entry.jade, Modifier.weight(1f))
        }
        if (entry.note.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "TRIGGER NOTE",
                color = colors.textMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp
            )
            Spacer(Modifier.height(3.dp))
            BodyText(
                text = entry.note,
                color = colors.textSecondary,
                size = 13.sp,
                lineHeight = 19.sp
            )
        }
    }
}

@Composable
private fun StatusMark(label: String, value: Boolean, modifier: Modifier = Modifier) {
    val colors = LocalSteadyColors.current
    Column(
        modifier = modifier
            .background(colors.bgPrimary, RoundedCornerShape(8.dp))
            .padding(horizontal = 5.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = colors.textMuted,
            fontSize = 10.sp,
            lineHeight = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = if (value) "Yes" else "No",
            color = if (value) colors.accent else colors.textMuted,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun buildMarkdownLog(audits: Map<String, Audit>): String {
    val builder = StringBuilder()
    builder.appendLine("# Steady in the Storm: Audit Log")
    builder.appendLine()
    builder.appendLine("| Date | Tone Gate | One-Shot Fix | 24h Freeze | Zero JADE | Trigger Note |")
    builder.appendLine("| --- | :---: | :---: | :---: | :---: | --- |")
    audits.keys.sorted().forEach { date ->
        val entry = audits.getValue(date)
        val note = entry.note
            .replace("|", "/")
            .replace("\n", " ")
            .ifBlank { "-" }
        builder.appendLine(
            "| $date | ${if (entry.tone) "Yes" else "No"} | ${if (entry.oneshot) "Yes" else "No"} | " +
                "${if (entry.freeze) "Yes" else "No"} | ${if (entry.jade) "Yes" else "No"} | $note |"
        )
    }
    return builder.toString().trimEnd()
}

@Composable
private fun ClearDataDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val colors = LocalSteadyColors.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 400.dp),
                shape = RoundedCornerShape(16.dp),
                color = colors.bgElevated,
                contentColor = colors.textPrimary,
                border = BorderStroke(1.dp, colors.borderMuted)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    EditorialTitle("Clear Saved Data?", size = 21.sp, lineHeight = 27.sp)
                    BodyText(
                        text = "This will permanently remove your saved audit log, morning rehearsals, active freeze timer, and custom scripts from this device.",
                        size = 14.sp,
                        lineHeight = 21.sp
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SecondaryButton(
                            text = "Cancel",
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        )
                        AccentButton(
                            text = "Yes, Clear All",
                            onClick = onConfirm,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
