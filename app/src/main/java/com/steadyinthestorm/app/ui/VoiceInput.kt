package com.steadyinthestorm.app.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

internal fun speechLocale(languageCode: String): String = when (languageCode) {
    "ru" -> "ru-RU"
    "he" -> "he-IL"
    "ar" -> "ar-SA"
    "uk" -> "uk-UA"
    "ka" -> "ka-GE"
    else -> "en-US"
}

internal fun voiceErrorMessage(errorCode: Int): String = when (errorCode) {
    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is needed for voice input."
    SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
        "Did not catch that. Tap the mic and try again."
    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Voice input is busy. Try again in a moment."
    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_SERVER ->
        "Voice input could not reach the speech service. Check your connection."
    else -> "Voice input did not work. You can type instead."
}

class VoiceInputState(
    val available: Boolean,
    val listening: Boolean,
    val start: () -> Unit,
    val stop: () -> Unit
)

@Composable
fun rememberVoiceInput(
    languageCode: String = LocalAppStrings.current.language,
    onText: (String) -> Unit,
    onStatus: (String?) -> Unit = {}
): VoiceInputState {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val onTextState = rememberUpdatedState(onText)
    val onStatusState = rememberUpdatedState(onStatus)
    val locale = remember(languageCode) { speechLocale(languageCode) }

    var listening by remember { mutableStateOf(false) }
    val available = remember(context) { SpeechRecognizer.isRecognitionAvailable(context) }
    val recognizer = remember(context, available) {
        if (available) runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
        else null
    }

    DisposableEffect(recognizer) {
        onDispose {
            runCatching { recognizer?.stopListening() }
            recognizer?.destroy()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startListening(recognizer, locale, onTextState, onStatusState) { listening = true }
        } else {
            onStatusState.value("Microphone permission is needed for voice input.")
        }
    }

    fun start() {
        if (!available || recognizer == null) {
            onStatusState.value("Voice input is not available on this phone.")
            return
        }
        if (listening) {
            runCatching { recognizer.stopListening() }
            listening = false
            return
        }
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            return
        }
        startListening(recognizer, locale, onTextState, onStatusState) { listening = true }
    }

    return VoiceInputState(
        available = available,
        listening = listening,
        start = { start() },
        stop = {
            runCatching { recognizer?.stopListening() }
            listening = false
        }
    )
}

private fun startListening(
    recognizer: SpeechRecognizer?,
    locale: String,
    onText: State<(String) -> Unit>,
    onStatus: State<(String?) -> Unit>,
    onListening: () -> Unit
) {
    if (recognizer == null) {
        onStatus.value("Voice input is not available on this phone.")
        return
    }
    recognizer.setRecognitionListener(object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            onListening()
            onStatus.value(null)
        }
        override fun onBeginningOfSpeech() = Unit
        override fun onRmsChanged(rmsdB: Float) = Unit
        override fun onBufferReceived(buffer: ByteArray?) = Unit
        override fun onEndOfSpeech() = Unit
        override fun onError(error: Int) {
            onStatus.value(voiceErrorMessage(error))
        }
        override fun onResults(results: Bundle?) {
            val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()?.trim().orEmpty()
            if (spoken.isNotBlank()) {
                onStatus.value(null)
                onText.value(spoken)
            }
        }
        override fun onPartialResults(partialResults: Bundle?) = Unit
        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    })
    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale)
        putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
    }
    runCatching { recognizer.startListening(intent) }.onFailure {
        onStatus.value("Could not start voice input.")
    }
}

@Composable
fun VoiceTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    textStyle: TextStyle? = null,
    onStatus: (String) -> Unit = {},
    leadingTrailingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
    onImeAction: () -> Unit = {},
    pill: Boolean = false
) {
    val keyboardActions = remember(onImeAction) { KeyboardActions(onSend = { onImeAction() }) }
    val colors = LocalSteadyColors.current
    val strings = LocalAppStrings.current
    val voice = rememberVoiceInput(
        onText = { spoken ->
            val joined = if (value.isBlank()) spoken else value.trimEnd() + " " + spoken
            onValueChange(joined)
        },
        onStatus = { message -> if (message != null) onStatus(strings.t(message)) }
    )
    SteadyTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        modifier = modifier,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        textStyle = textStyle,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        pill = pill,
        trailingIcon = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                leadingTrailingIcon?.invoke()
                if (leadingTrailingIcon != null) Spacer(Modifier.width(6.dp))
                Surface(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable { voice.start() },
                shape = RoundedCornerShape(50),
                color = if (voice.listening) colors.accent else colors.bgSubtle,
                contentColor = if (voice.listening) colors.onAccent else colors.textSecondary,
                border = BorderStroke(
                    1.dp,
                    if (voice.listening) colors.accent else colors.borderMuted
                )
            ) {
                Icon(
                    imageVector = if (voice.listening) Icons.Outlined.Stop else Icons.Outlined.Mic,
                    contentDescription = strings.t(
                        if (voice.listening) "Stop listening" else "Voice input"
                    ),
                    modifier = Modifier.size(20.dp)
                )
            }
            }
        }
    )
}
