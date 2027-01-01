package com.steadyinthestorm.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import com.steadyinthestorm.app.ui.LText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.steadyinthestorm.app.ai.AiExecutor
import com.steadyinthestorm.app.ai.AppDatabase
import com.steadyinthestorm.app.ai.Therapist
import com.steadyinthestorm.app.ui.AccentButton
import com.steadyinthestorm.app.ui.AiMarkdown
import com.steadyinthestorm.app.ui.BodyText
import com.steadyinthestorm.app.ui.EditorialTitle
import com.steadyinthestorm.app.ui.InfoBox
import com.steadyinthestorm.app.ui.LocalSteadyColors
import com.steadyinthestorm.app.ui.SecondaryButton
import com.steadyinthestorm.app.ui.SectionLabel
import com.steadyinthestorm.app.ui.SteadyCard

const val COACH_CHAT = "chat"
const val COACH_SOS = "sos"
const val COACH_REPLY = "reply"
const val COACH_TOOLBOX = "toolbox"
const val COACH_DEBRIEF = "debrief"
const val COACH_SAVED = "saved"

private val coachTabs = listOf(
    COACH_CHAT to "Chat",
    COACH_SOS to "Quick SOS",
    COACH_REPLY to "Reply Lab",
    COACH_TOOLBOX to "Toolbox",
    COACH_DEBRIEF to "Debrief",
    COACH_SAVED to "Saved"
)

