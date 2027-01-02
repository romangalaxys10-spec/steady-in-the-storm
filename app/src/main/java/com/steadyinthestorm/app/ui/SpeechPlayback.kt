package com.steadyinthestorm.app.ui

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import com.steadyinthestorm.app.ui.LText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private const val UTTERANCE_ID = "steady-coach-reply"

class TtsController(
    val speaking: Boolean,
    val toggle: (String) -> Unit,
    val speak: (String) -> Unit,
    val stop: () -> Unit
)

@Composable
fun rememberTtsController(
    onStatus: (String) -> Unit = {},
    onDone: () -> Unit = {}
): TtsController {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val onDoneState = rememberUpdatedState(onDone)
    var engine by remember { mutableStateOf<TextToSpeech?>(null) }
    var ready by remember { mutableStateOf(false) }
    var speaking by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val created = TextToSpeech(context.applicationContext) { status ->
            ready = status == TextToSpeech.SUCCESS
        }
        created.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) { speaking = true }
            override fun onDone(utteranceId: String?) {
                speaking = false
                onDoneState.value()
            }
            override fun onError(utteranceId: String?) {
                speaking = false
                onDoneState.value()
            }
        })
        engine = created
        onDispose {
            runCatching { created.stop() }
            created.shutdown()
            engine = null
        }
    }

    fun speakRaw(raw: String) {
        val current = engine
        if (current == null || !ready) {
            onStatus(strings.t("Voice playback is not ready yet."))
            return
        }
        val locale = Locale.forLanguageTag(speechLocale(strings.language))
        val availability = current.setLanguage(locale)
        if (availability == TextToSpeech.LANG_MISSING_DATA ||
            availability == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            onStatus(strings.t("Voice for this language is not installed."))
            return
        }
        val clean = raw
            .replace(Regex("(?s)```.*?```"), " ")
            .replace(Regex("[*_#`>\\[\\]]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (clean.isBlank()) return
        val params = Bundle()
        params.putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, UTTERANCE_ID)
        current.speak(clean, TextToSpeech.QUEUE_FLUSH, params, UTTERANCE_ID)
        speaking = true
    }

    return TtsController(
        speaking = speaking,
        speak = { speakRaw(it) },
        stop = {
            engine?.stop()
            speaking = false
        },
        toggle = { raw ->
            if (speaking) {
                engine?.stop()
                speaking = false
            } else {
                speakRaw(raw)
            }
        }
    )
}

@Composable
fun ListenButton(
    text: String,
    modifier: Modifier = Modifier,
    onStatus: (String) -> Unit = {}
) {
    val colors = LocalSteadyColors.current
    val strings = LocalAppStrings.current
    val tts = rememberTtsController(onStatus)
    Surface(
        modifier = modifier.heightIn(min = 46.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (tts.speaking) colors.accentSoft else colors.bgSubtle,
        contentColor = colors.textPrimary,
        border = BorderStroke(1.dp, if (tts.speaking) colors.accent else colors.borderMuted)
    ) {
        Row(
            modifier = Modifier
                .clickable { tts.toggle(text) }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (tts.speaking) Icons.Outlined.Stop else Icons.Outlined.VolumeUp,
                contentDescription = strings.t(if (tts.speaking) "Stop" else "Listen"),
                tint = if (tts.speaking) colors.accent else colors.textSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (tts.speaking) "Stop" else "Listen",
                color = if (tts.speaking) colors.accent else colors.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ListenIconButton(
    text: String,
    modifier: Modifier = Modifier,
    onStatus: (String) -> Unit = {}
) {
    val colors = LocalSteadyColors.current
    val strings = LocalAppStrings.current
    val tts = rememberTtsController(onStatus)
    Surface(
        modifier = modifier
            .size(36.dp)
            .clip(CircleShape)
            .clickable { tts.toggle(text) },
        shape = CircleShape,
        color = if (tts.speaking) colors.accentSoft else colors.bgPrimary,
        border = BorderStroke(1.dp, if (tts.speaking) colors.accent else colors.borderMuted)
    ) {
        Icon(
            imageVector = if (tts.speaking) Icons.Outlined.Stop else Icons.Outlined.VolumeUp,
            contentDescription = strings.t(if (tts.speaking) "Stop" else "Listen"),
            tint = if (tts.speaking) colors.accent else colors.textMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}
