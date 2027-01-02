package com.steadyinthestorm.app.ai

import android.content.Context
import android.graphics.BitmapFactory
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.util.Locale
import java.util.zip.Inflater
import java.util.zip.ZipInputStream

@Immutable
data class AttachedFile(
    val uri: Uri,
    val name: String,
    val size: Long,
    val mime: String
)

data class PreparedAttachments(
    val textContext: String,
    val fileParts: List<AiFilePart> = emptyList()
)

private enum class FileKind { TEXT, DOCX, PDF, AUDIO, IMAGE, UNSUPPORTED }

private const val MAX_TEXT_CHARS = 12_000
private const val MAX_FILE_BYTES = 10 * 1024 * 1024

object AttachmentProcessor {

    fun detectKind(name: String, mime: String): String {
        val lowerMime = mime.lowercase(Locale.US)
        val lowerName = name.lowercase(Locale.US)
        return when {
            lowerMime.startsWith("audio/") || lowerName.endsWith(".m4a") ||
                lowerName.endsWith(".mp3") || lowerName.endsWith(".wav") ||
                lowerName.endsWith(".ogg") || lowerName.endsWith(".webm") ||
                lowerName.endsWith(".amr") || lowerName.endsWith(".flac") ||
                lowerName.endsWith(".aac") -> "audio"
            lowerMime == "application/pdf" || lowerName.endsWith(".pdf") -> "pdf"
            lowerName.endsWith(".docx") || lowerMime == "application/vnd.openxmlformats-officedocument.wordprocessingml.document" -> "docx"
            lowerMime == "application/msword" || lowerName.endsWith(".doc") -> "legacy_doc"
            lowerMime.startsWith("image/") -> "image"
            lowerMime.startsWith("text/") || lowerName.endsWith(".txt") ||
                lowerName.endsWith(".md") || lowerName.endsWith(".json") ||
                lowerName.endsWith(".csv") || lowerName.endsWith(".log") -> "text"
            else -> "unsupported"
        }
    }

    suspend fun prepare(
        context: Context,
        ai: AiExecutor,
        files: List<AttachedFile>
    ): PreparedAttachments = withContext(Dispatchers.IO) {
        val textBlocks = mutableListOf<String>()
        val inlineParts = mutableListOf<AiFilePart>()
        for (file in files) {
            if (file.size > MAX_FILE_BYTES) {
                throw AiException("${file.name} is larger than 10 MB. Try a smaller file.")
            }
            val bytes = try {
                context.contentResolver.openInputStream(file.uri)?.use { it.readBytes() }
                    ?: throw AiException("Could not open ${file.name}.")
            } catch (e: AiException) {
                throw e
            } catch (e: Exception) {
                throw AiException("Could not read ${file.name}. It may have moved or been deleted.")
            }
            val mime = normalizeMime(file.mime, file.name)
            when (detectKind(file.name, file.mime)) {
                "text" -> {
                    val text = String(bytes, Charsets.UTF_8).trim().take(MAX_TEXT_CHARS)
                    if (text.isNotBlank()) textBlocks += "[Attached file: ${file.name}]\n$text"
                }
                "docx" -> {
                    val text = extractDocxText(bytes)
                    if (text.isNotBlank()) {
                        textBlocks += "[Attached document: ${file.name}]\n${text.take(MAX_TEXT_CHARS)}"
                    } else {
                        throw AiException("Could not read text from ${file.name}.")
                    }
                }
                "pdf" -> {
                    when (ai.provider.type) {
                        ProviderType.GEMINI, ProviderType.ANTHROPIC ->
                            inlineParts += AiFilePart("application/pdf", b64(bytes), file.name)
                        else -> {
                            val text = extractPdfText(bytes)
                            if (text.length >= 24) {
                                textBlocks += "[Extracted from PDF: ${file.name}]\n${text.take(MAX_TEXT_CHARS)}"
                            } else {
                                throw AiException(
                                    "Could not pull readable text from ${file.name}. " +
                                        "Use Gemini or Anthropic to read scanned or complex PDFs."
                                )
                            }
                        }
                    }
                }
                "audio" -> {
                    when (ai.provider.type) {
                        ProviderType.GEMINI ->
                            inlineParts += AiFilePart(mime, b64(bytes), file.name)
                        ProviderType.OPENAI -> {
                            val wav = decodeAudioToWav(context, file.uri)
                            val wavName = file.name.substringBeforeLast('.') + ".wav"
                            val transcript = ai.transcribeAudio(wav, wavName)
                            textBlocks += "[Transcribed audio: ${file.name}]\n${transcript.take(MAX_TEXT_CHARS)}"
                        }
                        else -> throw AiException(
                            "Audio files need Gemini, Z.AI, OpenAI or Groq. " +
                                "The mic button works with every provider for live voice input."
                        )
                    }
                }
                "image" -> {
                    when (ai.provider.type) {
                        ProviderType.GEMINI, ProviderType.OPENAI ->
                            inlineParts += AiFilePart(mime, b64(bytes), file.name)
                        else -> throw AiException("Images need Gemini or an OpenAI-compatible provider.")
                    }
                }
                "legacy_doc" -> throw AiException(
                    "${file.name} is an old .doc file. Save it as .docx or PDF and attach that."
                )
                else -> throw AiException(
                    "Cannot read ${file.name}. Use text, DOCX, PDF, image or audio."
                )
            }
        }
        PreparedAttachments(textBlocks.joinToString("\n\n"), inlineParts)
    }

