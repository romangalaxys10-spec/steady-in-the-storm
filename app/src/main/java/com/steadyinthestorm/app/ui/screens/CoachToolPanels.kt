package com.steadyinthestorm.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.steadyinthestorm.app.ai.AiException
import com.steadyinthestorm.app.ai.AiExecutor
import com.steadyinthestorm.app.ai.AiInsight
import com.steadyinthestorm.app.ai.AiMessage
import com.steadyinthestorm.app.ai.HumanizeText
import com.steadyinthestorm.app.ai.AppDatabase
import com.steadyinthestorm.app.ai.DEBRIEF_FEATURE
import com.steadyinthestorm.app.ai.DEBRIEF_FEATURE_LOCAL
import com.steadyinthestorm.app.ai.QUICK_SOS_FEATURE
import com.steadyinthestorm.app.ai.QUICK_SOS_FEATURE_LOCAL
import com.steadyinthestorm.app.ai.REPLY_FEATURE
import com.steadyinthestorm.app.ai.REPLY_FEATURE_LOCAL
import com.steadyinthestorm.app.ai.Therapist
import com.steadyinthestorm.app.ai.extractSection
import com.steadyinthestorm.app.ai.isDuplicateMemory
import com.steadyinthestorm.app.ai.languageInstruction
import com.steadyinthestorm.app.ai.parseMemoryCandidate
import com.steadyinthestorm.app.ai.systemPrompt
import com.steadyinthestorm.app.ai.ToolboxItem
import com.steadyinthestorm.app.ai.ToolboxKind
import com.steadyinthestorm.app.i18n.AppLanguage
import com.steadyinthestorm.app.ui.AccentButton
import com.steadyinthestorm.app.ui.AiMarkdown
import com.steadyinthestorm.app.ui.BodyText
import com.steadyinthestorm.app.ui.EditorialTitle
import com.steadyinthestorm.app.ui.LocalSteadyColors
import com.steadyinthestorm.app.ui.SecondaryButton
import com.steadyinthestorm.app.ui.SectionLabel
import com.steadyinthestorm.app.ui.SteadyCard
import com.steadyinthestorm.app.ui.SteadyTextField
import com.steadyinthestorm.app.ui.VoiceTextField
import com.steadyinthestorm.app.ui.copyToClipboard
import kotlinx.coroutines.launch

private val sosNeeds = listOf(
    "What do I say right now?",
    "Help me calm down first",
    "Is this a boundary issue?",
    "Respond to an accusation",
    "Decide my next step"
)

