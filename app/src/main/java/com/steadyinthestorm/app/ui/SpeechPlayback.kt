package com.steadyinthestorm.app.ui

import android.media.AudioAttributes
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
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
private const val MAX_SPOKEN_CHUNKS = 12

/** Calm, warm phone-call prosody. A touch slower and a touch brighter than the engine default. */
internal const val SPEAK_PITCH = 1.06f
internal const val SPEAK_RATE = 0.97f
internal const val SENTENCE_PAUSE_MS = 190L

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
            override fun onStart(utteranceId: String?) {
                speaking = true
            }

            override fun onDone(utteranceId: String?) {
                if (utteranceId == null || utteranceId == UTTERANCE_ID) {
                    speaking = false
                    onDoneState.value()
                }
            }

            override fun onError(utteranceId: String?) {
                if (utteranceId == null || utteranceId == UTTERANCE_ID) {
                    speaking = false
                    onDoneState.value()
                }
            }
        })
        runCatching {
            created.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
        }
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
            val languageOnly = Locale(locale.language)
            val fallback = current.setLanguage(languageOnly)
            if (fallback == TextToSpeech.LANG_MISSING_DATA ||
                fallback == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                onStatus(strings.t("Voice for this language is not installed."))
                return
            }
        }
        applyBestVoice(current, locale)
        runCatching { current.setPitch(SPEAK_PITCH) }
        runCatching { current.setSpeechRate(SPEAK_RATE) }

        val clean = spokenText(raw, english = strings.language == "en" || strings.language == "both")
        if (clean.isBlank()) return
        val chunks = spokenChunks(clean)
        if (chunks.isEmpty()) return

        chunks.forEachIndexed { index, chunk ->
            val isLast = index == chunks.lastIndex
            val id = if (isLast) UTTERANCE_ID else "steady-chunk-$index"
            if (index == 0) {
                val ok = current.speak(chunk, TextToSpeech.QUEUE_FLUSH, bundle(id), id)
                if (ok != TextToSpeech.SUCCESS) {
                    speaking = false
                    return
                }
            } else {
                runCatching {
                    current.playSilentUtterance(SENTENCE_PAUSE_MS, TextToSpeech.QUEUE_ADD, "steady-pause-$index")
                }
                current.speak(chunk, TextToSpeech.QUEUE_ADD, bundle(id), id)
            }
        }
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

private fun bundle(utteranceId: String): Bundle = Bundle().apply {
    putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, utteranceId)
}

/**
 * Prefer the most natural voice the phone actually has installed:
 * neural / natural / network voices over the old compact ones,
 * and a matching country where possible.
 */
private fun applyBestVoice(engine: TextToSpeech, locale: Locale) {
    val voices = runCatching { engine.voices }.getOrNull().orEmpty()
    if (voices.isEmpty()) return
    val best = voices
        .filter { voice ->
            val v = voice.locale
            v.language == locale.language &&
                (
                    v.country.isBlank() ||
                        locale.country.isBlank() ||
                        v.country.equals(locale.country, ignoreCase = true)
                    )
        }
        .maxByOrNull(::voiceScore)
        ?: return
    if (runCatching { engine.voice?.name }.getOrNull() == best.name) return
    runCatching { engine.voice = best }
}

private fun voiceScore(voice: Voice): Int {
    val name = voice.name.lowercase(Locale.US)
    var score = voice.quality / 50
    if ("natural" in name || "neural" in name) score += 14
    if ("network" in name) score += 8
    if (Regex("x-i(ox|ol|om|od|oe|ec)") in name) score += 6
    if ("female" in name) score += 2
    if ("local" in name) score += 1
    if ("compact" in name || "pico" in name || "eloquence" in name || "espeak" in name) score -= 10
    if (voice.isNetworkConnectionRequired) score -= 1
    return score
}

/** Split into sentences so each one gets its own small pause. */
internal fun spokenChunks(text: String): List<String> {
    val parts = text
        .split(Regex("(?<=[.!?])\\s+"))
        .map { it.trim() }
        .filter { it.isNotBlank() }
    if (parts.size <= MAX_SPOKEN_CHUNKS) return parts
    val head = parts.take(MAX_SPOKEN_CHUNKS - 1)
    val tail = parts.drop(MAX_SPOKEN_CHUNKS - 1).joinToString(" ")
    return head + listOf(tail)
}

/** Strip the things a voice engine reads out loud and should not. */
internal fun spokenText(raw: String, english: Boolean = false): String {
    var text = raw
        .replace(Regex("(?s)```.*?```"), " ")
        .replace(Regex("https?://\\S+"), " ")
        .replace(Regex("[*_#`>\\[\\]{}<>|\\\\]"), " ")
        .replace(Regex("[\\p{So}\\p{Sk}\\p{Cs}\\p{Cn}]"), " ")
        .replace('…', '.')
        .replace(Regex("([!?.])\\1+"), "$1")
        .replace('\u2014', ',')
        .replace('\u2013', ' ')
        .replace(Regex("\\s+"), " ")
        .trim()
    if (english) {
        text = text
            .replace(Regex("\\be\\.g\\.", RegexOption.IGNORE_CASE), "for example")
            .replace(Regex("\\bi\\.e\\.", RegexOption.IGNORE_CASE), "that is")
            .replace(" & ", " and ")
    }
    return text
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