    internal fun normalizeMime(mime: String, name: String): String {
        val lower = mime.lowercase(Locale.US).ifBlank {
            when (File(name).extension.lowercase(Locale.US)) {
                "pdf" -> "application/pdf"
                "png" -> "image/png"
                "jpg", "jpeg" -> "image/jpeg"
                "webp" -> "image/webp"
                "m4a" -> "audio/mp4"
                "mp3" -> "audio/mpeg"
                "wav" -> "audio/wav"
                "ogg" -> "audio/ogg"
                "webm" -> "audio/webm"
                "amr" -> "audio/amr"
                "flac" -> "audio/flac"
                "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                else -> "text/plain"
            }
        }
        return when {
            lower.contains("mpeg") && lower.startsWith("audio/") -> "audio/mpeg"
            lower == "audio/x-wav" || lower == "audio/wave" -> "audio/wav"
            lower == "audio/mp4" || lower == "audio/x-m4a" -> "audio/m4a"
            lower == "image/jpg" -> "image/jpeg"
            else -> lower.substringBefore(';').trim()
        }
    }

    internal fun extractDocxText(bytes: ByteArray): String {
        val xml = ZipInputStream(bytes.inputStream()).use { zip ->
            var entry = zip.nextEntry
            var documentXml: String? = null
            while (entry != null) {
                if (entry.name == "word/document.xml") {
                    documentXml = zip.readBytes().toString(Charsets.UTF_8)
                    break
                }
                entry = zip.nextEntry
            }
            documentXml
        } ?: return ""
        return decodeXmlText(xml)
    }

    internal fun extractPdfText(bytes: ByteArray): String {
        val latin = String(bytes, Charsets.ISO_8859_1)
        val out = StringBuilder()
        val streamRegex = Regex("(?s)stream\\r?\\n(.*?)\\r?\\nendstream")
        for (match in streamRegex.findAll(latin)) {
            val prefixStart = (match.range.first - 120).coerceAtLeast(0)
            val header = latin.substring(prefixStart, match.range.first)
            val raw = match.groupValues[1].toByteArray(Charsets.ISO_8859_1)
            val data = if (header.contains("/FlateDecode")) inflate(raw) else raw
            val stream = String(data, Charsets.ISO_8859_1)
            if (!stream.contains("Tj") && !stream.contains("TJ")) continue
            collectPdfText(stream, out)
            if (out.length >= MAX_TEXT_CHARS) break
        }
        return out.toString()
            .replace(Regex("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]"), " ")
            .replace(Regex("[ \\t]{2,}"), " ")
            .trim()
    }

    private fun decodeXmlText(xml: String): String = xml
        .replace("</w:p>", "\n")
        .replace("<w:tab/>", " ")
        .replace("<w:br/>", "\n")
        .replace(Regex("<[^>]+>"), "")
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&apos;", "'")
        .replace(Regex("[ \\t]{2,}"), " ")
        .trim()

    private fun inflate(raw: ByteArray): ByteArray {
        return try {
            val inflater = Inflater(true)
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(4096)
            inflater.setInput(raw)
            while (!inflater.finished()) {
                val count = inflater.inflate(buffer)
                if (count <= 0) break
                output.write(buffer, 0, count)
            }
            inflater.end()
            output.toByteArray()
        } catch (_: Exception) {
            raw
        }
    }

