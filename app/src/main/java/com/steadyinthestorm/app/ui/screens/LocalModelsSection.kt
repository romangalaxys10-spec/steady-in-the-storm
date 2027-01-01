package com.steadyinthestorm.app.ui.screens

import android.content.Context
import android.net.Uri
import android.os.SystemClock
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.steadyinthestorm.app.ai.AiException
import com.steadyinthestorm.app.ai.AiSettingsStore
import com.steadyinthestorm.app.ai.LocalLlmEngine
import com.steadyinthestorm.app.ai.LocalModelSpec
import com.steadyinthestorm.app.ai.LocalModels
import com.steadyinthestorm.app.ui.AccentButton
import com.steadyinthestorm.app.ui.BodyText
import com.steadyinthestorm.app.ui.EditorialTitle
import com.steadyinthestorm.app.ui.InfoBox
import com.steadyinthestorm.app.ui.LocalSteadyColors
import com.steadyinthestorm.app.ui.OnAccent
import com.steadyinthestorm.app.ui.SecondaryButton
import com.steadyinthestorm.app.ui.SectionLabel
import com.steadyinthestorm.app.ui.SteadyCard
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.util.Locale

private data class ModelDownloadState(
    val status: String = "idle",
    val bytes: Long = 0L,
    val total: Long = 0L,
    val error: String? = null
)