@Composable
internal fun QuickSosPanel(
    ai: AiExecutor,
    db: AppDatabase,
    therapist: Therapist? = null,
    onToast: (String) -> Unit,
    onStartDebrief: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var situation by remember { mutableStateOf("") }
    var need by remember { mutableStateOf(sosNeeds.first()) }
    var partnerWords by remember { mutableStateOf("") }
    var showDetails by remember { mutableStateOf(false) }
    var showReset by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<String?>(null) }

    val run: () -> Unit = run@{
        if (loading) return@run
        if (situation.isBlank()) {
            onToast("Describe what is happening first")
            return@run
        }
        loading = true
        error = null
        result = null
        scope.launch {
            try {
                val system = systemPrompt(ai, QUICK_SOS_FEATURE, QUICK_SOS_FEATURE_LOCAL, therapist = therapist)
                val user = buildString {
                    append("What is happening right now:\n").append(situation.trim())
                    append("\n\nWhat I need most: ").append(need)
                    if (partnerWords.isNotBlank()) {
                        append("\n\nTheir exact words: ").append(partnerWords.trim())
                    }
                }
                val rawReply = ai.generate(
                    systemPrompt = system,
                    messages = listOf(AiMessage("user", user)),
                    maxTokens = if (ai.isLocal) 650 else 2048
                )
                val reply = HumanizeText.cleanReply(rawReply)
                if (reply.isBlank()) throw AiException("The model returned an empty response.")
                result = reply
                loading = false
                db.addInsight(
                    kind = "Quick SOS",
                    title = "SOS: " + titleFrom(situation),
                    situation = situation.trim(),
                    content = reply
                )
            } catch (e: Exception) {
                loading = false
                error = e.message ?: "Something went wrong. Try again."
            }
        }
    }

    CoachScrollColumn(modifier = modifier) {
        SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(22.dp)) {
            SectionLabel("In the Moment")
            Spacer(Modifier.height(5.dp))
            EditorialTitle("What do I do right now?", size = 23.sp, lineHeight = 29.sp)
            Spacer(Modifier.height(7.dp))
            BodyText(
                text = "Describe the moment. Get a short plan and exact words.",
                size = 14.sp,
                lineHeight = 21.sp
            )
        }

        SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CoachFieldLabel("What is happening right now?")
                    VoiceTextField(
                        value = situation,
                        onValueChange = { situation = it },
                        placeholder = "Example: They just called me selfish and walked out.",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false,
                        minLines = 3,
                        maxLines = 6,
                        onStatus = onToast
                    )
                }
                if (showDetails) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CoachFieldLabel("What do you need most?")
                        CoachSelectField(selected = need, options = sosNeeds, onSelect = { need = it })
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CoachFieldLabel("Their exact words (optional)")
                        SteadyTextField(
                            value = partnerWords,
                            onValueChange = { partnerWords = it },
                            placeholder = "Paste or retype what they said",
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = false,
                            minLines = 2,
                            maxLines = 4
                        )
                    }
                } else {
                    SecondaryButton(
                        text = "Add details (optional)",
                        onClick = { showDetails = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                AccentButton(
                    text = if (loading) "Working..." else "Get quick guidance",
                    onClick = run,
                    enabled = !loading && situation.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (loading) {
            AiLoadingCard(
                text = if (ai.isLocal) "Running the on-device model. This can take up to a minute on some phones." else "Steady is preparing your next move..."
            )
        }
        error?.let { AiErrorCard(message = it) }
        result?.let { reply ->
            AiResultCard(
                title = "Your Next Move",
                content = reply,
                onCopy = {
                    if (copyToClipboard(context, reply)) onToast("Copied to clipboard")
                    else onToast("Could not copy text")
                },
                savedLabel = "Saved to AI Coach > Saved",
                actions = {
                SecondaryButton(
                    text = "Debrief later",
                    onClick = {
                        onStartDebrief(situation.trim())
                        onToast("Situation moved to Debrief")
                    },
                    minHeight = 38.dp
                )
                },
                onSaveToolbox = { title, content -> saveCardToToolbox(db, title, content, onToast) },
                onOpenReset = { showReset = true }
            )
        }
        if (result == null && !loading) {
            Text(
                text = "Not a therapist, lawyer or emergency service. In immediate danger, contact local emergency services.",
                modifier = Modifier.fillMaxWidth(),
                color = LocalSteadyColors.current.textMuted,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                textAlign = TextAlign.Center
            )
        }
    }
    if (showReset) {
        ResetOverlay(
            onDismiss = { showReset = false },
            onComplete = {
                showReset = false
                onToast("Reset complete. You're steady.")
            }
        )
    }
}

private val replyGoals = listOf(
    "Hold a boundary calmly",
    "De-escalate and pause the fight",
    "Answer an accusation without JADE",
    "Decline a request without a fight",
    "Ask for a 24-hour pause",
    "Keep it brief (BIFF)"
)

@Composable
internal fun ReplyLabPanel(
    ai: AiExecutor,
    db: AppDatabase,
    therapist: Therapist? = null,
    onAddPhrasebookScript: (label: String, en: String, ru: String) -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf("") }
    var contextText by remember { mutableStateOf("") }
    var goal by remember { mutableStateOf(replyGoals.first()) }
    var language by remember(ai.outputLanguage) { mutableStateOf(ai.outputLanguage) }
    var showDetails by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<String?>(null) }

    val run: () -> Unit = run@{
        if (loading) return@run
        if (message.isBlank()) {
            onToast("Paste or type their message first")
            return@run
        }
        loading = true
        error = null
        result = null
        scope.launch {
            try {
                val system = systemPrompt(ai, REPLY_FEATURE, REPLY_FEATURE_LOCAL, languageOverride = language, therapist = therapist)
                val user = buildString {
                    append("Partner's message:\n").append(message.trim())
                    append("\n\nContext (optional):\n")
                    append(contextText.trim().ifBlank { "Not provided" })
                    append("\n\nMy goal: ").append(goal)
                    append("\nOutput language: ").append(languageInstruction(language))
                }
                val rawReply = ai.generate(
                    systemPrompt = system,
                    messages = listOf(AiMessage("user", user)),
                    maxTokens = if (ai.isLocal) 800 else 2560
                )
                val reply = HumanizeText.cleanReply(rawReply)
                if (reply.isBlank()) throw AiException("The model returned an empty response.")
                result = reply
                loading = false
                db.addInsight(
                    kind = "Reply Lab",
                    title = titleFrom(message),
                    situation = "Goal: $goal\n\nTheir message:\n${message.trim()}\n\nContext:\n${contextText.trim()}",
                    content = reply
                )
            } catch (e: Exception) {
                loading = false
                error = e.message ?: "Something went wrong. Try again."
            }
        }
    }

    CoachScrollColumn(modifier = modifier) {
        SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(22.dp)) {
            SectionLabel("Zero-Hook Replies")
            Spacer(Modifier.height(5.dp))
            EditorialTitle("Reply Lab", size = 23.sp, lineHeight = 29.sp)
            Spacer(Modifier.height(7.dp))
            BodyText(
                text = "Paste their message. Get a calm, brief reply that holds your boundary.",
                size = 14.sp,
                lineHeight = 21.sp
            )
        }

        SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CoachFieldLabel("Their message")
                    VoiceTextField(
                        value = message,
                        onValueChange = { message = it },
                        placeholder = "Paste the exact message you received",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false,
                        minLines = 3,
                        maxLines = 7,
                        onStatus = onToast
                    )
                }
                if (showDetails) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CoachFieldLabel("Context (optional)")
                        SteadyTextField(
                            value = contextText,
                            onValueChange = { contextText = it },
                            placeholder = "What happened just before this?",
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = false,
                            minLines = 2,
                            maxLines = 4
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CoachFieldLabel("What is your goal?")
                        CoachSelectField(selected = goal, options = replyGoals, onSelect = { goal = it })
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CoachFieldLabel("Reply language")
                        ChoiceChips(
                            options = AppLanguage.all.map { it.code to it.nativeName },
                            selected = language,
                            onSelect = { language = it }
                        )
                    }
                } else {
                    SecondaryButton(
                        text = "Add details (optional)",
                        onClick = { showDetails = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                AccentButton(
                    text = if (loading) "Drafting..." else "Draft replies",
                    onClick = run,
                    enabled = !loading && message.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (loading) {
            AiLoadingCard(
                text = if (ai.isLocal) "Running the on-device model..." else "Steady is drafting calm replies..."
            )
        }
        error?.let { AiErrorCard(message = it) }
        result?.let { reply ->
            AiResultCard(
                title = "Ready-to-Send Replies",
                content = reply,
                onCopy = {
                    if (copyToClipboard(context, reply)) onToast("Copied to clipboard")
                    else onToast("Could not copy text")
                },
                savedLabel = "Saved to AI Coach > Saved",
                actions = {
                SecondaryButton(
                    text = "Save to Phrasebook",
                    onClick = {
                        val recommended = extractRecommendedReply(reply)
                        if (recommended == null) {
                            onToast("Could not find a single reply to save")
                        } else {
                            onAddPhrasebookScript("AI: " + goal.take(30), recommended, "")
                            onToast("Saved to Phrasebook")
                        }
                    },
                    minHeight = 38.dp
                )
                },
                onSaveToolbox = { title, content -> saveCardToToolbox(db, title, content, onToast, ToolboxKind.REPLY) }
            )
        }
    }
}

@Composable
internal fun DebriefPanel(
    ai: AiExecutor,
    db: AppDatabase,
    therapist: Therapist? = null,
    initialSituation: String,
    memoryCount: Int,
    onMemoriesChanged: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var what by remember(initialSituation) { mutableStateOf(initialSituation) }
    var reaction by remember { mutableStateOf("") }
    var outcome by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<String?>(null) }
    var memoryNote by remember { mutableStateOf<String?>(null) }
    var showDetails by remember { mutableStateOf(false) }

    val run: () -> Unit = run@{
        if (loading) return@run
        if (what.isBlank()) {
            onToast("Describe what happened first")
            return@run
        }
        loading = true
        error = null
        result = null
        memoryNote = null
        scope.launch {
            try {
                val system = systemPrompt(ai, DEBRIEF_FEATURE, DEBRIEF_FEATURE_LOCAL, therapist = therapist)
                val user = buildString {
                    append("What happened (facts, as I remember them):\n").append(what.trim())
                    append("\n\nHow I reacted and what I wanted to do:\n")
                    append(reaction.trim().ifBlank { "Not provided" })
                    append("\n\nWhat happened next / how it ended (optional):\n")
                    append(outcome.trim().ifBlank { "Not provided" })
                }
                val rawReply = ai.generate(
                    systemPrompt = system,
                    messages = listOf(AiMessage("user", user)),
                    maxTokens = if (ai.isLocal) 800 else 3072
                )
                val reply = HumanizeText.cleanReply(rawReply)
                if (reply.isBlank()) throw AiException("The model returned an empty response.")
                result = reply
                loading = false
                db.addInsight(
                    kind = "Debrief",
                    title = titleFrom(what),
                    situation = "What happened:\n${what.trim()}\n\nMy reaction:\n${reaction.trim()}\n\nWhat happened next:\n${outcome.trim()}",
                    content = reply
                )

                if (ai.autoMemory) {
                    val candidateText = extractMemoryText(reply)
                    val parsed = candidateText?.let { parseLooseMemory(candidateText) }
                    if (parsed != null) {
                        val existing = db.memories()
                        if (isDuplicateMemory(existing, parsed.second)) {
                            memoryNote = "Already in memory"
                        } else {
                            db.addMemory(parsed.first, parsed.second, "From debrief")
                            onMemoriesChanged()
                            memoryNote = "Saved to memory"
                            onToast("Memory updated")
                        }
                    }
                }
            } catch (e: Exception) {
                loading = false
                error = e.message ?: "Something went wrong. Try again."
            }
        }
    }

    CoachScrollColumn(modifier = modifier) {
        SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(22.dp)) {
            SectionLabel("After the Storm")
            Spacer(Modifier.height(5.dp))
            EditorialTitle("Conflict Debrief", size = 23.sp, lineHeight = 29.sp)
            Spacer(Modifier.height(7.dp))
            BodyText(
                text = "See the loop and your better next move. No self-judgment.",
                size = 14.sp,
                lineHeight = 21.sp
            )
        }

        SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CoachFieldLabel("What happened?")
                    VoiceTextField(
                        value = what,
                        onValueChange = { what = it },
                        placeholder = "Just the facts. Example: I came home late, they said I never care.",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false,
                        minLines = 3,
                        maxLines = 7,
                        onStatus = onToast
                    )
                }
                if (showDetails) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CoachFieldLabel("How did you react?")
                        SteadyTextField(
                            value = reaction,
                            onValueChange = { reaction = it },
                            placeholder = "What you said or did, and what you held back",
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = false,
                            minLines = 2,
                            maxLines = 5
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CoachFieldLabel("How did it end? (optional)")
                        SteadyTextField(
                            value = outcome,
                            onValueChange = { outcome = it },
                            placeholder = "What happened next?",
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = false,
                            minLines = 2,
                            maxLines = 4
                        )
                    }
                } else {
                    SecondaryButton(
                        text = "Add details (optional)",
                        onClick = { showDetails = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                AccentButton(
                    text = if (loading) "Analyzing..." else "Analyze this conflict",
                    onClick = run,
                    enabled = !loading && what.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (loading) {
            AiLoadingCard(
                text = if (ai.isLocal) "Running the on-device model..." else "Steady is looking for the loop and your next move..."
            )
        }
        error?.let { AiErrorCard(message = it) }
        result?.let { reply ->
            AiResultCard(
                title = "Debrief",
                content = reply,
                onCopy = {
                    if (copyToClipboard(context, reply)) onToast("Copied to clipboard")
                    else onToast("Could not copy text")
                },
                savedLabel = memoryNote ?: "Saved to AI Coach > Saved",
                onSaveToolbox = { title, content -> saveCardToToolbox(db, title, content, onToast) }
            )
        }
        if (result == null && !loading) {
            Text(
                text = "Debriefs are saved on this phone. You can delete them any time in Saved.",
                modifier = Modifier.fillMaxWidth(),
                color = LocalSteadyColors.current.textMuted,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
internal fun SavedPanel(
    db: AppDatabase,
    memoryCount: Int,
    onOpenMemory: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSteadyColors.current
    val context = LocalContext.current
    var insights by remember { mutableStateOf(db.insights()) }
    var expandedId by remember { mutableStateOf<Long?>(null) }

    CoachScrollColumn(modifier = modifier) {
        SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    SectionLabel("Saved Guidance")
                    Spacer(Modifier.height(4.dp))
                    EditorialTitle("Your AI library", size = 22.sp, lineHeight = 28.sp)
                }
                Surface(shape = RoundedCornerShape(50), color = colors.accentSoft) {
                    Text(
                        text = "${insights.size} saved",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        color = colors.accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            BodyText(
                text = "Quick SOS plans, reply drafts, debriefs, morning plans and evening reviews are saved only on this phone.",
                color = colors.textMuted,
                size = 12.sp,
                lineHeight = 18.sp
            )
        }

        if (insights.isEmpty()) {
            SteadyCard(modifier = Modifier.fillMaxWidth(), subtle = true, contentPadding = PaddingValues(24.dp)) {
                Text(
                    text = "Nothing saved yet. Use Quick SOS, Reply Lab, Debrief, or the morning and evening AI tools in Daily Loop.",
                    modifier = Modifier.fillMaxWidth(),
                    color = colors.textMuted,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            insights.forEach { insight ->
                InsightCard(
                    insight = insight,
                    expanded = expandedId == insight.id,
                    onToggle = { expandedId = if (expandedId == insight.id) null else insight.id },
                    onCopy = {
                        if (copyToClipboard(context, insight.content)) onToast("Copied to clipboard")
                        else onToast("Could not copy text")
                    },
                    onDelete = {
                        db.deleteInsight(insight.id)
                        insights = db.insights()
                        if (expandedId == insight.id) expandedId = null
                        onToast("Saved item removed")
                    }
                )
            }
        }

        SecondaryButton(
            text = "Open built-in Memory ($memoryCount saved)",
            onClick = onOpenMemory,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun InsightCard(
    insight: AiInsight,
    expanded: Boolean,
    onToggle: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = LocalSteadyColors.current
    SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionLabel(insight.kind, modifier = Modifier.weight(1f), size = 10.sp)
            Spacer(Modifier.width(8.dp))
            Text(
                text = formatShortDate(insight.createdAt),
                color = colors.textMuted,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
        Spacer(Modifier.height(5.dp))
        EditorialTitle(insight.title, size = 18.sp, lineHeight = 24.sp)
        Spacer(Modifier.height(7.dp))
        if (expanded) {
            AiMarkdown(
                text = insight.content,
                modifier = Modifier.fillMaxWidth(),
                color = colors.textPrimary,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                headingSize = 17.sp
            )
        } else {
            Text(
                text = insight.content
                    .replace(Regex("[#*`_]"), "")
                    .replace(Regex("\\s+"), " ")
                    .trim()
                    .take(190) + "…",
                color = colors.textSecondary,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (expanded) "Show less" else "Read full",
                modifier = Modifier
                    .clickable { onToggle() }
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                color = colors.accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "Copy",
                modifier = Modifier
                    .clickable { onCopy() }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                color = colors.textMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "Delete",
                modifier = Modifier
                    .clickable { onDelete() }
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                color = colors.textMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ---------- Reply and memory parsing ----------

internal fun extractRecommendedReply(markdown: String): String? {
    val section = extractSection(markdown, "Recommended reply")
    if (!section.isNullOrBlank()) {
        return section.lines()
            .filterNot { it.trim().startsWith("###") }
            .joinToString("\n")
            .trim()
            .ifBlank { null }
    }
    val lines = markdown.lines()
    val index = lines.indexOfFirst { it.contains("Recommended reply", ignoreCase = true) }
    if (index < 0) return null
    val firstRest = lines[index].substringAfter("Recommended reply", "").trim().trimStart(':', '-', '*').trim()
    val collected = mutableListOf<String>()
    if (firstRest.isNotBlank()) collected.add(firstRest)
    for (line in lines.drop(index + 1)) {
        val trimmed = line.trim()
        if (trimmed.startsWith("Alternatives", ignoreCase = true) || trimmed.startsWith("Avoid", ignoreCase = true) ||
            trimmed.startsWith("Why this works", ignoreCase = true)
        ) break
        collected.add(line)
    }
    return collected.joinToString("\n").trim().ifBlank { null }
}

private fun extractMemoryText(markdown: String): String? {
    val heading = extractSection(markdown, "memory worth keeping")
    if (!heading.isNullOrBlank()) return heading
    val lines = markdown.lines()
    val index = lines.indexOfFirst { it.contains("memory worth keeping", ignoreCase = true) }
    if (index < 0) return null
    val collected = mutableListOf<String>()
    val rest = lines[index].substringAfter("memory worth keeping", "").trim().trimStart(':', '-', '*').trim()
    if (rest.isNotBlank() && !rest.startsWith("#")) collected.add(rest)
    for (line in lines.drop(index + 1)) {
        val trimmed = line.trim()
        if (trimmed.startsWith("#")) break
        if (trimmed.isBlank()) {
            if (collected.isNotEmpty()) break
            continue
        }
        collected.add(trimmed.removePrefix("-").removePrefix("*").trim())
    }
    return collected.joinToString(" ").trim().ifBlank { null }
}

private fun parseLooseMemory(text: String): Pair<String, String>? {
    val cleaned = text.trim().trim('"')
    if (cleaned.isBlank() || cleaned.equals("none", ignoreCase = true) || cleaned.equals("n/a", ignoreCase = true)) return null
    if (cleaned.startsWith("none", ignoreCase = true) && cleaned.length < 12) return null
    parseMemoryCandidate(cleaned)?.let { return it }
    val firstLine = cleaned.lines().map { it.trim() }.firstOrNull { it.isNotBlank() } ?: return null
    if (firstLine.length < 10) return null
    return "About me" to firstLine.take(280)
}

private fun saveCardToToolbox(
    db: AppDatabase,
    title: String,
    content: String,
    onToast: (String) -> Unit,
    kind: String = ToolboxKind.SUGGESTION
) {
    db.saveToolboxItem(
        ToolboxItem(
            id = "tb-gen-${System.currentTimeMillis()}",
            kind = kind,
            title = title.take(100),
            situation = "From AI coach card",
            content = content.take(2400),
            source = "AI card",
            language = "en"
        )
    )
    onToast("Saved to Toolbox")
}