    private fun collectPdfText(stream: String, out: StringBuilder) {
        val patterns = listOf(
            Regex("\\(((?:\\\\.|[^\\\\()])*)\\)\\s*Tj"),
            Regex("\\[((?:\\\\.|\\[[^\\]]*\\]|[^\\]])*)\\]\\s*TJ")
        )
        val matches = patterns.flatMap { it.findAll(stream).toList() }.sortedBy { it.range.first }
        for (match in matches) {
            val body = match.groupValues[1]
            val chunk = if (match.value.startsWith("[")) {
                val hexOrLiteral = Regex("<([0-9A-Fa-f\\s]+)>|\\(((?:\\\\.|[^\\\\()])*)\\)")
                hexOrLiteral.findAll(body).joinToString("") { part ->
                    val hex = part.groupValues[1]
                    val literal = part.groupValues[2]
                    if (hex.isNotBlank()) decodePdfHex(hex) else decodePdfLiteral(literal)
                }
            } else {
                decodePdfLiteral(body)
            }
            if (chunk.isNotBlank()) {
                out.append(chunk).append(' ')
                if (out.length >= MAX_TEXT_CHARS) return
            }
        }
    }

    private fun decodePdfLiteral(raw: String): String {
        val bytes = ByteArrayOutputStream()
        var i = 0
        while (i < raw.length) {
            val c = raw[i]
            if (c == '\\' && i + 1 < raw.length) {
                i++
                when (raw[i]) {
                    'n' -> bytes.write('\n'.code)
                    'r' -> bytes.write('\r'.code)
                    't' -> bytes.write('\t'.code)
                    'b' -> bytes.write('\b'.code)
                    'f' -> bytes.write('\u000C'.code)
                    '(' , ')', '\\' -> bytes.write(raw[i].code)
                    in '0'..'7' -> {
                        var octal = raw[i] - '0'
                        var digits = 1
                        while (digits < 3 && i + 1 < raw.length && raw[i + 1] in '0'..'7') {
                            i++
                            octal = octal * 8 + (raw[i] - '0')
                            digits++
                        }
                        bytes.write(octal and 0xFF)
                    }
                    '\r' -> if (i + 1 < raw.length && raw[i + 1] == '\n') i++
                    '\n' -> Unit
                    else -> bytes.write(raw[i].code)
                }
            } else {
                bytes.write(c.code and 0xFF)
            }
            i++
        }
        val data = bytes.toByteArray()
        return if (data.size >= 2 && data[0] == 0xFE.toByte() && data[1] == 0xFF.toByte()) {
            String(data, 2, data.size - 2, Charsets.UTF_16BE)
        } else {
            String(data, Charsets.ISO_8859_1)
        }
    }