@Composable
internal fun LocalModelsSection(
    activeLocalModelId: String,
    localActive: Boolean,
    localModelsVersion: Int,
    onUseLocalModel: (String) -> Unit,
    onLocalModelsChanged: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSteadyColors.current
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val prefs = remember { AiSettingsStore(context) }

    var customModels by remember { mutableStateOf(prefs.customLocalModels()) }
    var downloads by remember {
        mutableStateOf(initialDownloadStates(context, LocalModels.catalog(prefs.customLocalModels())))
    }
    var importing by remember { mutableStateOf(false) }
    val jobs = remember { mutableMapOf<String, Job>() }

    LaunchedEffect(localModelsVersion) {
        customModels = prefs.customLocalModels()
    }

    val allModels = remember(localModelsVersion, customModels) { LocalModels.catalog(customModels) }
    val activeSpec = allModels.firstOrNull { it.id == activeLocalModelId }

    fun deleteModel(spec: LocalModelSpec) {
        jobs.remove(spec.id)?.cancel()
        scope.launch {
            val target = LocalModels.file(context, spec)
            val part = LocalModels.partialFile(context, spec)
            withContext(Dispatchers.IO) {
                LocalLlmEngine.unload(target.absolutePath)
                runCatching { target.delete() }
                runCatching { part.delete() }
            }
            if (spec.isCustom) {
                val updated = prefs.customLocalModels().filterNot { it.id == spec.id }
                prefs.saveCustomLocalModels(updated)
                customModels = updated
            }
            downloads = downloads - spec.id
            onLocalModelsChanged()
            onToast("Model deleted")
        }
    }

    fun removePartial(spec: LocalModelSpec) {
        jobs.remove(spec.id)?.cancel()
        scope.launch {
            withContext(Dispatchers.IO) { runCatching { LocalModels.partialFile(context, spec).delete() } }
            downloads = downloads - spec.id
        }
    }

    fun startDownload(spec: LocalModelSpec) {
        if (jobs[spec.id]?.isActive == true) return
        val part = LocalModels.partialFile(context, spec)
        val startBytes = if (part.exists()) part.length() else 0L
        downloads = downloads + (spec.id to ModelDownloadState("downloading", startBytes, spec.sizeBytes, null))

        val job = scope.launch {
            try {
                downloadModelFile(
                    context = context,
                    spec = spec,
                    onProgress = { bytes, total ->
                        downloads = downloads + (
                            spec.id to ModelDownloadState("downloading", bytes, total, null)
                            )
                    }
                )
                downloads = downloads + (
                    spec.id to ModelDownloadState("done", spec.sizeBytes, spec.sizeBytes, null)
                    )
                onLocalModelsChanged()
                onToast("${spec.name} is ready")
            } catch (e: CancellationException) {
                val bytes = if (part.exists()) part.length() else 0L
                downloads = downloads + (
                    spec.id to ModelDownloadState("paused", bytes, spec.sizeBytes, null)
                    )
            } catch (e: Exception) {
                val bytes = if (part.exists()) part.length() else 0L
                downloads = downloads + (
                    spec.id to ModelDownloadState("error", bytes, spec.sizeBytes, e.message ?: "Download failed")
                    )
            } finally {
                jobs.remove(spec.id)
            }
        }
        jobs[spec.id] = job
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            importing = true
            scope.launch {
                try {
                    val imported = withContext(Dispatchers.IO) { importModelFile(context, uri) }
                    val updated = prefs.customLocalModels() + imported
                    prefs.saveCustomLocalModels(updated)
                    customModels = updated
                    onLocalModelsChanged()
                    onToast("Imported ${imported.name}")
                } catch (e: Exception) {
                    onToast(e.message ?: "Could not import the model file")
                } finally {
                    importing = false
                }
            }
        }
    }

    SteadyCard(modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(22.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionLabel("On-Device Models")
            EditorialTitle("Private AI on this phone", size = 22.sp, lineHeight = 28.sp)
            BodyText(
                text = "Download a small model once, then run it fully offline with no API key. Models need free storage and RAM. Start with Qwen2.5 0.5B, or choose SmolLM for the fastest replies on older phones. On-device answers are shorter than cloud models.",
                size = 13.sp,
                lineHeight = 20.sp
            )

            InfoBox(
                label = "Current on-device model",
                text = when {
                    activeSpec == null -> "No model selected yet. Download one below and tap Use."
                    LocalModels.isInstalled(context, activeSpec) && localActive ->
                        "${activeSpec.name} is active for AI mode."
                    LocalModels.isInstalled(context, activeSpec) ->
                        "${activeSpec.name} is installed. A cloud provider is active; tap Use on the model to switch."
                    else -> "${activeSpec.name} is selected but not installed."
                }
            )

            val currentModelLabel = when {
                activeSpec == null -> "No local model selected"
                LocalModels.isInstalled(context, activeSpec) && localActive -> "${activeSpec.name} · ready offline"
                else -> "No local model active"
            }
            Text(
                text = "Status: $currentModelLabel",
                color = colors.accent,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.SemiBold
            )

            allModels.forEach { spec ->
                val installed = LocalModels.isInstalled(context, spec)
                val state = downloads[spec.id] ?: ModelDownloadState()
                val active = installed && localActive && spec.id == activeLocalModelId
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.bgSubtle,
                    contentColor = colors.textPrimary,
                    border = BorderStroke(
                        1.dp,
                        if (active) colors.accent.copy(alpha = 0.65f) else colors.borderMuted
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = spec.name,
                                modifier = Modifier.weight(1f),
                                color = colors.textPrimary,
                                fontSize = 15.sp,
                                lineHeight = 21.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (spec.isCustom) {
                                Badge(text = "IMPORTED", accent = false)
                                Spacer(Modifier.width(6.dp))
                            }
                            when {
                                active -> Badge(text = "ACTIVE", accent = true)
                                installed -> Badge(text = "INSTALLED", accent = true)
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = spec.description,
                            color = colors.textSecondary,
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = "${LocalModels.formatBytes(spec.sizeBytes)} · needs about ${spec.minRamGb} GB RAM · ${spec.speed}",
                            color = colors.textMuted,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                        Spacer(Modifier.height(10.dp))

                        if (installed) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AccentButton(
                                    text = if (active) "Active for AI" else "Use",
                                    onClick = { onUseLocalModel(spec.id) },
                                    enabled = !active,
                                    modifier = Modifier.weight(1f),
                                    minHeight = 42.dp
                                )
                                SecondaryButton(
                                    text = "Delete",
                                    onClick = { deleteModel(spec) },
                                    contentColor = colors.accent,
                                    minHeight = 42.dp
                                )
                            }
                        } else {
                            val isDownloading = state.status == "downloading"
                            val fraction = if (state.total > 0L) {
                                (state.bytes.toFloat() / state.total.toFloat()).coerceIn(0f, 1f)
                            } else {
                                0f
                            }

                            if (isDownloading || state.status == "paused" || state.status == "error") {
                                LinearProgressIndicator(
                                    progress = { fraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp),
                                    color = colors.accent,
                                    trackColor = colors.bgPrimary
                                )
                                Spacer(Modifier.height(6.dp))
                                val percent = (fraction * 100f).toInt()
                                val statusLine = when (state.status) {
                                    "downloading" -> "Downloading $percent% · ${LocalModels.formatBytes(state.bytes)} of ${LocalModels.formatBytes(state.total)}"
                                    "paused" -> "Paused at $percent% · ${LocalModels.formatBytes(state.bytes)} saved"
                                    else -> "Download stopped at $percent%"
                                }
                                Text(
                                    text = statusLine,
                                    color = colors.textSecondary,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                if (state.status == "error" && !state.error.isNullOrBlank()) {
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = state.error,
                                        color = colors.accent,
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp
                                    )
                                }
                                Spacer(Modifier.height(9.dp))
                            }

                            when {
                                isDownloading -> {
                                    SecondaryButton(
                                        text = "Pause Download",
                                        onClick = { jobs[spec.id]?.cancel() },
                                        modifier = Modifier.fillMaxWidth(),
                                        minHeight = 42.dp
                                    )
                                }
                                state.status == "paused" || state.status == "error" -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        AccentButton(
                                            text = if (state.bytes > 0L) "Resume Download" else "Retry Download",
                                            onClick = { startDownload(spec) },
                                            modifier = Modifier.weight(1f),
                                            minHeight = 42.dp
                                        )
                                        SecondaryButton(
                                            text = "Remove File",
                                            onClick = { removePartial(spec) },
                                            contentColor = colors.accent,
                                            minHeight = 42.dp
                                        )
                                    }
                                }
                                else -> {
                                    AccentButton(
                                        text = "Download ${LocalModels.formatBytes(spec.sizeBytes)}",
                                        onClick = { startDownload(spec) },
                                        modifier = Modifier.fillMaxWidth(),
                                        minHeight = 42.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.borderMuted)
            )

            SecondaryButton(
                text = if (importing) "Importing model..." else "Import a .task model from this phone",
                onClick = { if (!importing) importLauncher.launch(arrayOf("*/*")) },
                modifier = Modifier.fillMaxWidth()
            )
            if (importing) {
                AiLoadingCard(text = "Copying the model into the app. Large files can take a minute.")
            }
            Text(
                text = "Downloads come from Hugging Face. Only MediaPipe-compatible .task or .litertlm files are supported. Imported files are copied into the app's storage and can be deleted here. Local models run on the CPU and need about 2-4 GB of free RAM.",
                color = colors.textMuted,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun Badge(text: String, accent: Boolean) {
    val colors = LocalSteadyColors.current
    Surface(
        shape = RoundedCornerShape(50),
        color = if (accent) colors.accentSoft else colors.bgPrimary,
        border = BorderStroke(1.dp, if (accent) colors.accent.copy(alpha = 0.45f) else colors.borderMuted)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            color = if (accent) colors.accent else colors.textMuted,
            fontSize = 9.sp,
            lineHeight = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )
    }
}

private fun initialDownloadStates(context: Context, models: List<LocalModelSpec>): Map<String, ModelDownloadState> {
    val result = mutableMapOf<String, ModelDownloadState>()
    models.forEach { spec ->
        if (LocalModels.isInstalled(context, spec)) return@forEach
        val part = LocalModels.partialFile(context, spec)
        if (part.exists() && part.length() > 0L) {
            result[spec.id] = ModelDownloadState(
                status = "paused",
                bytes = part.length(),
                total = if (spec.sizeBytes > 0L) spec.sizeBytes else part.length(),
                error = null
            )
        }
    }
    return result
}

private suspend fun downloadModelFile(
    context: Context,
    spec: LocalModelSpec,
    onProgress: (Long, Long) -> Unit
) {
    if (spec.url.isBlank()) throw AiException("This model has no download address. Import the file from this phone instead.")
    withContext(Dispatchers.IO) {
        val target = LocalModels.file(context, spec)
        val part = LocalModels.partialFile(context, spec)
        if (target.exists() && target.length() > 1_000_000L) return@withContext

        var existing = if (part.exists()) part.length() else 0L
        if (existing > 0L && spec.sizeBytes > 0L && existing >= spec.sizeBytes) {
            if (part.renameTo(target)) {
                withContext(Dispatchers.Main.immediate) { onProgress(target.length(), target.length()) }
                return@withContext
            }
            part.delete()
            existing = 0L
        }

        var restarted = false
        while (true) {
            ensureActive()
            val connection = URL(spec.url).openConnection() as HttpURLConnection
            connection.connectTimeout = 20_000
            connection.readTimeout = 60_000
            connection.instanceFollowRedirects = true
            connection.setRequestProperty("User-Agent", "SteadyInTheStorm/2.0 (Android)")
            if (existing > 0L) connection.setRequestProperty("Range", "bytes=$existing-")
            try {
                val code = connection.responseCode
                if (code == 416 && existing > 0L && !restarted) {
                    restarted = true
                    existing = 0L
                    part.delete()
                    connection.disconnect()
                    continue
                }
                if (code !in 200..299) {
                    val body = runCatching {
                        connection.errorStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                    }.getOrDefault("")
                    val extra = if (code == 401 || code == 403) " The model may need a license acceptance or sign-in." else ""
                    throw AiException("Download failed (HTTP $code).$extra ${body.take(140).trim()}".trim())
                }

                val append = code == 206 && existing > 0L
                if (!append && existing > 0L) {
                    part.delete()
                    existing = 0L
                }
                val contentLength = connection.contentLengthLong
                val total = when {
                    contentLength > 0L -> existing + contentLength
                    spec.sizeBytes > 0L -> spec.sizeBytes
                    else -> 0L
                }
                var downloaded = existing
                var lastUpdate = 0L
                withContext(Dispatchers.Main.immediate) { onProgress(downloaded, total) }

                FileOutputStream(part, append).use { output ->
                    connection.inputStream.use { input ->
                        val buffer = ByteArray(128 * 1024)
                        while (true) {
                            ensureActive()
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val now = SystemClock.elapsedRealtime()
                            if (now - lastUpdate >= 300L) {
                                lastUpdate = now
                                val progressBytes = downloaded
                                withContext(Dispatchers.Main.immediate) { onProgress(progressBytes, total) }
                            }
                        }
                    }
                }

                if (spec.sizeBytes > 0L && part.length() < spec.sizeBytes) {
                    throw AiException("The download stopped early. Tap Resume Download to continue.")
                }
                if (target.exists()) target.delete()
                if (!part.renameTo(target)) {
                    throw AiException("Could not save the model file on this phone.")
                }
                withContext(Dispatchers.Main.immediate) { onProgress(target.length(), target.length()) }
                break
            } catch (e: AiException) {
                throw e
            } catch (e: CancellationException) {
                throw e
            } catch (e: SocketTimeoutException) {
                throw AiException("The download timed out. Tap Resume Download to continue.")
            } catch (e: IOException) {
                throw AiException("Download error: ${e.message ?: "connection failed"}. Tap Resume Download to continue.")
            } finally {
                connection.disconnect()
            }
        }
    }
}

private suspend fun importModelFile(context: Context, uri: Uri): LocalModelSpec {
    val originalName = queryDisplayName(context, uri) ?: "imported-model.task"
    val lower = originalName.lowercase(Locale.US)
    if (!lower.endsWith(".task") && !lower.endsWith(".litertlm")) {
        throw AiException("Choose a .task or .litertlm model file.")
    }
    val extension = if (lower.endsWith(".litertlm")) ".litertlm" else ".task"
    val safeName = originalName.replace(Regex("[^A-Za-z0-9._-]"), "_").takeLast(70)
    val storedName = "imported_${System.currentTimeMillis()}_$safeName"
    val target = File(LocalModels.directory(context), storedName)
    try {
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(target).use { output ->
                val buffer = ByteArray(128 * 1024)
                while (true) {
                    val read = input.read(buffer)
                    if (read == -1) break
                    output.write(buffer, 0, read)
                }
            }
        } ?: throw AiException("Could not open the selected file.")
        if (target.length() < 1_000_000L) {
            throw AiException("The selected file is too small to be a local model.")
        }
    } catch (e: Exception) {
        runCatching { target.delete() }
        throw e
    }
    val displayName = originalName
        .removeSuffix(extension)
        .replace('_', ' ')
        .replace('-', ' ')
        .replace(Regex("\\s+"), " ")
        .trim()
        .take(44)
        .ifBlank { "Imported model" }
    return LocalModelSpec(
        id = "imported-${System.currentTimeMillis()}",
        name = displayName,
        description = "Imported from this phone. Compatibility and speed depend on the model file.",
        url = "",
        fileName = storedName,
        sizeBytes = target.length(),
        minRamGb = 3,
        speed = "Varies by phone",
        maxTokens = 1024,
        promptFormat = LocalModels.promptFormatForFileName(originalName),
        isCustom = true
    )
}

private fun queryDisplayName(context: Context, uri: Uri): String? {
    return try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    } catch (e: Exception) {
        null
    }
}
