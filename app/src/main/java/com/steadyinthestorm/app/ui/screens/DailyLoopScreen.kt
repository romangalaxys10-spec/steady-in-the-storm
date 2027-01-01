package com.steadyinthestorm.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import com.steadyinthestorm.app.ui.LText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.steadyinthestorm.app.ui.EditorialTitle
import com.steadyinthestorm.app.ui.LakeCompassIllustration
import com.steadyinthestorm.app.ui.LocalSteadyColors
import com.steadyinthestorm.app.ui.SecondaryButton
import com.steadyinthestorm.app.ui.SectionLabel
import com.steadyinthestorm.app.ui.SteadyCard
import com.steadyinthestorm.app.ui.SteadyTextField
import com.steadyinthestorm.app.ui.copyToClipboard
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun DailyLoopScreen(
    mornings: Map<String, Morning>,
    audits: Map<String, Audit>,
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
    var showClearDialog by remember { mutableStateOf(false) }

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
            DailyHeader(today)

            BoxWithConstraints(Modifier.fillMaxWidth()) {
                if (maxWidth >= 760.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        MorningCard(
                            modifier = Modifier.weight(1f),
                            friction = friction,
                            onFrictionChange = { friction = it },
                            anchor = anchor,
                            onAnchorChange = { anchor = it },
                            saved = todayMorning != null,
                            today = today,
                            ai = ai,
                            db = db,
                            onMemoriesChanged = onMemoriesChanged,
                            onToast = onToast,
                            onOpenAiSetup = onOpenAiSetup,
                            onComplete = {
                                onSaveMorning(friction, anchor)
                                onToast("Morning rehearsal logged")
                            }
                        )
                        EveningCard(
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
                            today = today,
                            ai = ai,
                            morning = todayMorning,
                            db = db,
                            onMemoriesChanged = onMemoriesChanged,
                            onToast = onToast,
                            onOpenAiSetup = onOpenAiSetup,
                            onSave = {
                                onSaveAudit(tone, oneshot, freeze, jade, note.trim())
                                onToast("Today's audit saved")
                            }
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        MorningCard(
                            modifier = Modifier.fillMaxWidth(),
                            friction = friction,
                            onFrictionChange = { friction = it },
                            anchor = anchor,
                            onAnchorChange = { anchor = it },
                            saved = todayMorning != null,
                            today = today,
                            ai = ai,
                            db = db,
                            onMemoriesChanged = onMemoriesChanged,
                            onToast = onToast,
                            onOpenAiSetup = onOpenAiSetup,
                            onComplete = {
                                onSaveMorning(friction, anchor)
                                onToast("Morning rehearsal logged")
                            }
                        )
                        EveningCard(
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
                            today = today,
                            ai = ai,
                            morning = todayMorning,
                            db = db,
                            onMemoriesChanged = onMemoriesChanged,
                            onToast = onToast,
                            onOpenAiSetup = onOpenAiSetup,
                            onSave = {
                                onSaveAudit(tone, oneshot, freeze, jade, note.trim())
                                onToast("Today's audit saved")
                            }
                        )
                    }
                }
            }

            AuditLogCard(
                audits = audits,
                onExportEmpty = { onToast("No saved entries to export") },
                onExported = { onToast("Markdown log copied to clipboard") },
                onExportFailed = { onToast("Could not export log") },
                onClearRequested = { showClearDialog = true }
            )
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
private fun DailyHeader(today: String) {
    val colors = LocalSteadyColors.current
    val appLanguage = LocalAppStrings.current.language
    val formattedDate = remember(today, appLanguage) {
        try {
            LocalDate.parse(today)
                .format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", AppLanguage.fromCode(appLanguage).locale))
        } catch (e: Exception) {
            today
        }
    }

    SteadyCard(contentPadding = PaddingValues(24.dp)) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val wide = maxWidth >= 700.dp
            if (wide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HeaderCopy(formattedDate)
                    }
                    LakeCompassIllustration(Modifier.width(300.dp))
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HeaderCopy(formattedDate)
                    LakeCompassIllustration(
                        Modifier
                            .widthIn(max = 300.dp)
                            .align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderCopy(formattedDate: String) {
    val colors = LocalSteadyColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel("Daily 2-Minute Embedding Loop")
        EditorialTitle("Rehearse Outside of Combat", size = 28.sp, lineHeight = 34.sp)
        BodyText(
            text = "Rules become automatic when practiced in calm moments. Spend 30 seconds each morning preparing for friction (Premeditatio Malorum) and 90 seconds each evening auditing your consistency without self-punishment."
        )
        Text(
            text = "Today: $formattedDate",
            color = colors.accent,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 18.sp
        )
    }
}

@Composable
private fun MorningCard(
    friction: String,
    onFrictionChange: (String) -> Unit,
    anchor: String,
    onAnchorChange: (String) -> Unit,
    saved: Boolean,
    today: String,
    ai: AiExecutor?,
    db: AppDatabase,
    onMemoriesChanged: () -> Unit,
    onToast: (String) -> Unit,
    onOpenAiSetup: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSteadyColors.current
    SteadyCard(modifier = modifier, contentPadding = PaddingValues(24.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    SectionLabel("Morning (30 Seconds)")
                    Spacer(Modifier.height(4.dp))
                    EditorialTitle("Premeditatio Malorum", size = 20.sp, lineHeight = 26.sp)
                }
                if (saved) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.accentSoft
                    ) {
                        Text(
                            text = "Done Today",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            color = colors.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Expected Friction Point Today",
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                SelectField(
                    selected = friction,
                    options = Defaults.frictions,
                    onSelect = onFrictionChange
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Physical Anchor to Execute",
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                SelectField(
                    selected = anchor,
                    options = Defaults.anchors,
                    onSelect = onAnchorChange
                )
            }

            AccentButton(
                text = "Mark Morning Rehearsal Complete",
                onClick = onComplete,
                modifier = Modifier.fillMaxWidth()
            )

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

@Composable
private fun SelectField(
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    val colors = LocalSteadyColors.current
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true },
            shape = RoundedCornerShape(12.dp),
            color = colors.bgPrimary,
            contentColor = colors.textPrimary,
            border = BorderStroke(1.dp, colors.border)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selected,
                    modifier = Modifier.weight(1f),
                    color = colors.textPrimary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Outlined.ExpandMore,
                    contentDescription = "Open list",
                    tint = colors.textMuted
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(colors.bgElevated)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            color = if (option == selected) colors.accent else colors.textPrimary,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            fontWeight = if (option == selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun EveningCard(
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
    onSave: () -> Unit,
    today: String,
    ai: AiExecutor?,
    morning: Morning?,
    db: AppDatabase,
    onMemoriesChanged: () -> Unit,
    onToast: (String) -> Unit,
    onOpenAiSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSteadyColors.current
    SteadyCard(modifier = modifier, contentPadding = PaddingValues(24.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column {
                SectionLabel("Evening (90 Seconds)")
                Spacer(Modifier.height(4.dp))
                EditorialTitle("Seneca Binary Audit", size = 20.sp, lineHeight = 26.sp)
            }

            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                AuditCheckRow(
                    checked = tone,
                    onCheckedChange = onToneChange,
                    label = "Held the Tone Gate"
                )
                AuditCheckRow(
                    checked = oneshot,
                    onCheckedChange = onOneshotChange,
                    label = "Stopped after One-Shot Fix"
                )
                AuditCheckRow(
                    checked = freeze,
                    onCheckedChange = onFreezeChange,
                    label = "Enforced 24-Hour Freeze (or N/A)"
                )
                AuditCheckRow(
                    checked = jade,
                    onCheckedChange = onJadeChange,
                    label = "Avoided JADE (Justify, Argue, Defend, Explain)"
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "What trigger bypassed a rule today?",
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                SteadyTextField(
                    value = note,
                    onValueChange = onNoteChange,
                    placeholder = "Optional brief note without self-judgment...",
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    minLines = 2
                )
            }

            AccentButton(
                text = "Save Today's Audit",
                onClick = onSave,
                modifier = Modifier.fillMaxWidth()
            )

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
                val reply = currentAi.generate(
                    systemPrompt = system,
                    messages = listOf(AiMessage("user", userMessage)),
                    maxTokens = if (currentAi.isLocal) 650 else 1000
                ).trim()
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
