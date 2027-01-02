package com.steadyinthestorm.app.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.steadyinthestorm.app.ai.AiSettingsStore
import com.steadyinthestorm.app.ai.AppDatabase
import com.steadyinthestorm.app.data.BackupHost
import com.steadyinthestorm.app.data.BackupManager
import com.steadyinthestorm.app.data.BackupPreview
import com.steadyinthestorm.app.data.BackupRemote
import com.steadyinthestorm.app.data.BackupRemoteClient
import com.steadyinthestorm.app.data.BackupRemoteStore
import com.steadyinthestorm.app.data.Store
import com.steadyinthestorm.app.ui.AccentButton
import com.steadyinthestorm.app.ui.BodyText
import com.steadyinthestorm.app.ui.EditorialTitle
import com.steadyinthestorm.app.ui.InfoBox
import com.steadyinthestorm.app.ui.LocalSteadyColors
import com.steadyinthestorm.app.ui.SecondaryButton
import com.steadyinthestorm.app.ui.SectionLabel
import com.steadyinthestorm.app.ui.SteadyCard
import com.steadyinthestorm.app.ui.SteadyTextField
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private data class PendingImport(
    val preview: BackupPreview,
    val raw: String,
    val source: String
)

@Composable
fun BackupScreen(
    db: AppDatabase,
    store: Store,
    aiPrefs: AiSettingsStore,
    onRestoreApplied: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSteadyColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val manager = remember { BackupManager(context, db, store, aiPrefs) }
    val remoteStore = remember { BackupRemoteStore(context) }
    val client = remember { BackupRemoteClient() }

    var remotes by remember { mutableStateOf(remoteStore.remotes()) }
    var includeApiKeys by remember { mutableStateOf(remoteStore.includeApiKeys) }
    var busy by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var pendingImport by remember { mutableStateOf<PendingImport?>(null) }
    var showBackupInfo by remember { mutableStateOf(false) }
    var showBackupOptions by remember { mutableStateOf(false) }

    var showRemoteForm by remember { mutableStateOf(false) }
    var editingRemoteId by remember { mutableStateOf<String?>(null) }
    var formHost by remember { mutableStateOf(BackupHost.GITHUB) }
    var formName by remember { mutableStateOf("") }
    var formRepo by remember { mutableStateOf("") }
    var formBranch by remember { mutableStateOf("") }
    var formPath by remember { mutableStateOf("steady-backup/backup.json") }
    var formToken by remember { mutableStateOf("") }
    var formApiBase by remember { mutableStateOf("") }

    fun closeRemoteForm() {
        showRemoteForm = false
        editingRemoteId = null
        formHost = BackupHost.GITHUB
        formName = ""
        formRepo = ""
        formBranch = ""
        formPath = "steady-backup/backup.json"
        formToken = ""
        formApiBase = ""
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            busy = "Writing backup file..."
            error = null
            val result = runCatching {
                val json = withContext(Dispatchers.IO) { manager.buildBackup(includeApiKeys) }
                withContext(Dispatchers.IO) {
                    val stream = context.contentResolver.openOutputStream(uri)
                        ?: throw IllegalStateException("Could not open the selected file for writing.")
                    stream.bufferedWriter(Charsets.UTF_8).use { it.write(json) }
                }
            }
            busy = null
            result.onSuccess {
                message = "Backup file saved."
                onToast("Backup exported")
            }.onFailure {
                error = it.message ?: "Could not export the backup."
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            busy = "Reading backup file..."
            error = null
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    val stream = context.contentResolver.openInputStream(uri)
                        ?: throw IllegalStateException("Could not open the selected file.")
                    val raw = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val preview = manager.parseBackup(raw)
                    PendingImport(preview, raw, "local file")
                }
            }
            busy = null
            result.onSuccess { pendingImport = it }
                .onFailure { error = it.message ?: "Could not read this backup file." }
        }
    }

    fun applyImport(pending: PendingImport, replace: Boolean) {
        if (busy != null) return
        scope.launch {
            busy = if (replace) "Replacing data from backup..." else "Merging backup..."
            error = null
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    manager.applyBackup(pending.preview, replace)
                }
            }
            busy = null
            result.onSuccess { restored ->
                pendingImport = null
                onRestoreApplied()
                message = "Restored ${restored.conversations} chats, ${restored.messages} messages, ${restored.memories} memories, ${restored.insights} saved items, ${restored.therapists} therapists and ${restored.toolbox} tools."
                onToast("Backup restored")
            }.onFailure {
                error = it.message ?: "Could not restore the backup."
            }
        }
    }

    fun runRemoteAction(label: String, block: suspend () -> String) {
        if (busy != null) return
        scope.launch {
            busy = label
            error = null
            message = null
            val result = runCatching { block() }
            busy = null
            result.onSuccess { message = it }
                .onFailure { error = it.message ?: "The remote request failed." }
        }
    }

    fun uploadRemote(remote: BackupRemote) {
        runRemoteAction("Pushing backup to ${remote.host.label}...") {
            val json = withContext(Dispatchers.IO) { manager.buildBackup(includeApiKeys) }
            val stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
            val result = client.upload(remote, json, "Steady in the Storm backup $stamp")
            remoteStore.touchBackup(remote.id)
            remotes = remoteStore.remotes()
            result
        }
    }

    fun downloadRemote(remote: BackupRemote) {
        runRemoteAction("Pulling backup from ${remote.host.label}...") {
            val raw = client.download(remote)
            val preview = manager.parseBackup(raw)
            pendingImport = PendingImport(preview, raw, "${remote.host.label} · ${remote.repo}")
            "Backup pulled. Check the summary and choose how to restore it."
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 900.dp)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(22.dp)) {
                SectionLabel("Your Data")
                Spacer(Modifier.height(5.dp))
                EditorialTitle("Backup & restore", size = 24.sp, lineHeight = 30.sp)
                Spacer(Modifier.height(8.dp))
                BodyText(
                    text = "One file saves everything on this phone.",
                    size = 14.sp,
                    lineHeight = 21.sp
                )
                Text(
                    text = if (showBackupInfo) "Hide what's included" else "What's included?",
                    modifier = Modifier
                        .clickable { showBackupInfo = !showBackupInfo }
                        .padding(vertical = 4.dp),
                    color = colors.textMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (showBackupInfo) {
                    InfoBox(
                        label = "What is included",
                        text = "Chats, memories, saved guidance, therapists, toolbox, daily loop progress and AI provider settings."
                    )
                }
            }

            if (busy != null) {
                SteadyCard(modifier = Modifier.fillMaxWidth(), subtle = true, contentPadding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = colors.accent,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = busy.orEmpty(),
                            color = colors.textSecondary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            error?.let { text ->
                AiErrorCard(message = text)
            }
            message?.let { text ->
                SteadyCard(modifier = Modifier.fillMaxWidth(), subtle = true, contentPadding = PaddingValues(14.dp)) {
                    BodyText(
                        text = text,
                        color = colors.textPrimary,
                        size = 13.sp,
                        lineHeight = 19.sp
                    )
                }
            }

            // Local backup
            SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(20.dp)) {
                SectionLabel("On This Device")
                Spacer(Modifier.height(5.dp))
                EditorialTitle("Save or load a file", size = 21.sp, lineHeight = 27.sp)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AccentButton(
                        text = "Export backup",
                        onClick = {
                            if (busy != null) return@AccentButton
                            val stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmm"))
                            exportLauncher.launch("steady-backup-$stamp.json")
                        },
                        enabled = busy == null,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryButton(
                        text = "Import backup",
                        onClick = {
                            if (busy != null) return@SecondaryButton
                            importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (showBackupOptions) "Hide options" else "Include API keys / options",
                    modifier = Modifier
                        .clickable { showBackupOptions = !showBackupOptions }
                        .padding(vertical = 4.dp),
                    color = colors.textMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (showBackupOptions) {
                    ApiKeyToggleRow(
                        checked = includeApiKeys,
                        onToggle = {
                            includeApiKeys = !includeApiKeys
                            remoteStore.includeApiKeys = includeApiKeys
                        }
                    )
                }
                Text(
                    text = if (includeApiKeys) {
                        "Provider API keys are included in the backup. Keep the file private and delete old copies you no longer need."
                    } else {
                        "Provider API keys are left out. After restoring on a new phone, re-enter the keys in AI & Models."
                    },
                    color = if (includeApiKeys) colors.accent else colors.textMuted,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }

            // Remote sync
            SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        SectionLabel("GitHub & GitLab")
                        Spacer(Modifier.height(5.dp))
                        EditorialTitle("Remote repository sync", size = 21.sp, lineHeight = 27.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                BodyText(
                    text = "Push the backup JSON into a repository you own, or pull it back on another device. Use a private repository and a fine-grained token limited to that repo. Tokens are stored only in this app on this phone and are never written into the backup file.",
                    size = 13.sp,
                    lineHeight = 20.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Keep this repository private. The token is stored only on this phone.",
                    color = colors.textMuted,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
                Spacer(Modifier.height(12.dp))
                if (remotes.isEmpty() && !showRemoteForm) {
                    SteadyCard(modifier = Modifier.fillMaxWidth(), subtle = true, contentPadding = PaddingValues(14.dp)) {
                        BodyText(
                            text = "No remote repositories yet. Add a GitHub or GitLab repo to push and pull backups.",
                            color = colors.textMuted,
                            size = 13.sp,
                            lineHeight = 19.sp
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }
                remotes.forEach { remote ->
                    RemoteCard(
                        remote = remote,
                        busy = busy != null,
                        onTest = {
                            runRemoteAction("Checking ${remote.host.label} connection...") {
                                client.test(remote)
                            }
                        },
                        onUpload = { uploadRemote(remote) },
                        onDownload = { downloadRemote(remote) },
                        onEdit = {
                            editingRemoteId = remote.id
                            formHost = remote.host
                            formName = remote.name
                            formRepo = remote.repo
                            formBranch = remote.branch
                            formPath = remote.path
                            formToken = remote.token
                            formApiBase = remote.apiBase
                            showRemoteForm = true
                            message = null
                            error = null
                        },
                        onDelete = {
                            remoteStore.deleteRemote(remote.id)
                            remotes = remoteStore.remotes()
                            if (editingRemoteId == remote.id) closeRemoteForm()
                            onToast("Remote removed")
                        }
                    )
                    Spacer(Modifier.height(10.dp))
                }
                if (showRemoteForm) {
                    RemoteEditorCard(
                        editing = editingRemoteId != null,
                        host = formHost,
                        onHostChange = { formHost = it },
                        name = formName,
                        onNameChange = { formName = it },
                        repo = formRepo,
                        onRepoChange = { formRepo = it },
                        branch = formBranch,
                        onBranchChange = { formBranch = it },
                        path = formPath,
                        onPathChange = { formPath = it },
                        token = formToken,
                        onTokenChange = { formToken = it },
                        apiBase = formApiBase,
                        onApiBaseChange = { formApiBase = it },
                        onCancel = { closeRemoteForm() },
                        onSave = {
                            val repo = formRepo.trim()
                            val token = formToken.trim()
                            val path = formPath.trim().ifBlank { "steady-backup/backup.json" }
                            if (repo.isBlank() || token.isBlank()) {
                                onToast("Add a repository and a token")
                                return@RemoteEditorCard
                            }
                            val existing = remotes.firstOrNull { it.id == editingRemoteId }
                            remoteStore.saveRemote(
                                BackupRemote(
                                    id = existing?.id ?: "remote-${System.currentTimeMillis()}",
                                    host = formHost,
                                    name = formName.trim().ifBlank { repo },
                                    repo = repo,
                                    branch = formBranch.trim(),
                                    path = path,
                                    token = token,
                                    apiBase = formApiBase.trim(),
                                    lastBackupAt = existing?.lastBackupAt ?: 0L
                                )
                            )
                            remotes = remoteStore.remotes()
                            closeRemoteForm()
                            onToast("Remote saved")
                        }
                    )
                    Spacer(Modifier.height(10.dp))
                }
                if (!showRemoteForm) {
                    SecondaryButton(
                        text = "Add repository",
                        onClick = {
                            closeRemoteForm()
                            showRemoteForm = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    pendingImport?.let { pending ->
        ImportConfirmDialog(
            pending = pending,
            busy = busy != null,
            onDismiss = { if (busy == null) pendingImport = null },
            onMerge = { applyImport(pending, replace = false) },
            onReplace = { applyImport(pending, replace = true) }
        )
    }
}

@Composable
private fun ApiKeyToggleRow(
    checked: Boolean,
    onToggle: () -> Unit
) {
    val colors = LocalSteadyColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() },
        shape = RoundedCornerShape(12.dp),
        color = if (checked) colors.accentSoft else colors.bgSubtle,
        contentColor = colors.textPrimary,
        border = BorderStroke(1.dp, if (checked) colors.accent.copy(alpha = 0.55f) else colors.borderMuted)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Include provider API keys",
                    color = colors.textPrimary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (checked) "On: the backup file will contain your keys" else "Off: keys stay on this phone",
                    color = if (checked) colors.accent else colors.textMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = if (checked) "ON" else "OFF",
                color = if (checked) colors.accent else colors.textMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
private fun RemoteCard(
    remote: BackupRemote,
    busy: Boolean,
    onTest: () -> Unit,
    onUpload: () -> Unit,
    onDownload: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = LocalSteadyColors.current
    SteadyCard(modifier = Modifier.fillMaxWidth(), subtle = true, contentPadding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = colors.accentSoft
            ) {
                Text(
                    text = remote.host.label,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    color = colors.accent,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = remote.name,
                modifier = Modifier.weight(1f),
                color = colors.textPrimary,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${remote.repo} · ${remote.path}",
            color = colors.textSecondary,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
        Text(
            text = buildString {
                append("Branch: ").append(remote.branch.ifBlank { "default" })
                if (remote.lastBackupAt > 0L) {
                    append(" · Last push: ").append(formatShortDate(remote.lastBackupAt))
                }
                if (remote.apiBase.isNotBlank()) append(" · ").append(remote.apiBase)
            },
            color = colors.textMuted,
            fontSize = 11.sp,
            lineHeight = 16.sp
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SecondaryButton(
                text = "Test",
                onClick = onTest,
                enabled = !busy,
                modifier = Modifier.weight(1f),
                minHeight = 38.dp
            )
            AccentButton(
                text = "Push",
                onClick = onUpload,
                enabled = !busy,
                modifier = Modifier.weight(1f),
                minHeight = 38.dp
            )
            SecondaryButton(
                text = "Pull",
                onClick = onDownload,
                enabled = !busy,
                modifier = Modifier.weight(1f),
                minHeight = 38.dp
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SecondaryButton(
                text = "Edit",
                onClick = onEdit,
                enabled = !busy,
                modifier = Modifier.weight(1f),
                minHeight = 38.dp
            )
            SecondaryButton(
                text = "Delete",
                onClick = onDelete,
                enabled = !busy,
                modifier = Modifier.weight(1f),
                minHeight = 38.dp
            )
        }
    }
}

@Composable
private fun RemoteEditorCard(
    editing: Boolean,
    host: BackupHost,
    onHostChange: (BackupHost) -> Unit,
    name: String,
    onNameChange: (String) -> Unit,
    repo: String,
    onRepoChange: (String) -> Unit,
    branch: String,
    onBranchChange: (String) -> Unit,
    path: String,
    onPathChange: (String) -> Unit,
    token: String,
    onTokenChange: (String) -> Unit,
    apiBase: String,
    onApiBaseChange: (String) -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit
) {
    val colors = LocalSteadyColors.current
    SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
        SectionLabel(if (editing) "Edit repository" else "New repository")
        Spacer(Modifier.height(8.dp))
        CoachFieldLabel("Host")
        Spacer(Modifier.height(4.dp))
        ChoiceChips(
            options = BackupHost.values().map { it.name to it.label },
            selected = host.name,
            onSelect = { value -> onHostChange(BackupHost.valueOf(value)) }
        )
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            SteadyTextField(
                value = name,
                onValueChange = onNameChange,
                placeholder = "Label (optional), e.g. Phone backup repo",
                modifier = Modifier.fillMaxWidth()
            )
            SteadyTextField(
                value = repo,
                onValueChange = onRepoChange,
                placeholder = "Repository: ${host.repoHint}",
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                SteadyTextField(
                    value = branch,
                    onValueChange = onBranchChange,
                    placeholder = "Branch (optional)",
                    modifier = Modifier.weight(1f)
                )
                SteadyTextField(
                    value = path,
                    onValueChange = onPathChange,
                    placeholder = "File path",
                    modifier = Modifier.weight(1.3f)
                )
            }
            SteadyTextField(
                value = token,
                onValueChange = onTokenChange,
                placeholder = "Personal access token",
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation()
            )
            Text(
                text = host.tokenHint + ". Stored only on this phone.",
                color = colors.textMuted,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
            SteadyTextField(
                value = apiBase,
                onValueChange = onApiBaseChange,
                placeholder = if (host == BackupHost.GITHUB) {
                    "API base URL (optional, for GitHub Enterprise)"
                } else {
                    "API base URL (optional, for self-hosted GitLab)"
                },
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AccentButton(
                    text = if (editing) "Update repository" else "Save repository",
                    onClick = onSave,
                    enabled = repo.isNotBlank() && token.isNotBlank(),
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = "Cancel",
                    onClick = onCancel
                )
            }
        }
    }
}

@Composable
private fun ImportConfirmDialog(
    pending: PendingImport,
    busy: Boolean,
    onDismiss: () -> Unit,
    onMerge: () -> Unit,
    onReplace: () -> Unit
) {
    val colors = LocalSteadyColors.current
    val preview = pending.preview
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
                shape = RoundedCornerShape(18.dp),
                color = colors.bgElevated,
                contentColor = colors.textPrimary,
                border = BorderStroke(1.dp, colors.borderMuted)
            ) {
                Column(
                    modifier = Modifier
                        .heightIn(max = 640.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionLabel("Restore Backup")
                    EditorialTitle("Review this backup", size = 22.sp, lineHeight = 28.sp)
                    BodyText(
                        text = "Source: ${pending.source}" +
                            (if (preview.exportedAt.isNotBlank()) " · exported ${preview.exportedAt.take(16).replace('T', ' ')}" else "") +
                            (if (preview.appVersion.isNotBlank()) " · v${preview.appVersion}" else ""),
                        color = colors.textSecondary,
                        size = 12.sp,
                        lineHeight = 17.sp
                    )
                    SteadyCard(modifier = Modifier.fillMaxWidth(), subtle = true, contentPadding = PaddingValues(14.dp)) {
                        BodyText(
                            text = "${preview.conversations} chats\n${preview.messages} messages\n${preview.memories} memories\n${preview.insights} saved items\n${preview.therapists} therapists\n${preview.toolbox} toolbox items",
                            color = colors.textPrimary,
                            size = 13.sp,
                            lineHeight = 21.sp
                        )
                    }
                    BodyText(
                        text = if (preview.includesApiKeys) {
                            "This backup includes provider API keys. They will replace or be added to your provider list."
                        } else {
                            "This backup has no provider API keys. Existing keys on this phone are kept where provider IDs match."
                        },
                        color = colors.textSecondary,
                        size = 12.sp,
                        lineHeight = 18.sp
                    )
                    BodyText(
                        text = "Merge keeps what is already on this phone and adds items that are not already present. Replace clears chats, memories, saved items, therapists and toolbox items first, then restores the backup.",
                        color = colors.textMuted,
                        size = 12.sp,
                        lineHeight = 18.sp
                    )
                    BodyText(
                        text = "There is no undo after replacing. Export a backup first if you are unsure.",
                        color = colors.accent,
                        size = 11.sp,
                        lineHeight = 16.sp
                    )
                    Spacer(Modifier.height(2.dp))
                    AccentButton(
                        text = if (busy) "Restoring..." else "Merge into current data",
                        onClick = onMerge,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    )
                    SecondaryButton(
                        text = "Replace everything",
                        onClick = onReplace,
                        modifier = Modifier.fillMaxWidth()
                    )
                    SecondaryButton(
                        text = "Cancel",
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
