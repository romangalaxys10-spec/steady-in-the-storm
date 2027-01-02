package com.steadyinthestorm.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import android.view.WindowManager
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import com.steadyinthestorm.app.ui.LText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.steadyinthestorm.app.ai.AiExecutor
import com.steadyinthestorm.app.ai.AiMessage
import com.steadyinthestorm.app.ai.HumanizeText
import com.steadyinthestorm.app.ai.THERAPIST_CALL_FEATURE
import com.steadyinthestorm.app.ai.THERAPIST_CALL_LOCAL
import com.steadyinthestorm.app.ai.Therapist
import com.steadyinthestorm.app.ai.buildSystemPrompt
import com.steadyinthestorm.app.ui.AccentButton
import com.steadyinthestorm.app.ui.LocalSteadyColors
import com.steadyinthestorm.app.ui.juicyPress
import com.steadyinthestorm.app.ui.rememberSteadyHaptics
import com.steadyinthestorm.app.ui.rememberTtsController
import com.steadyinthestorm.app.ui.rememberVoiceInput
import com.steadyinthestorm.app.ui.VoiceTextField
import com.steadyinthestorm.app.ui.copyToClipboard
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class CallPhase { IDLE, LISTENING, THINKING, SPEAKING }

private data class CallTurn(val role: String, val text: String)

private val callStarters = listOf(
    "I'm spiraling right now",
    "I need a boundary",
    "I just need to vent",
    "Surprise me, anything"
)