@Composable
fun CoachScreen(
    ai: AiExecutor?,
    aiEnabled: Boolean,
    aiStatusTitle: String,
    aiStatusDetail: String,
    section: String,
    onSectionChange: (String) -> Unit,
    draftSituation: String,
    onDraftSituationChange: (String) -> Unit,
    db: AppDatabase,
    therapists: List<Therapist>,
    activeTherapistId: String,
    roundtableEnabled: Boolean,
    roundtableTherapistIds: List<String>,
    onSelectTherapist: (String) -> Unit,
    onRoundtableEnabledChange: (Boolean) -> Unit,
    onRoundtableTherapistIdsChange: (List<String>) -> Unit,
    onToolboxChanged: () -> Unit,
    memoryCount: Int,
    onMemoriesChanged: () -> Unit,
    onAddPhrasebookScript: (label: String, en: String, ru: String) -> Unit,
    onOpenAiSetup: () -> Unit,
    onOpenMemory: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTherapist = therapists.firstOrNull { it.id == activeTherapistId } ?: therapists.firstOrNull()
    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 1080.dp)
                .fillMaxHeight()
        ) {
            if (ai == null) {
                CoachGate(
                    aiEnabled = aiEnabled,
                    aiStatusTitle = aiStatusTitle,
                    aiStatusDetail = aiStatusDetail,
                    onOpenAiSetup = onOpenAiSetup,
                    onOpenMemory = onOpenMemory
                )
            } else {
                CoachTopBar(ai = ai, section = section, onSectionChange = onSectionChange)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (section) {
                        COACH_SOS -> QuickSosPanel(
                            ai = ai,
                            db = db,
                            therapist = activeTherapist,
                            onToast = onToast,
                            onStartDebrief = { situation ->
                                onDraftSituationChange(situation)
                                onSectionChange(COACH_DEBRIEF)
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                        COACH_REPLY -> ReplyLabPanel(
                            ai = ai,
                            db = db,
                            therapist = activeTherapist,
                            onAddPhrasebookScript = onAddPhrasebookScript,
                            onToast = onToast,
                            modifier = Modifier.fillMaxSize()
                        )
                        COACH_TOOLBOX -> ToolboxPanel(
                            ai = ai,
                            db = db,
                            onToast = onToast,
                            onToolboxChanged = onToolboxChanged,
                            modifier = Modifier.fillMaxSize()
                        )
                        COACH_DEBRIEF -> DebriefPanel(
                            ai = ai,
                            db = db,
                            therapist = activeTherapist,
                            initialSituation = draftSituation,
                            memoryCount = 0,
                            onMemoriesChanged = onMemoriesChanged,
                            onToast = onToast,
                            modifier = Modifier.fillMaxSize()
                        )
                        COACH_SAVED -> SavedPanel(
                            db = db,
                            memoryCount = memoryCount,
                            onOpenMemory = onOpenMemory,
                            onToast = onToast,
                            modifier = Modifier.fillMaxSize()
                        )
                        else -> ChatPanel(
                            ai = ai,
                            db = db,
                            therapists = therapists,
                            activeTherapistId = activeTherapistId,
                            roundtableEnabled = roundtableEnabled,
                            roundtableTherapistIds = roundtableTherapistIds,
                            onSelectTherapist = onSelectTherapist,
                            onRoundtableEnabledChange = onRoundtableEnabledChange,
                            onRoundtableTherapistIdsChange = onRoundtableTherapistIdsChange,
                            onMemoriesChanged = onMemoriesChanged,
                            onToolboxChanged = onToolboxChanged,
                            onToast = onToast,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CoachTopBar(
    ai: AiExecutor,
    section: String,
    onSectionChange: (String) -> Unit
) {
    val colors = LocalSteadyColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                SectionLabel("AI Conflict Coach")
                Spacer(Modifier.height(3.dp))
                EditorialTitle("Steady Coach", size = 23.sp, lineHeight = 28.sp)
            }
            Spacer(Modifier.width(10.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = colors.accentSoft
            ) {
                Text(
                    text = if (ai.isLocal) "On-device" else ai.providerLabel,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    color = colors.accent,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            coachTabs.forEach { (id, label) ->
                val active = id == section
                Surface(
                    modifier = Modifier
                        .clickable { onSectionChange(id) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) colors.accent else colors.bgSubtle,
                    contentColor = if (active) colors.onAccent else colors.textSecondary,
                    border = BorderStroke(1.dp, if (active) colors.accent else colors.borderMuted)
                ) {
                    Text(
                        text = label,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.borderMuted)
        )
    }
}

@Composable
private fun CoachGate(
    aiEnabled: Boolean,
    aiStatusTitle: String,
    aiStatusDetail: String,
    onOpenAiSetup: () -> Unit,
    onOpenMemory: () -> Unit
) {
    val colors = LocalSteadyColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(24.dp)) {
            SectionLabel("AI Conflict Coach")
            Spacer(Modifier.height(6.dp))
            EditorialTitle(
                text = if (aiEnabled) "One step from AI coaching" else "AI mode is off",
                size = 27.sp,
                lineHeight = 33.sp
            )
            Spacer(Modifier.height(10.dp))
            BodyText(
                text = if (aiEnabled) {
                    "AI mode is on, but no ready provider and model are selected yet. Add a provider key, choose a downloaded model, or use a local server."
                } else {
                    "All core tools work without AI. Turn AI on when you want a coach that remembers your context and helps you plan, respond and debrief."
                },
                size = 14.sp,
                lineHeight = 21.sp
            )
            Spacer(Modifier.height(14.dp))
            InfoBox(label = "Current setup", text = "$aiStatusTitle\n$aiStatusDetail")
            Spacer(Modifier.height(16.dp))
            AccentButton(
                text = if (aiEnabled) "Finish AI setup" else "Open AI & Models",
                onClick = onOpenAiSetup,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            SecondaryButton(
                text = "Open built-in Memory",
                onClick = onOpenMemory,
                modifier = Modifier.fillMaxWidth()
            )
        }

        SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(24.dp)) {
            SectionLabel("AI-Powered Mode")
            Spacer(Modifier.height(6.dp))
            EditorialTitle("Help in the moments that matter", size = 21.sp, lineHeight = 27.sp)
            Spacer(Modifier.height(12.dp))
            GateFeature("Coach chat", "Talk through a conflict with continuity and your saved memory.")
            GateFeature("Quick SOS", "Get a five-step plan and exact words for right now.")
            GateFeature("Reply Lab", "Turn a hostile message into a calm BIFF reply, in English or Russian.")
            GateFeature("Debrief", "See the loop, where a rule slipped, and your better next move.")
            GateFeature("Morning plan & evening review", "Personalised if-then plans and a compassionate review of your audit.")
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Without AI, everything else still works offline: Field Guide, SOS breath and freeze timers, phrasebook, Daily Loop and built-in memory.",
                color = colors.textMuted,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }
    }
}

@Composable
private fun GateFeature(title: String, text: String) {
    val colors = LocalSteadyColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "•",
            modifier = Modifier.width(16.dp),
            color = colors.accent,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            fontWeight = FontWeight.Bold
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = colors.textPrimary, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)
            Text(text = text, color = colors.textSecondary, fontSize = 13.sp, lineHeight = 19.sp)
        }
    }
}

// ---------- Shared coach UI helpers ----------

@Composable
internal fun CoachScrollColumn(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = content
    )
}

@Composable
internal fun CoachFieldLabel(text: String) {
    val colors = LocalSteadyColors.current
    Text(
        text = text,
        color = colors.textSecondary,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
internal fun ChoiceChips(
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSteadyColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (value, label) ->
            val active = value == selected
            Surface(
                modifier = Modifier.clickable { onSelect(value) },
                shape = RoundedCornerShape(11.dp),
                color = if (active) colors.accent else colors.bgSubtle,
                contentColor = if (active) colors.onAccent else colors.textSecondary,
                border = BorderStroke(1.dp, if (active) colors.accent else colors.borderMuted)
            ) {
                Text(
                    text = label,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
internal fun CoachSelectField(
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Select"
) {
    val colors = LocalSteadyColors.current
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier.fillMaxWidth()) {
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
                    text = selected.ifBlank { placeholder },
                    modifier = Modifier.weight(1f),
                    color = if (selected.isBlank()) colors.textMuted else colors.textPrimary,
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
internal fun AiLoadingCard(text: String) {
    val colors = LocalSteadyColors.current
    SteadyCard(modifier = Modifier.fillMaxWidth(), subtle = true, contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = colors.accent,
                strokeWidth = 2.dp
            )
            Spacer(Modifier.width(12.dp))
            BodyText(text = text, color = colors.textSecondary, size = 13.sp, lineHeight = 19.sp)
        }
    }
}

@Composable
internal fun AiErrorCard(message: String) {
    val colors = LocalSteadyColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = colors.bgSubtle,
        contentColor = colors.textPrimary,
        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            SectionLabel("Could not complete", size = 10.sp)
            Spacer(Modifier.height(4.dp))
            BodyText(text = message, color = colors.textPrimary, size = 13.sp, lineHeight = 19.sp)
        }
    }
}

@Composable
internal fun AiResultCard(
    title: String,
    content: String,
    onCopy: () -> Unit,
    savedLabel: String? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val colors = LocalSteadyColors.current
    SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionLabel(title, modifier = Modifier.weight(1f), size = 10.sp)
            if (savedLabel != null) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = savedLabel,
                    color = colors.textMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.borderMuted)
        )
        Spacer(Modifier.height(10.dp))
        AiMarkdown(
            text = content,
            modifier = Modifier.fillMaxWidth(),
            color = colors.textPrimary,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            headingSize = 17.sp
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SecondaryButton(text = "Copy", onClick = onCopy, minHeight = 38.dp)
            actions()
        }
    }
}