    private fun decodePdfHex(hex: String): String {
        val cleaned = hex.filter { it.isDigit() || it in 'A'..'F' || it in 'a'..'f' }
        if (cleaned.length % 2 != 0) return ""
        val data = ByteArray(cleaned.length / 2) { i ->
            cleaned.substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
        return if (data.size >= 2 && data[0] == 0xFE.toByte() && data[1] == 0xFF.toByte()) {
            String(data, 2, data.size - 2, Charsets.UTF_16BE)
        } else {
            String(data, Charsets.ISO_8859_1)
        }
    }

    private fun b64(bytes: ByteArray): String = java.util.Base64.getEncoder().encodeToString(bytes)

    /**
     * Decodes any Android-supported audio file to 16 kHz mono 16-bit PCM WAV.
     */
    private fun formatInt(format: MediaFormat, key: String, fallback: Int): Int =
        try {
            format.getInteger(key)
        } catch (_: Exception) {
            fallback
        }

    internal fun decodeAudioToWav(context: Context, uri: Uri, maxSeconds: Int = 120): ByteArray {
        val extractor = MediaExtractor().apply { setDataSource(context, uri, null) }
        try {
            val track = (0 until extractor.trackCount).firstOrNull { index ->
                extractor.getTrackFormat(index).getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true
            } ?: throw AiException("No audio track found in this recording.")
            extractor.selectTrack(track)
            val inputFormat = extractor.getTrackFormat(track)
            val inputMime = inputFormat.getString(MediaFormat.KEY_MIME)
                ?: throw AiException("Could not identify this audio format.")
            val sampleRate = 16_000
            val channels = 1
            val codec = MediaCodec.createDecoderByType(inputMime)
            val outputFormat = MediaFormat.createAudioFormat(
                MediaFormat.MIMETYPE_AUDIO_RAW,
                sampleRate,
                channels
            )
            val pcm = ByteArrayOutputStream()
            val info = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            var srcRate = formatInt(inputFormat, MediaFormat.KEY_SAMPLE_RATE, sampleRate)
            var srcChannels = formatInt(inputFormat, MediaFormat.KEY_CHANNEL_COUNT, channels)
            val maxBytes = sampleRate * channels * 2 * maxSeconds
            try {
                codec.configure(outputFormat, null, null, 0)
                codec.start()
                while (!outputDone && pcm.size() < maxBytes) {
                    if (!inputDone) {
                        val inputIndex = codec.dequeueInputBuffer(10_000)
                        if (inputIndex >= 0) {
                            val inputBuffer = codec.getInputBuffer(inputIndex) ?: break
                            val size = extractor.readSampleData(inputBuffer, 0)
                            if (size < 0) {
                                codec.queueInputBuffer(
                                    inputIndex, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM
                                )
                                inputDone = true
                            } else {
                                codec.queueInputBuffer(inputIndex, 0, size, extractor.sampleTime, 0)
                                extractor.advance()
                            }
                        }
                    }
                    when (val outputIndex = codec.dequeueOutputBuffer(info, 10_000)) {
                        MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            val negotiated = codec.outputFormat
                            srcRate = formatInt(negotiated, MediaFormat.KEY_SAMPLE_RATE, srcRate)
                            srcChannels = formatInt(negotiated, MediaFormat.KEY_CHANNEL_COUNT, srcChannels)
                        }
                        MediaCodec.INFO_TRY_AGAIN_LATER -> Unit
                        else -> if (outputIndex >= 0) {
                            val outputBuffer = codec.getOutputBuffer(outputIndex)
                            if (outputBuffer != null && info.size > 0) {
                                val chunk = ByteArray(info.size)
                                outputBuffer.get(chunk)
                                val limit = minOf(chunk.size, maxBytes - pcm.size())
                                pcm.write(chunk, 0, limit)
                            }
                            codec.releaseOutputBuffer(outputIndex, false)
                            if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) {
                                outputDone = true
                            }
                        }
                    }
                }
            } finally {
                runCatching { codec.stop() }
                codec.release()
            }
            if (pcm.size() < 3_200) {
                throw AiException("This recording is too short or could not be decoded.")
            }
            val converted = if (srcRate == sampleRate && srcChannels == channels) {
                pcm.toByteArray()
            } else {
                resampleTo16kMono(pcm.toByteArray(), srcRate, srcChannels)
            }
            return buildWav(converted, sampleRate, channels)
        } finally {
            extractor.release()
        }
    }

    private fun resampleTo16kMono(pcm: ByteArray, srcRate: Int, srcChannels: Int): ByteArray {
        val srcFrames = pcm.size / (2 * srcChannels.coerceAtLeast(1))
        val ratio = srcRate.toDouble() / 16_000.0
        val outFrames = (srcFrames / ratio).toInt().coerceAtLeast(1)
        val out = ByteArrayOutputStream(outFrames * 2)
        val step = srcRate.toDouble() / 16_000.0 * srcChannels
        var pos = 0.0
        repeat(outFrames) {
            val idx = pos.toInt().coerceIn(0, srcFrames - 1)
            var sum = 0
            for (c in 0 until srcChannels) {
                val offset = (idx * srcChannels + c) * 2
                if (offset + 1 < pcm.size) {
                    sum += ((pcm[offset + 1].toInt() shl 8) or (pcm[offset].toInt() and 0xFF)).toShort().toInt()
                }
            }
            val sample = (sum / srcChannels).coerceIn(-32768, 32767)
            out.write(sample and 0xFF)
            out.write((sample shr 8) and 0xFF)
            pos += step
        }
        return out.toByteArray()
    }

    private fun buildWav(pcm: ByteArray, sampleRate: Int, channels: Int): ByteArray {
        val out = ByteArrayOutputStream(44 + pcm.size)
        fun writeInt(value: Int) {
            out.write(value and 0xFF)
            out.write((value shr 8) and 0xFF)
            out.write((value shr 16) and 0xFF)
            out.write((value shr 24) and 0xFF)
        }
        fun writeShort(value: Int) {
            out.write(value and 0xFF)
            out.write((value shr 8) and 0xFF)
        }
        out.write("RIFF".toByteArray(Charsets.US_ASCII))
        writeInt(36 + pcm.size)
        out.write("WAVEfmt ".toByteArray(Charsets.US_ASCII))
        writeInt(16)
        writeShort(1)
        writeShort(channels)
        writeInt(sampleRate)
        writeInt(sampleRate * channels * 2)
        writeShort(channels * 2)
        writeShort(16)
        out.write("data".toByteArray(Charsets.US_ASCII))
        writeInt(pcm.size)
        out.write(pcm)
        return out.toByteArray()
    }
}