@Composable
fun TherapistCallOverlay(
    ai: AiExecutor?,
    therapist: Therapist?,
    language: String,
    contextText: String,
    onDismiss: () -> Unit,
    onToast: (String) -> Unit
) {
    val colors = LocalSteadyColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val haptics = rememberSteadyHaptics()
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var active by remember { mutableStateOf(true) }
    var phase by remember { mutableStateOf(CallPhase.IDLE) }
    var autoListen by remember { mutableStateOf(true) }
    var turns by remember { mutableStateOf<List<CallTurn>>(emptyList()) }
    var typedText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val userSpeechHandler = remember { mutableStateOf<(String) -> Unit>({}) }
    val speechDoneHandler = remember { mutableStateOf<() -> Unit>({}) }

    val voice = rememberVoiceInput(
        languageCode = language,
        onText = { spoken -> userSpeechHandler.value(spoken) },
        onStatus = { message ->
            if (message != null && active) {
                error = message
                phase = CallPhase.IDLE
            }
        }
    )
    val tts = rememberTtsController(
        onStatus = onToast,
        onDone = { speechDoneHandler.value() }
    )

    fun startListening() {
        if (!active) return
        error = null
        voice.start()
        phase = CallPhase.LISTENING
    }

    fun sendUserText(spoken: String) {
        val clean = spoken.trim()
        if (!active || clean.isBlank()) return
        voice.stop()
        tts.stop()
        phase = CallPhase.THINKING
        turns = turns + CallTurn("user", clean)
        val currentAi = ai
        if (currentAi == null) {
            error = "Set up AI first to talk with a therapist."
            phase = CallPhase.IDLE
            return
        }
        scope.launch {
            try {
                val prompt = buildSystemPrompt(
                    isLocal = currentAi.isLocal,
                    memoryContext = contextText,
                    outputLanguage = language,
                    feature = THERAPIST_CALL_FEATURE,
                    localFeature = THERAPIST_CALL_LOCAL,
                    therapist = therapist,
                    includeGenerativeUi = false,
                    memoryLabel = "WHAT YOU KNOW ABOUT THE USER IN THIS APP (use naturally; never recite lists)"
                )
                val rawReply = currentAi.generate(
                    systemPrompt = prompt,
                    messages = listOf(AiMessage("user", clean)),
                    maxTokens = if (currentAi.isLocal) 350 else 900,
                    temperature = 0.65f
                )
                val reply = HumanizeText.cleanReply(rawReply)
                if (!active) return@launch
                if (reply.isBlank()) throw IllegalStateException("The therapist did not answer. Try again.")
                turns = turns + CallTurn("assistant", reply)
                if (autoListen) {
                    phase = CallPhase.SPEAKING
                    tts.speak(reply)
                } else {
                    phase = CallPhase.IDLE
                }
            } catch (e: Exception) {
                if (active) {
                    error = e.message ?: "Could not reach the therapist. Try again."
                    phase = CallPhase.IDLE
                }
            }
        }
    }

    userSpeechHandler.value = { spoken -> sendUserText(spoken) }
    speechDoneHandler.value = {
        if (active && phase == CallPhase.SPEAKING) {
            phase = CallPhase.IDLE
            if (autoListen) {
                scope.launch {
                    delay(350)
                    if (active && phase == CallPhase.IDLE) startListening()
                }
            }
        }
    }

    LaunchedEffect(turns.size, phase) {
        if (turns.isNotEmpty()) {
            delay(60)
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    val view = LocalView.current
    SideEffect {
        (view.parent as? DialogWindowProvider)?.window?.let { window ->
            WindowCompat.setDecorFitsSystemWindows(window, false)
            @Suppress("DEPRECATION")
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        }
    }

    val keyboardOpen = WindowInsets.ime.asPaddingValues().calculateBottomPadding() > 0.dp
    val orbScale by animateFloatAsState(
        targetValue = when {
            keyboardOpen -> 1.0f
            phase == CallPhase.LISTENING -> 1.14f
            phase == CallPhase.SPEAKING -> 1.20f
            else -> 0.92f
        },
        animationSpec = tween(900),
        label = "callOrb"
    )
    val orbSize = if (keyboardOpen) 56.dp else 84.dp

    fun onOrbTap() {
        when (phase) {
            CallPhase.IDLE -> startListening()
            CallPhase.LISTENING -> {
                voice.stop()
                phase = CallPhase.IDLE
            }
            CallPhase.SPEAKING -> tts.stop()
            CallPhase.THINKING -> Unit
        }
    }

    Dialog(
        onDismissRequest = {
            active = false
            voice.stop()
            tts.stop()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.bgPrimary)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp)
                    .align(Alignment.Center),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SPEAK TO THERAPIST",
                            color = colors.accent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${therapist?.emoji ?: "🧭"} ${therapist?.name ?: "Steady"}",
                            color = colors.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .clickable {
                                autoListen = !autoListen
                                if (!autoListen && phase == CallPhase.LISTENING) {
                                    voice.stop()
                                    phase = CallPhase.IDLE
                                }
                            },
                        shape = RoundedCornerShape(50),
                        color = if (autoListen) colors.accentSoft else colors.bgSubtle,
                        border = BorderStroke(1.dp, if (autoListen) colors.accent else colors.borderMuted)
                    ) {
                        Text(
                            text = if (autoListen) "Hands-free" else "Manual",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            color = if (autoListen) colors.accent else colors.textMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = "End",
                        modifier = Modifier
                            .clickable {
                                active = false
                                voice.stop()
                                tts.stop()
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onDismiss()
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        color = colors.accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (!keyboardOpen) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(orbSize)
                                .graphicsLayer(scaleX = orbScale, scaleY = orbScale)
                                .juicyPress(onClick = { onOrbTap() })
                                .clip(CircleShape)
                                .background(colors.accentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(orbSize * 0.62f)
                                    .clip(CircleShape)
                                    .background(colors.accent)
                            ) {
                                Icon(
                                    imageVector = if (phase == CallPhase.SPEAKING) {
                                        Icons.AutoMirrored.Outlined.VolumeUp
                                    } else {
                                        Icons.Outlined.Mic
                                    },
                                    contentDescription = "Talk to therapist",
                                    tint = colors.onAccent,
                                    modifier = Modifier.align(Alignment.Center).size(22.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = when (phase) {
                            CallPhase.IDLE -> "Tap the mic to talk"
                            CallPhase.LISTENING -> "Listening… tap to stop"
                            CallPhase.THINKING -> "Thinking…"
                            CallPhase.SPEAKING -> "Speaking… tap to interrupt"
                        },
                        color = colors.textSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = when (phase) {
                            CallPhase.IDLE -> "Type below"
                            CallPhase.LISTENING -> "Listening…"
                            CallPhase.THINKING -> "Thinking…"
                            CallPhase.SPEAKING -> "Speaking…"
                        },
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                error?.let { message ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = colors.bgSubtle,
                        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = message,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            color = colors.textPrimary,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (turns.isEmpty()) {
                        Text(
                            text = "Any topic. Pick one, tap the mic, or type.",
                            color = colors.textMuted,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        callStarters.chunked(2).forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                row.forEach { starter ->
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .juicyPress { sendUserText(starter) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.bgSubtle,
                                        border = BorderStroke(1.dp, colors.borderMuted)
                                    ) {
                                        Text(
                                            text = starter,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                            color = colors.textPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        turns.forEach { turn ->
                            val isUser = turn.role == "user"
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth(0.92f)
                                    .align(if (isUser) Alignment.End else Alignment.Start),
                                shape = RoundedCornerShape(12.dp),
                                color = if (isUser) colors.accentSoft else colors.bgElevated,
                                border = BorderStroke(1.dp, colors.borderMuted)
                            ) {
                                Text(
                                    text = turn.text,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    color = colors.textPrimary,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                        Text(
                            text = "Copy transcript",
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .clickable {
                                    val text = turns.joinToString("\n\n") { "${it.role}: ${it.text}" }
                                    if (copyToClipboard(context, text)) onToast("Transcript copied")
                                }
                                .padding(vertical = 4.dp),
                            color = colors.textMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.bgElevated,
                    border = BorderStroke(1.dp, colors.borderMuted)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VoiceTextField(
                            value = typedText,
                            onValueChange = { value ->
                                typedText = value
                                if (value.isNotBlank() && phase == CallPhase.LISTENING) {
                                    voice.stop()
                                    phase = CallPhase.IDLE
                                }
                            },
                            placeholder = "Type a message...",
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            onImeAction = {
                                val message = typedText
                                typedText = ""
                                sendUserText(message)
                            },
                            onStatus = onToast
                        )
                        AccentButton(
                            text = "Send",
                            onClick = {
                                val message = typedText
                                typedText = ""
                                sendUserText(message)
                            },
                            enabled = typedText.isNotBlank(),
                            modifier = Modifier.widthIn(min = 72.dp),
                            minHeight = 48.dp
                        )
                    }
                }
            }
        }
    }
}
