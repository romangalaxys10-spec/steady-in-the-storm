package com.steadyinthestorm.app.ui.screens

import android.content.Intent
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Close
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.steadyinthestorm.app.ui.LText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.steadyinthestorm.app.ai.AiExecutor
import com.steadyinthestorm.app.ai.AiException
import com.steadyinthestorm.app.ai.AiMessage
import com.steadyinthestorm.app.ai.HumanizeText
import com.steadyinthestorm.app.ai.AppDatabase
import com.steadyinthestorm.app.ai.AttachedFile
import com.steadyinthestorm.app.ai.AttachmentProcessor
import com.steadyinthestorm.app.ai.PreparedAttachments
import com.steadyinthestorm.app.ai.CHAT_FEATURE
import com.steadyinthestorm.app.ai.CHAT_FEATURE_LOCAL
import com.steadyinthestorm.app.ai.ChatMessage
import com.steadyinthestorm.app.ai.Conversation
import com.steadyinthestorm.app.ai.MEMORY_EXTRACTION_SYSTEM
import com.steadyinthestorm.app.ai.PANEL_MEMBER_FEATURE
import com.steadyinthestorm.app.ai.PANEL_MEMBER_FEATURE_LOCAL
import com.steadyinthestorm.app.ai.PANEL_SYNTHESIS_FEATURE
import com.steadyinthestorm.app.ai.PANEL_SYNTHESIS_FEATURE_LOCAL
import com.steadyinthestorm.app.ai.Therapist
import com.steadyinthestorm.app.ai.ToolboxGrower
import com.steadyinthestorm.app.ai.ToolboxItem
import com.steadyinthestorm.app.ai.ToolboxKind
import com.steadyinthestorm.app.ai.SteadyUiParser
import com.steadyinthestorm.app.ai.isDuplicateMemory
import com.steadyinthestorm.app.ai.parseMemoryCandidate
import com.steadyinthestorm.app.ai.systemPrompt
import com.steadyinthestorm.app.ui.AccentButton
import com.steadyinthestorm.app.ui.AiMarkdown
import com.steadyinthestorm.app.ui.FadingHorizontalRow
import com.steadyinthestorm.app.ui.ListenIconButton
import com.steadyinthestorm.app.ui.BodyText
import com.steadyinthestorm.app.ui.EditorialTitle
import com.steadyinthestorm.app.ui.LocalAppStrings
import com.steadyinthestorm.app.ui.juicyPress
import com.steadyinthestorm.app.ui.LocalSteadyColors
import com.steadyinthestorm.app.ui.SecondaryButton
import com.steadyinthestorm.app.ui.TypingDots
import com.steadyinthestorm.app.ui.generative.SteadySurface
import com.steadyinthestorm.app.ui.generative.SteadyUiAction
import com.steadyinthestorm.app.ui.rememberSteadyHaptics
import com.steadyinthestorm.app.ui.SectionLabel
import com.steadyinthestorm.app.ui.SteadyCard
import com.steadyinthestorm.app.ui.VoiceTextField
import com.steadyinthestorm.app.ui.copyToClipboard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val chatSuggestions = listOf(
    "They accused me of something",
    "We're fighting about money",
    "I gave in again to keep peace"
)

@Composable
internal fun ChatPanel(
    ai: AiExecutor,
    db: AppDatabase,
    therapists: List<Therapist>,
    activeTherapistId: String,
    roundtableEnabled: Boolean,
    roundtableTherapistIds: List<String>,
    onSelectTherapist: (String) -> Unit,
    onRoundtableEnabledChange: (Boolean) -> Unit,
    onRoundtableTherapistIdsChange: (List<String>) -> Unit,
    onMemoriesChanged: () -> Unit,
    onToolboxChanged: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSteadyColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberSteadyHaptics()

    val activeTherapist = therapists.firstOrNull { it.id == activeTherapistId } ?: therapists.firstOrNull()
    val validRoundtableIds = roundtableTherapistIds.filter { id -> therapists.any { it.id == id } }
    val panelIds = if (validRoundtableIds.size >= 2) validRoundtableIds else therapists.take(3).map { it.id }
    val panelists = panelIds.mapNotNull { id -> therapists.firstOrNull { it.id == id } }
    val effectiveRoundtable = roundtableEnabled && panelists.size >= 2

    var conversationId by remember { mutableStateOf(db.latestConversationId()) }
    var messages by remember {
        mutableStateOf(conversationId?.let { db.messages(it) } ?: emptyList())
    }
    var input by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var typingLabel by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var showHistory by remember { mutableStateOf(false) }
    var showCoachPicker by remember { mutableStateOf(false) }
    var showReset by remember { mutableStateOf(false) }
    var attachments by remember { mutableStateOf<List<AttachedFile>>(emptyList()) }
    var processingAttachment by remember { mutableStateOf(false) }
    var toolbox by remember { mutableStateOf(db.toolboxItems()) }

    val attachmentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val (displayName, size) = context.contentResolver.query(
            uri, null, null, null, null
        )?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst()) {
                (if (nameIndex >= 0) cursor.getString(nameIndex) else "Attachment") to
                    (if (sizeIndex >= 0) cursor.getLong(sizeIndex) else 0L)
            } else "Attachment" to 0L
        } ?: ("Attachment" to 0L)
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        when {
            attachments.size >= 3 -> onToast("Up to 3 files at once")
            size > 10 * 1024 * 1024 -> onToast("Keep each file under 10 MB")
            else -> {
                val mime = context.contentResolver.getType(uri).orEmpty()
                attachments = attachments + AttachedFile(uri, displayName, size, mime)
            }
        }
    }
    val scrollState = rememberScrollState()

    LaunchedEffect(messages.size, sending) {
        if (messages.isEmpty() && !sending) return@LaunchedEffect
        delay(60)
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    fun loadConversation(id: Long) {
        if (sending) return
        conversationId = id
        messages = db.messages(id)
        error = null
    }

    fun newChat() {
        if (sending) return
        conversationId = null
        messages = emptyList()
        error = null
    }

    fun continueSend(text: String, prepared: PreparedAttachments) {
        val fullText = listOf(text, prepared.textContext).filter { it.isNotBlank() }.joinToString("\n\n")
        input = ""
        attachments = emptyList()
        error = null
        sending = true
        haptics.success()
        typingLabel = when {
            effectiveRoundtable -> "${panelists.first().emoji} ${panelists.first().name} is thinking..."
            activeTherapist != null -> "${activeTherapist.emoji} ${activeTherapist.name} is thinking..."
            else -> null
        }

        val existingHistory = messages
        val mode = if (effectiveRoundtable) "roundtable" else "single"
        val therapistIds = if (effectiveRoundtable) panelists.map { it.id } else listOfNotNull(activeTherapist?.id)
        val cid = conversationId ?: db.createConversation(titleFrom(text), mode, therapistIds).also {
            conversationId = it
        }
        db.updateConversationMeta(cid, mode, therapistIds)
        val userId = db.addMessage(cid, "user", fullText)
        val updatedMessages = existingHistory + ChatMessage(
            id = userId,
            conversationId = cid,
            role = "user",
            content = fullText,
            createdAt = System.currentTimeMillis()
        )
        messages = updatedMessages

        scope.launch {
            try {
                val history = updatedMessages
                    .dropLast(1)
                    .takeLast(12)
                    .dropWhile { it.role != "user" }
                    .map { message ->
                        val content = if (message.role == "assistant" && message.therapistName.isNotBlank() && effectiveRoundtable) {
                            "${message.therapistName}: ${message.content.take(3000)}"
                        } else {
                            message.content.take(3500)
                        }
                        AiMessage(message.role, content)
                    }
                val lastUserContent = text.take(4000)

                val finalReply: String = if (effectiveRoundtable) {
                    val panelAnswers = mutableListOf<Pair<Therapist, String>>()
                    val failures = mutableListOf<String>()
                    panelists.take(4).forEach { therapist ->
                        typingLabel = "${therapist.emoji} ${therapist.name} is thinking..."
                        val transcript = panelAnswers.joinToString("\n\n") { (speaker, answer) ->
                            "${speaker.name} (${speaker.role}):\n${answer.take(1700)}"
                        }
                        val panelUser = buildString {
                            append(lastUserContent)
                            if (transcript.isNotBlank()) {
                                append("\n\n[Other therapists on this panel already answered this round. Stay in your own role, add something distinct, and you may build on or respectfully challenge them:]\n")
                                append(transcript)
                            }
                            append("\n\nRespond now as ").append(therapist.name).append(" (").append(therapist.role).append(").")
                        }
                        val system = systemPrompt(ai, PANEL_MEMBER_FEATURE, PANEL_MEMBER_FEATURE_LOCAL, therapist = therapist)
                        try {
                            val rawReply = ai.generate(
                                systemPrompt = system,
                                messages = history + AiMessage("user", panelUser),
                                maxTokens = if (ai.isLocal) 450 else 2048,
                                temperature = 0.65f,
                                fileParts = prepared.fileParts
                            )
                            val reply = HumanizeText.cleanReply(rawReply)
                            if (reply.isBlank()) throw AiException("${therapist.name} returned an empty answer.")
                            panelAnswers.add(therapist to reply)
                            val assistantId = db.addMessage(cid, "assistant", reply, therapist.id, therapist.name)
                            messages = messages + ChatMessage(
                                id = assistantId,
                                conversationId = cid,
                                role = "assistant",
                                content = reply,
                                createdAt = System.currentTimeMillis(),
                                therapistId = therapist.id,
                                therapistName = therapist.name
                            )
                        } catch (e: Exception) {
                            failures.add("${therapist.name}: ${e.message ?: "could not answer"}")
                        }
                    }
                    if (panelAnswers.isEmpty()) {
                        throw AiException(failures.joinToString("\n").ifBlank { "The panel could not answer. Try again." })
                    }
                    typingLabel = "Chair is pulling the panel together..."
                    val synthesisTranscript = panelAnswers.joinToString("\n\n") { (speaker, answer) ->
                        "${speaker.name} (${speaker.role}):\n${answer.take(1900)}"
                    }
                    val synthesisInput = "User's situation:\n$lastUserContent\n\nPanel answers:\n$synthesisTranscript"
                    val rawSynthesis = ai.generate(
                        systemPrompt = systemPrompt(ai, PANEL_SYNTHESIS_FEATURE, PANEL_SYNTHESIS_FEATURE_LOCAL),
                        messages = listOf(AiMessage("user", synthesisInput)),
                        maxTokens = if (ai.isLocal) 550 else 2560,
                        temperature = 0.5f
                    )
                    val synthesis = HumanizeText.cleanReply(rawSynthesis)
                    if (synthesis.isBlank()) throw AiException("The chair returned an empty summary.")
                    val synthId = db.addMessage(cid, "assistant", synthesis, "", "Roundtable")
                    messages = messages + ChatMessage(
                        id = synthId,
                        conversationId = cid,
                        role = "assistant",
                        content = synthesis,
                        createdAt = System.currentTimeMillis(),
                        therapistId = "",
                        therapistName = "Roundtable"
                    )
                    if (failures.isNotEmpty()) {
                        onToast(failures.joinToString(" · ").take(180))
                    }
                    synthesis
                } else {
                    val system = systemPrompt(ai, CHAT_FEATURE, CHAT_FEATURE_LOCAL, therapist = activeTherapist)
                    val rawReply = ai.generate(
                        systemPrompt = system,
                        messages = history + AiMessage("user", lastUserContent),
                        maxTokens = if (ai.isLocal) 550 else 3072,
                        fileParts = prepared.fileParts
                    )
                    val reply = HumanizeText.cleanReply(rawReply)
                    if (reply.isBlank()) throw AiException("The model returned an empty response.")
                    val assistantId = db.addMessage(
                        cid,
                        "assistant",
                        reply,
                        activeTherapist?.id.orEmpty(),
                        activeTherapist?.name.orEmpty()
                    )
                    messages = messages + ChatMessage(
                        id = assistantId,
                        conversationId = cid,
                        role = "assistant",
                        content = reply,
                        createdAt = System.currentTimeMillis(),
                        therapistId = activeTherapist?.id.orEmpty(),
                        therapistName = activeTherapist?.name.orEmpty()
                    )
                    reply
                }
                sending = false
                typingLabel = null

                if (ai.autoMemory && !ai.isLocal) {
                    scope.launch {
                        try {
                            val raw = ai.generateCompact(
                                systemPrompt = MEMORY_EXTRACTION_SYSTEM,
                                messages = listOf(
                                    AiMessage(
                                        "user",
                                        "User: ${text.take(1200)}\nCoach: ${finalReply.take(1800)}"
                                    )
                                )
                            )
                            val parsed = parseMemoryCandidate(raw) ?: return@launch
                            val existing = withContext(Dispatchers.IO) { db.memories() }
                            if (!isDuplicateMemory(existing, parsed.second)) {
                                withContext(Dispatchers.IO) {
                                    db.addMemory(parsed.first, parsed.second, "Auto from chat")
                                }
                                onMemoriesChanged()
                                onToast("Memory updated")
                            }
                        } catch (_: Exception) {
                            // Memory extraction is best-effort and never interrupts the chat.
                        }
                    }
                }

                if (ai.autoToolbox && !ai.isLocal) {
                    scope.launch {
                        try {
                            val added = ToolboxGrower.autoGrowFromExchange(ai, db, text, finalReply)
                            if (added.isNotEmpty()) {
                                toolbox = withContext(Dispatchers.IO) { db.toolboxItems() }
                                onToolboxChanged()
                                onToast("Toolbox grew: ${added.first().title}")
                            }
                        } catch (_: Exception) {
                            // Toolbox growth is best-effort and never interrupts the chat.
                        }
                    }
                }
            } catch (e: Exception) {
                sending = false
                typingLabel = null
                error = e.message ?: "Something went wrong. Try again."
            }
        }
    }
    val performSend: (String) -> Unit = performSend@{ raw ->
        val text = raw.trim()
        if (text.isBlank() || sending || processingAttachment) return@performSend
        val pendingFiles = attachments
        if (pendingFiles.isEmpty()) {
            continueSend(text, PreparedAttachments(""))
            return@performSend
        }
        input = ""
        processingAttachment = true
        error = null
        scope.launch {
            val prepared = try {
                AttachmentProcessor.prepare(context, ai, pendingFiles)
            } catch (e: Exception) {
                error = e.message ?: "Could not read the attached file."
                processingAttachment = false
                return@launch
            } finally {
                processingAttachment = false
            }
            attachments = emptyList()
            continueSend(text, prepared)
        }
    }
    val send: () -> Unit = { performSend(input) }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when {
                    messages.isEmpty() && !effectiveRoundtable && activeTherapist != null ->
                        "${activeTherapist.emoji} ${activeTherapist.name} · ${activeTherapist.role}"
                    messages.isEmpty() && effectiveRoundtable ->
                        "Roundtable · ${panelists.joinToString(", ") { it.name }}"
                    messages.isEmpty() -> "New conversation"
                    effectiveRoundtable -> "Saved roundtable session"
                    else -> "Saved conversation"
                },
                modifier = Modifier.weight(1f),
                color = colors.textPrimary,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            SecondaryButton(
                text = "History",
                onClick = { if (!sending) showHistory = true }
            )
            Spacer(Modifier.width(8.dp))
            SecondaryButton(
                text = "+ New chat",
                onClick = { newChat() }
            )
        }

        // One compact coach selector keeps the chat itself uncluttered.
        if (therapists.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCoachPicker = true },
                    shape = RoundedCornerShape(12.dp),
                    color = colors.accentSoft,
                    contentColor = colors.textPrimary,
                    border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (effectiveRoundtable) {
                                "👥 Roundtable · ${panelists.size} voices"
                            } else {
                                "${activeTherapist?.emoji?.ifBlank { "🧭" } ?: "🧭"} ${activeTherapist?.name ?: "Coach"}"
                            },
                            modifier = Modifier.weight(1f),
                            color = colors.textPrimary,
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                        Text(
                            text = "Change coach",
                            color = colors.accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Outlined.ExpandMore,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
        ) {
            if (messages.isEmpty() && !sending) {
                Spacer(Modifier.height(8.dp))
                SteadyCardWelcome(ai = ai, therapist = activeTherapist, roundtable = effectiveRoundtable, panelists = panelists)
                if (toolbox.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    SectionLabel("From Your Toolbox", size = 10.sp)
                    Spacer(Modifier.height(6.dp))
                    toolbox.sortedWith(compareByDescending<ToolboxItem> { it.useCount }.thenByDescending { it.updatedAt }).take(4).forEach { item ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    input = item.content
                                    db.incrementToolboxUse(item.id)
                                    toolbox = db.toolboxItems()
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = colors.bgElevated,
                            contentColor = colors.textPrimary,
                            border = BorderStroke(1.dp, colors.borderMuted)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = ToolboxKind.label(item.kind),
                                        color = colors.accent,
                                        fontSize = 10.sp,
                                        lineHeight = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.weight(1f))
                                    Text(
                                        text = "Use",
                                        color = colors.accent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = item.title,
                                    color = colors.textPrimary,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = item.content.replace("\n", " ").take(140) + if (item.content.length > 140) "…" else "",
                                    color = colors.textMuted,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            } else {
                Spacer(Modifier.height(4.dp))
                messages.forEach { message ->
                    MessageBubble(
                        message = message,
                        onCopy = {
                            if (copyToClipboard(context, message.content)) onToast("Copied to clipboard")
                            else onToast("Could not copy text")
                        },
                        onFill = { text ->
                            input = text
                            onToast("Ready to send. Review and tap Send.")
                        },
                        onSaveToolbox = { title, content ->
                            db.saveToolboxItem(
                                ToolboxItem(
                                    id = "tb-ai-${System.currentTimeMillis()}",
                                    kind = ToolboxKind.SUGGESTION,
                                    title = title.take(100),
                                    situation = "From coach chat",
                                    content = content.take(2400),
                                    source = "Coach card",
                                    language = ai.outputLanguage
                                )
                            )
                            toolbox = db.toolboxItems()
                            onToolboxChanged()
                            onToast("Saved to Toolbox")
                        },
                        onOpenReset = { showReset = true }
                    )
                    Spacer(Modifier.height(10.dp))
                }
                if (sending) {
                    TypingBubble(
                        local = ai.isLocal,
                        label = typingLabel ?: if (effectiveRoundtable) "The panel is thinking..." else "Thinking..."
                    )
                    Spacer(Modifier.height(10.dp))
                }
                error?.let { message ->
                    AiErrorCard(message = message)
                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        if (attachments.isNotEmpty() || processingAttachment) {
            FadingHorizontalRow(
                modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                attachments.forEach { file ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colors.accentSoft,
                        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = file.name,
                                translate = false,
                                color = colors.textPrimary,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Remove attachment",
                                tint = colors.accent,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { attachments = attachments - file }
                            )
                        }
                    }
                }
                if (processingAttachment) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = colors.accent,
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = "Reading file...",
                            color = colors.textMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        }

        if (messages.isEmpty() && !sending) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                chatSuggestions.forEach { suggestion ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { performSend(suggestion) },
                        shape = RoundedCornerShape(12.dp),
                        color = colors.bgSubtle,
                        contentColor = colors.textPrimary,
                        border = BorderStroke(1.dp, colors.borderMuted)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = suggestion,
                                modifier = Modifier.weight(1f),
                                color = colors.textPrimary,
                                fontSize = 15.sp,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Send →",
                                translate = false,
                                color = colors.accent,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.navBg)
                .padding(top = 1.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.borderMuted)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VoiceTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = "What happened?",
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    singleLine = false,
                    minLines = 1,
                    maxLines = 3,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    onImeAction = send,
                    onStatus = onToast,
                    leadingTrailingIcon = {
                        Surface(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable { attachmentLauncher.launch(arrayOf("*/*")) },
                            shape = RoundedCornerShape(50),
                            color = colors.bgSubtle,
                            contentColor = colors.textSecondary,
                            border = BorderStroke(1.dp, colors.borderMuted)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AttachFile,
                                contentDescription = "Attach file",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                )
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .juicyPress(onClick = send, enabled = !sending && input.isNotBlank()),
                    shape = CircleShape,
                    color = if (sending || input.isBlank()) colors.bgSubtle else colors.accent,
                    contentColor = if (sending || input.isBlank()) colors.textMuted else colors.onAccent,
                    border = BorderStroke(1.dp, if (input.isNotBlank() && !sending) colors.accent else colors.borderMuted)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Send,
                        contentDescription = if (effectiveRoundtable) "Ask panel" else "Send",
                        tint = if (sending || input.isBlank()) colors.textMuted else colors.onAccent,
                        modifier = Modifier.padding(12.dp).size(22.dp)
                    )
                }
            }
        }
    }

    if (showHistory) {
        ChatHistoryDialog(
            db = db,
            currentId = conversationId,
            onDismiss = { showHistory = false },
            onSelect = { id ->
                loadConversation(id)
                showHistory = false
            },
            onDelete = { id ->
                db.deleteConversation(id)
                if (id == conversationId) {
                    conversationId = null
                    messages = emptyList()
                    error = null
                }
            }
        )
    }

    if (showCoachPicker) {
        CoachPickerDialog(
            therapists = therapists,
            activeTherapistId = activeTherapist?.id.orEmpty(),
            roundtableEnabled = effectiveRoundtable,
            panelIds = panelIds,
            onSelectTherapist = { id ->
                onSelectTherapist(id)
                if (roundtableEnabled) onRoundtableEnabledChange(false)
                showCoachPicker = false
            },
            onToggleRoundtable = {
                onRoundtableEnabledChange(!roundtableEnabled)
            },
            onTogglePanelist = { id ->
                val included = id in panelIds
                if (included && panelIds.size <= 2) {
                    onToast("Keep at least two panelists")
                } else {
                    onRoundtableTherapistIdsChange(
                        if (included) panelIds.filterNot { it == id } else panelIds + id
                    )
                }
            },
            onDismiss = { showCoachPicker = false }
        )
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

@Composable
private fun CoachPickerDialog(
    therapists: List<Therapist>,
    activeTherapistId: String,
    roundtableEnabled: Boolean,
    panelIds: List<String>,
    onSelectTherapist: (String) -> Unit,
    onToggleRoundtable: () -> Unit,
    onTogglePanelist: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSteadyColors.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
                    .heightIn(max = 640.dp),
                shape = RoundedCornerShape(16.dp),
                color = colors.bgElevated,
                contentColor = colors.textPrimary,
                border = BorderStroke(1.dp, colors.borderMuted)
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EditorialTitle("Who should help?", size = 22.sp, lineHeight = 28.sp)
                    Text(
                        text = "Pick one voice, or let a small panel answer together.",
                        color = colors.textMuted,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    therapists.forEach { therapist ->
                        val active = !roundtableEnabled && therapist.id == activeTherapistId
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectTherapist(therapist.id) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) colors.accentSoft else colors.bgSubtle,
                            border = BorderStroke(
                                1.dp,
                                if (active) colors.accent else colors.borderMuted
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${therapist.emoji.ifBlank { "🧭" }}  ${therapist.name}",
                                    translate = false,
                                    modifier = Modifier.weight(1f),
                                    color = colors.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = therapist.role,
                                    color = colors.textMuted,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    if (therapists.size >= 2) {
                        SecondaryButton(
                            text = if (roundtableEnabled) "✓ Roundtable is on" else "Use a roundtable instead",
                            onClick = onToggleRoundtable,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (roundtableEnabled) {
                            Text(
                                text = "Tap to include or remove. At least two.",
                                color = colors.textMuted,
                                fontSize = 12.sp
                            )
                            therapists.forEach { therapist ->
                                val included = therapist.id in panelIds
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onTogglePanelist(therapist.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (included) colors.accentSoft else colors.bgSubtle,
                                    border = BorderStroke(
                                        1.dp,
                                        if (included) colors.accent else colors.borderMuted
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${therapist.emoji.ifBlank { "🧭" }}  ${therapist.name}",
                                            translate = false,
                                            modifier = Modifier.weight(1f),
                                            color = colors.textPrimary,
                                            fontSize = 13.sp
                                        )
                                        if (included) {
                                            Text(text = "✓", translate = false, color = colors.accent, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    SecondaryButton(
                        text = "Done",
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun SteadyCardWelcome(
    ai: AiExecutor,
    therapist: Therapist?,
    roundtable: Boolean,
    panelists: List<Therapist>
) {
    val colors = LocalSteadyColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colors.bgElevated,
        contentColor = colors.textPrimary,
        border = BorderStroke(1.dp, colors.borderMuted)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            SectionLabel("Start Here")
            Spacer(Modifier.height(5.dp))
            if (roundtable) {
                Text(
                    text = "👥 Roundtable · ${panelists.joinToString(" · ") { it.name }}",
                    color = colors.accent,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
            } else if (therapist != null) {
                Text(
                    text = "${therapist.emoji.ifBlank { "🧭" }} ${therapist.name} · ${therapist.role}",
                    color = colors.accent,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
            }
            EditorialTitle("What is happening right now?", size = 21.sp, lineHeight = 27.sp)
            Spacer(Modifier.height(7.dp))
            BodyText(
                text = when {
                    roundtable ->
                        "One message. A few therapists answer. Then one short plan."
                    else ->
                        "Tell me what happened. I'll help with what to say next."
                },
                size = 13.sp,
                lineHeight = 20.sp
            )
            if (!roundtable && therapist != null && therapist.description.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = therapist.description,
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Not a therapist, lawyer or emergency service. In immediate danger, contact local emergency services.",
                color = colors.textMuted,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun MessageBubble(
    message: ChatMessage,
    onCopy: () -> Unit,
    onFill: (String) -> Unit,
    onSaveToolbox: (String, String) -> Unit,
    onOpenReset: () -> Unit
) {
    val colors = LocalSteadyColors.current
    val context = LocalContext.current
    val surface = remember(message.content) { SteadyUiParser.parse(message.content) }
    val isUser = message.role == "user"
    val speaker = when {
        message.therapistName.isBlank() -> "COACH"
        message.therapistName.equals("Roundtable", ignoreCase = true) -> "ROUNDTABLE SUMMARY"
        else -> message.therapistName.uppercase(Locale.US)
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(if (isUser) 0.9f else 0.98f),
            shape = RoundedCornerShape(16.dp),
            color = if (isUser) colors.accentSoft else colors.bgElevated,
            contentColor = colors.textPrimary,
            border = BorderStroke(
                1.dp,
                if (isUser) colors.accent.copy(alpha = 0.35f) else colors.borderMuted
            )
        ) {
            Column(modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isUser) "YOU" else speaker,
                        modifier = Modifier.weight(1f),
                        color = if (isUser) colors.accent else if (message.therapistName.equals("Roundtable", ignoreCase = true)) colors.accent else colors.textMuted,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    if (!isUser) {
                        ListenIconButton(text = message.content)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Copy",
                            modifier = Modifier
                                .clickable { onCopy() }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            color = colors.textMuted,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Spacer(Modifier.height(5.dp))
                if (isUser) {
                    Text(
                        text = message.content,
                        color = colors.textPrimary,
                        fontSize = 14.sp,
                        lineHeight = 22.sp
                    )
                } else {
                    AiMarkdown(
                        text = surface.text,
                        modifier = Modifier.fillMaxWidth(),
                        color = colors.textPrimary,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        headingSize = 17.sp
                    )
                    SteadySurface(
                        components = surface.components,
                        onAction = { action ->
                            when (action) {
                                is SteadyUiAction.Fill -> onFill(action.text)
                                is SteadyUiAction.Copy -> {
                                    if (copyToClipboard(context, action.text)) onCopy()
                                }
                                is SteadyUiAction.SaveToolbox -> onSaveToolbox(action.title, action.content)
                                SteadyUiAction.OpenReset -> onOpenReset()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TypingBubble(local: Boolean, label: String) {
    val colors = LocalSteadyColors.current
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.bgElevated,
            contentColor = colors.textPrimary,
            border = BorderStroke(1.dp, colors.borderMuted)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TypingDots(color = colors.accent)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (local) "$label On-device can take up to a minute." else label,
                    color = colors.textSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            }
        }
    }
}

@Composable
private fun ChatHistoryDialog(
    db: AppDatabase,
    currentId: Long?,
    onDismiss: () -> Unit,
    onSelect: (Long) -> Unit,
    onDelete: (Long) -> Unit
) {
    val colors = LocalSteadyColors.current
    var refresh by remember { mutableStateOf(0) }
    val conversations = remember(refresh) { db.conversations() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 470.dp),
                shape = RoundedCornerShape(16.dp),
                color = colors.bgElevated,
                contentColor = colors.textPrimary,
                border = BorderStroke(1.dp, colors.borderMuted)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EditorialTitle(
                            text = "Conversation History",
                            modifier = Modifier.weight(1f),
                            size = 20.sp,
                            lineHeight = 26.sp
                        )
                        Text(
                            text = "Close",
                            modifier = Modifier
                                .clickable { onDismiss() }
                                .padding(8.dp),
                            color = colors.accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    if (conversations.isEmpty()) {
                        BodyText(
                            text = "No saved conversations yet. Your chats are stored only on this phone.",
                            color = colors.textMuted,
                            size = 13.sp,
                            lineHeight = 19.sp
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 430.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            conversations.forEach { conversation ->
                                ConversationRow(
                                    conversation = conversation,
                                    selected = conversation.id == currentId,
                                    onSelect = { onSelect(conversation.id) },
                                    onDelete = {
                                        onDelete(conversation.id)
                                        refresh++
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConversationRow(
    conversation: Conversation,
    selected: Boolean,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = LocalSteadyColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        shape = RoundedCornerShape(12.dp),
        color = if (selected) colors.accentSoft else colors.bgSubtle,
        contentColor = colors.textPrimary,
        border = BorderStroke(1.dp, if (selected) colors.accent.copy(alpha = 0.5f) else colors.borderMuted)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = conversation.title,
                    color = colors.textPrimary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = (if (conversation.mode == "roundtable") "Roundtable · " else "") + formatShortDate(conversation.updatedAt),
                    color = colors.textMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Delete",
                modifier = Modifier
                    .clickable { onDelete() }
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                color = colors.textMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
internal fun formatShortDate(timestamp: Long): String {
    val locale = LocalAppStrings.current.appLanguage.locale
    return try {
        SimpleDateFormat("MMM d, HH:mm", locale).format(Date(timestamp))
    } catch (e: Exception) {
        ""
    }
}

internal fun titleFrom(text: String): String {
    return text.trim().replace(Regex("\\s+"), " ").take(56).ifBlank { "New conversation" }
}
