package com.steadyinthestorm.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.steadyinthestorm.app.ai.AiGateway
import com.steadyinthestorm.app.ai.AiProvider
import com.steadyinthestorm.app.ai.AiSettingsStore
import com.steadyinthestorm.app.ai.LocalModels
import com.steadyinthestorm.app.ai.ProviderPreset
import com.steadyinthestorm.app.ai.ProviderType
import com.steadyinthestorm.app.ai.providerPresets
import com.steadyinthestorm.app.i18n.AppLanguage
import com.steadyinthestorm.app.ui.AccentButton
import com.steadyinthestorm.app.ui.BodyText
import com.steadyinthestorm.app.ui.EditorialTitle
import com.steadyinthestorm.app.ui.InfoBox
import com.steadyinthestorm.app.ui.LocalSteadyColors
import com.steadyinthestorm.app.ui.SecondaryButton
import com.steadyinthestorm.app.ui.SectionLabel
import com.steadyinthestorm.app.ui.SteadyCard
import com.steadyinthestorm.app.ui.SteadyTextField
import kotlinx.coroutines.launch

@Composable
fun AiSettingsScreen(
    aiEnabled: Boolean,
    onAiEnabledChange: (Boolean) -> Unit,
    providers: List<AiProvider>,
    activeProviderId: String,
    activeLocalModelId: String,
    localModelsVersion: Int,
    fetchingIds: Set<String>,
    fetchErrors: Map<String, String>,
    onSaveProvider: (AiProvider) -> Unit,
    onDeleteProvider: (String) -> Unit,
    onUseProvider: (String) -> Unit,
    onFetchModels: (String) -> Unit,
    onSelectModel: (String, String) -> Unit,
    onUseLocalModel: (String) -> Unit,
    onLocalModelsChanged: () -> Unit,
    aiStatusTitle: String,
    aiStatusDetail: String,
    memoryInPrompt: Boolean,
    onMemoryInPromptChange: (Boolean) -> Unit,
    autoMemory: Boolean,
    onAutoMemoryChange: (Boolean) -> Unit,
    autoToolbox: Boolean,
    onAutoToolboxChange: (Boolean) -> Unit,
    outputLanguage: String,
    onOutputLanguageChange: (String) -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSteadyColors.current
    val context = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val gateway = remember { AiGateway(context) }
    val prefs = remember { AiSettingsStore(context) }
    val localModels = remember(localModelsVersion) { LocalModels.catalog(prefs.customLocalModels()) }

    var showEditor by remember { mutableStateOf(false) }
    var editingProvider by remember { mutableStateOf<AiProvider?>(null) }
    var pickerId by remember { mutableStateOf<String?>(null) }
    var deleteTarget by remember { mutableStateOf<AiProvider?>(null) }
    var testingId by remember { mutableStateOf<String?>(null) }
    var testResults by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    fun runTest(id: String) {
        if (testingId != null || id.isBlank()) return
        val provider = providers.firstOrNull { it.id == id } ?: if (id == "local") {
            AiProvider(
                id = "local",
                name = "On-device model",
                type = ProviderType.LOCAL,
                selectedModel = activeLocalModelId
            )
        } else {
            null
        } ?: return
        testingId = id
        testResults = testResults - id
        scope.launch {
            val result = runCatching { gateway.test(provider, localModels) }
            testingId = null
            result.onSuccess { reply ->
                val summary = reply.trim().take(90).ifBlank { "Model answered." }
                testResults = testResults + (id to "Connection OK: $summary")
                onToast("Connection OK")
            }.onFailure { error ->
                testResults = testResults + (id to "Test failed: ${error.message ?: "unknown error"}")
                onToast("Connection test failed")
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 1080.dp)
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ---------- AI mode ----------
            SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        SectionLabel("AI Mode")
                        Spacer(Modifier.height(5.dp))
                        EditorialTitle("Use AI features", size = 25.sp, lineHeight = 31.sp)
                        Spacer(Modifier.height(7.dp))
                        BodyText(
                            text = "Off keeps every non-AI tool working offline. On lets Steady send the text you enter, and the memories you allow, to the provider you choose. On-device models run only on this phone.",
                            size = 13.sp,
                            lineHeight = 20.sp
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Switch(
                        checked = aiEnabled,
                        onCheckedChange = onAiEnabledChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.onAccent,
                            checkedTrackColor = colors.accent,
                            checkedBorderColor = colors.accent,
                            uncheckedThumbColor = colors.textMuted,
                            uncheckedTrackColor = colors.bgPrimary,
                            uncheckedBorderColor = colors.border
                        )
                    )
                }
                Spacer(Modifier.height(14.dp))
                InfoBox(label = "Current setup", text = "$aiStatusTitle\n$aiStatusDetail")
                if (activeProviderId.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    SecondaryButton(
                        text = if (testingId == activeProviderId) "Testing active setup..." else "Test active setup",
                        onClick = { runTest(activeProviderId) },
                        minHeight = 40.dp
                    )
                    testResults[activeProviderId]?.let { result ->
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = result,
                            color = if (result.startsWith("Connection OK")) colors.accent else colors.textSecondary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // ---------- Providers ----------
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    EditorialTitle("AI Providers", size = 21.sp, lineHeight = 27.sp)
                    Text(
                        text = "Use your own key. Models are fetched automatically after you save.",
                        color = colors.textMuted,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
                Spacer(Modifier.width(10.dp))
                SecondaryButton(
                    text = "Add provider",
                    onClick = {
                        editingProvider = null
                        showEditor = true
                    },
                    minHeight = 42.dp
                )
            }

            if (providers.isEmpty()) {
                SteadyCard(modifier = Modifier.fillMaxWidth(), subtle = true, contentPadding = PaddingValues(20.dp)) {
                    Text(
                        text = "No cloud providers yet. Add OpenAI, OpenRouter, Groq, Anthropic, Google Gemini, a local Ollama or LM Studio server, or any OpenAI-compatible endpoint. You can also skip providers and use an on-device model below.",
                        color = colors.textSecondary,
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )
                }
            } else {
                providers.forEach { provider ->
                    ProviderCard(
                        provider = provider,
                        active = provider.id == activeProviderId,
                        fetching = provider.id in fetchingIds,
                        fetchError = fetchErrors[provider.id],
                        testing = testingId == provider.id,
                        testResult = testResults[provider.id],
                        onUse = { onUseProvider(provider.id) },
                        onModels = { pickerId = provider.id },
                        onTest = { runTest(provider.id) },
                        onEdit = {
                            editingProvider = provider
                            showEditor = true
                        },
                        onDelete = { deleteTarget = provider }
                    )
                }
            }

            // ---------- On-device models ----------
            LocalModelsSection(
                activeLocalModelId = activeLocalModelId,
                localActive = activeProviderId == "local",
                localModelsVersion = localModelsVersion,
                onUseLocalModel = onUseLocalModel,
                onLocalModelsChanged = onLocalModelsChanged,
                onToast = onToast,
                modifier = Modifier.fillMaxWidth()
            )

            // ---------- Behaviour and privacy ----------
            SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(22.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionLabel("AI Behaviour")
                    EditorialTitle("Language, memory and privacy", size = 21.sp, lineHeight = 27.sp)

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CoachFieldLabel("Language for AI replies")
                        ChoiceChips(
                            options = AppLanguage.all.map { it.code to it.nativeName },
                            selected = outputLanguage,
                            onSelect = onOutputLanguageChange
                        )
                    }

                    AiToggleRow(
                        title = "Use memory in AI prompts",
                        description = "Adds saved memories to the system prompt. Turn off for context-free answers.",
                        checked = memoryInPrompt,
                        onCheckedChange = onMemoryInPromptChange
                    )
                    AiToggleRow(
                        title = "Let AI suggest new memories",
                        description = "Cloud chats and all debriefs can save one durable fact. Cloud chats send a small extra request; on-device chats do not.",
                        checked = autoMemory,
                        onCheckedChange = onAutoMemoryChange
                    )
                    AiToggleRow(
                        title = "Grow the toolbox from chats",
                        description = "After a cloud chat reply, quietly add one reusable reply, suggestion or upcoming-situation plan when something durable shows up.",
                        checked = autoToolbox,
                        onCheckedChange = onAutoToolboxChange
                    )

                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Privacy: in AI mode, the messages you type, your recent chat turns and the memories shown are sent to the provider you select. API keys are stored in this app's private storage on this phone. When AI mode is off, or when you use an on-device model, no text leaves the phone. No AI response is guaranteed to be correct.",
                        color = colors.textMuted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            Text(
                text = "Cloud calls need internet access. Local servers such as Ollama on your Wi-Fi use plain HTTP inside your network. The app has no analytics and no account.",
                modifier = Modifier.fillMaxWidth(),
                color = colors.textMuted,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }
    }

    if (showEditor) {
        ProviderEditorDialog(
            initial = editingProvider,
            onDismiss = { showEditor = false },
            onSave = { provider ->
                showEditor = false
                onSaveProvider(provider)
            }
        )
    }

    val pickerProvider = pickerId?.let { id -> providers.firstOrNull { it.id == id } }
    if (pickerProvider != null) {
        ModelPickerDialog(
            provider = pickerProvider,
            fetching = pickerProvider.id in fetchingIds,
            error = fetchErrors[pickerProvider.id],
            onRefresh = { onFetchModels(pickerProvider.id) },
            onSelect = { model ->
                onSelectModel(pickerProvider.id, model)
                pickerId = null
            },
            onDismiss = { pickerId = null }
        )
    }

    deleteTarget?.let { provider ->
        DeleteProviderDialog(
            provider = provider,
            onDismiss = { deleteTarget = null },
            onConfirm = {
                deleteTarget = null
                onDeleteProvider(provider.id)
                onToast("Provider removed")
            }
        )
    }
}

@Composable
private fun AiToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = LocalSteadyColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = colors.textPrimary, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(2.dp))
            Text(text = description, color = colors.textMuted, fontSize = 12.sp, lineHeight = 18.sp)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onAccent,
                checkedTrackColor = colors.accent,
                checkedBorderColor = colors.accent,
                uncheckedThumbColor = colors.textMuted,
                uncheckedTrackColor = colors.bgPrimary,
                uncheckedBorderColor = colors.border
            )
        )
    }
}

@Composable
private fun ProviderCard(
    provider: AiProvider,
    active: Boolean,
    fetching: Boolean,
    fetchError: String?,
    testing: Boolean,
    testResult: String?,
    onUse: () -> Unit,
    onModels: () -> Unit,
    onTest: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = LocalSteadyColors.current
    SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = provider.name,
                        modifier = Modifier.weight(1f, fill = false),
                        color = colors.textPrimary,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (active) {
                        Spacer(Modifier.width(8.dp))
                        ProviderBadge("ACTIVE", accent = true)
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = provider.type.label,
                    color = colors.textMuted,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }
            Text(
                text = "Edit",
                modifier = Modifier
                    .clickable { onEdit() }
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                color = colors.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = provider.baseUrl,
            color = colors.textMuted,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(10.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = colors.bgSubtle,
            contentColor = colors.textPrimary,
            border = BorderStroke(1.dp, colors.borderMuted)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text(
                    text = "MODEL",
                    color = colors.textMuted,
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = provider.selectedModel.ifBlank { "No model selected yet" },
                    color = if (provider.selectedModel.isBlank()) colors.accent else colors.textPrimary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        when {
            fetching -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        color = colors.accent,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Fetching models from the provider...",
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
            !fetchError.isNullOrBlank() -> {
                Text(
                    text = "Model fetch failed: $fetchError",
                    color = colors.accent,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
            provider.models.isNotEmpty() -> {
                Text(
                    text = "${provider.models.size} models found. Tap Models to choose or refresh.",
                    color = colors.textMuted,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }
            else -> {
                Text(
                    text = "No model list yet. Tap Models to fetch, or enter a model ID manually.",
                    color = colors.textMuted,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }
        }
        testResult?.let { result ->
            Spacer(Modifier.height(5.dp))
            Text(
                text = result,
                color = if (result.startsWith("Connection OK")) colors.accent else colors.textSecondary,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Spacer(Modifier.height(11.dp))

        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val narrow = maxWidth < 500.dp
            if (narrow) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AccentButton(
                            text = if (active) "In use" else "Use",
                            onClick = onUse,
                            enabled = !active,
                            modifier = Modifier.weight(1f),
                            minHeight = 40.dp
                        )
                        SecondaryButton(
                            text = "Models",
                            onClick = onModels,
                            modifier = Modifier.weight(1f),
                            minHeight = 40.dp
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SecondaryButton(
                            text = if (testing) "Testing..." else "Test",
                            onClick = { if (!testing) onTest() },
                            modifier = Modifier.weight(1f),
                            minHeight = 40.dp
                        )
                        SecondaryButton(
                            text = "Delete",
                            onClick = onDelete,
                            modifier = Modifier.weight(1f),
                            contentColor = colors.accent,
                            minHeight = 40.dp
                        )
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AccentButton(
                        text = if (active) "In use" else "Use",
                        onClick = onUse,
                        enabled = !active,
                        modifier = Modifier.weight(1f),
                        minHeight = 40.dp
                    )
                    SecondaryButton(
                        text = "Models",
                        onClick = onModels,
                        modifier = Modifier.weight(1f),
                        minHeight = 40.dp
                    )
                    SecondaryButton(
                        text = if (testing) "Testing..." else "Test",
                        onClick = { if (!testing) onTest() },
                        modifier = Modifier.weight(1f),
                        minHeight = 40.dp
                    )
                    SecondaryButton(
                        text = "Delete",
                        onClick = onDelete,
                        modifier = Modifier.weight(1f),
                        contentColor = colors.accent,
                        minHeight = 40.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun ProviderBadge(text: String, accent: Boolean) {
    val colors = LocalSteadyColors.current
    Surface(
        shape = RoundedCornerShape(50),
        color = if (accent) colors.accentSoft else colors.bgSubtle,
        border = BorderStroke(1.dp, if (accent) colors.accent.copy(alpha = 0.45f) else colors.borderMuted)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            color = if (accent) colors.accent else colors.textMuted,
            fontSize = 9.sp,
            lineHeight = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )
    }
}

private fun defaultBaseFor(type: ProviderType): String = when (type) {
    ProviderType.OPENAI -> "https://api.openai.com/v1"
    ProviderType.ANTHROPIC -> "https://api.anthropic.com/v1"
    ProviderType.GEMINI -> "https://generativelanguage.googleapis.com/v1beta"
    ProviderType.OLLAMA -> "http://localhost:11434"
    ProviderType.LOCAL -> ""
}

@Composable
private fun ProviderEditorDialog(
    initial: AiProvider?,
    onDismiss: () -> Unit,
    onSave: (AiProvider) -> Unit
) {
    val colors = LocalSteadyColors.current
    val types = ProviderType.entries.filter { it != ProviderType.LOCAL }
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var type by remember { mutableStateOf(initial?.type ?: ProviderType.OPENAI) }
    var baseUrl by remember { mutableStateOf(initial?.baseUrl ?: defaultBaseFor(ProviderType.OPENAI)) }
    var apiKey by remember { mutableStateOf(initial?.apiKey ?: "") }
    var showKey by remember { mutableStateOf(false) }
    var presetName by remember { mutableStateOf("") }
    var showPresetPicker by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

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
                    .widthIn(max = 540.dp),
                shape = RoundedCornerShape(16.dp),
                color = colors.bgElevated,
                contentColor = colors.textPrimary,
                border = BorderStroke(1.dp, colors.borderMuted)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EditorialTitle(
                            text = if (initial == null) "Add AI Provider" else "Edit Provider",
                            modifier = Modifier.weight(1f),
                            size = 21.sp,
                            lineHeight = 27.sp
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

                    if (initial == null) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            CoachFieldLabel("Start from a preset (optional)")
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showPresetPicker = true },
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
                                        text = presetName.ifBlank { "Choose a preset" },
                                        modifier = Modifier.weight(1f),
                                        color = if (presetName.isBlank()) colors.textMuted else colors.textPrimary,
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp,
                                        translate = presetName.isBlank()
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Outlined.ExpandMore,
                                        contentDescription = "Open list",
                                        tint = colors.textMuted
                                    )
                                }
                            }
                            val presetNote = providerPresets.firstOrNull { it.name == presetName }?.note
                            if (presetNote != null) {
                                Text(
                                    text = presetNote,
                                    translate = false,
                                    color = colors.textMuted,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CoachFieldLabel("Provider name")
                        SteadyTextField(
                            value = name,
                            onValueChange = { name = it },
                            placeholder = "e.g. OpenAI, OpenRouter, My server",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CoachFieldLabel("API type")
                        CoachSelectField(
                            selected = type.label,
                            options = types.map { it.label },
                            onSelect = { label ->
                                val next = types.firstOrNull { it.label == label } ?: return@CoachSelectField
                                type = next
                                val knownDefaults = providerPresets.map { it.baseUrl } + defaultBaseFor(next)
                                if (baseUrl.isBlank() || baseUrl in knownDefaults) {
                                    baseUrl = defaultBaseFor(next)
                                }
                            }
                        )
                        Text(
                            text = type.hint,
                            color = colors.textMuted,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CoachFieldLabel("Base URL")
                        SteadyTextField(
                            value = baseUrl,
                            onValueChange = { baseUrl = it },
                            placeholder = "https://api.example.com/v1",
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
                        )
                        Text(
                            text = if (type == ProviderType.OLLAMA) {
                                "On a phone, replace localhost with your computer's Wi-Fi IP, for example http://192.168.1.20:11434."
                            } else {
                                "Include the API path, usually /v1. The app adds /v1 only when no path is present."
                            },
                            color = colors.textMuted,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CoachFieldLabel(if (type == ProviderType.OLLAMA) "API key (optional)" else "API key")
                        SteadyTextField(
                            value = apiKey,
                            onValueChange = { apiKey = it },
                            placeholder = "Paste your key",
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            trailingIcon = {
                                Text(
                                    text = if (showKey) "Hide" else "Show",
                                    modifier = Modifier
                                        .clickable { showKey = !showKey }
                                        .padding(8.dp),
                                    color = colors.accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        )
                    }

                    error?.let { message ->
                        Text(text = message, color = colors.accent, fontSize = 12.sp, lineHeight = 18.sp)
                    }

                    Text(
                        text = "After you save, the app fetches the model list from this provider. If fetching fails, open Models and type a model ID manually. Keys are stored in app-private storage on this phone.",
                        color = colors.textMuted,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )

                    Spacer(Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SecondaryButton(
                            text = "Cancel",
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        )
                        AccentButton(
                            text = "Save Provider",
                            onClick = {
                                if (name.isBlank()) {
                                    error = "Add a name for this provider."
                                } else if (baseUrl.isBlank()) {
                                    error = "Add a base URL for this provider."
                                } else {
                                    val trimmedUrl = baseUrl.trim()
                                    if (!trimmedUrl.startsWith("http://") && !trimmedUrl.startsWith("https://")) {
                                        error = "The base URL must start with http:// or https://."
                                    } else {
                                        onSave(
                                            AiProvider(
                                                id = initial?.id ?: "prv-${System.currentTimeMillis()}",
                                                name = name.trim(),
                                                type = type,
                                                baseUrl = trimmedUrl.trimEnd('/'),
                                                apiKey = apiKey.trim(),
                                                models = initial?.models ?: emptyList(),
                                                selectedModel = initial?.selectedModel ?: "",
                                                createdAt = initial?.createdAt ?: System.currentTimeMillis()
                                            )
                                        )
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    if (showPresetPicker) {
        PresetPickerDialog(
            selectedName = presetName,
            onSelect = { preset ->
                presetName = preset.name
                name = preset.name
                type = preset.type
                baseUrl = preset.baseUrl
                error = null
                showPresetPicker = false
            },
            onDismiss = { showPresetPicker = false }
        )
    }
}

@Composable
private fun PresetPickerDialog(
    selectedName: String,
    onSelect: (ProviderPreset) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSteadyColors.current
    var query by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf<ProviderType?>(null) }
    val types = remember { ProviderType.entries.filter { it != ProviderType.LOCAL } }
    val trimmed = query.trim()
    val filtered = remember(trimmed, typeFilter) {
        providerPresets.filter { preset ->
            val matchesType = typeFilter == null || preset.type == typeFilter
            val matchesQuery = trimmed.isBlank() ||
                preset.name.contains(trimmed, ignoreCase = true) ||
                preset.type.label.contains(trimmed, ignoreCase = true) ||
                preset.baseUrl.contains(trimmed, ignoreCase = true) ||
                preset.note.contains(trimmed, ignoreCase = true)
            matchesType && matchesQuery
        }
    }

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
                    .widthIn(max = 560.dp)
                    .heightIn(max = 720.dp),
                shape = RoundedCornerShape(16.dp),
                color = colors.bgElevated,
                contentColor = colors.textPrimary,
                border = BorderStroke(1.dp, colors.borderMuted)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EditorialTitle(
                            text = "Choose a preset",
                            modifier = Modifier.weight(1f),
                            size = 21.sp,
                            lineHeight = 27.sp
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
                    Text(
                        text = "Tap a preset to fill the provider name, API type and base URL.",
                        color = colors.textMuted,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                    SteadyTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = "Search providers, protocols or URLs",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    ChoiceChips(
                        options = listOf("__all__" to "All") + types.map { it.name to it.label },
                        selected = typeFilter?.name ?: "__all__",
                        onSelect = { value ->
                            typeFilter = types.firstOrNull { it.name == value }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (filtered.isEmpty()) {
                        Text(
                            text = "No preset matches your search. Try another name or protocol.",
                            color = colors.textMuted,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(filtered, key = { it.name }) { preset ->
                                val selected = preset.name == selectedName
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelect(preset) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) colors.accentSoft else colors.bgSubtle,
                                    contentColor = colors.textPrimary,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) colors.accent.copy(alpha = 0.55f) else colors.borderMuted
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = preset.name,
                                            translate = false,
                                            color = colors.textPrimary,
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = if (selected) colors.accent.copy(alpha = 0.16f) else colors.bgPrimary,
                                                border = BorderStroke(1.dp, colors.borderMuted)
                                            ) {
                                                Text(
                                                    text = preset.type.label,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                    color = if (selected) colors.accent else colors.textMuted,
                                                    fontSize = 9.sp,
                                                    lineHeight = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Text(
                                                text = preset.baseUrl,
                                                translate = false,
                                                modifier = Modifier.weight(1f),
                                                color = colors.textMuted,
                                                fontSize = 11.sp,
                                                lineHeight = 15.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = preset.note,
                                            translate = false,
                                            color = colors.textMuted,
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModelPickerDialog(
    provider: AiProvider,
    fetching: Boolean,
    error: String?,
    onRefresh: () -> Unit,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSteadyColors.current
    var query by remember { mutableStateOf("") }
    var manual by remember(provider.id) { mutableStateOf(provider.selectedModel) }
    val filtered = provider.models.filter { it.contains(query.trim(), ignoreCase = true) }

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
                    .widthIn(max = 510.dp),
                shape = RoundedCornerShape(16.dp),
                color = colors.bgElevated,
                contentColor = colors.textPrimary,
                border = BorderStroke(1.dp, colors.borderMuted)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EditorialTitle(
                            text = "Choose a Model",
                            modifier = Modifier.weight(1f),
                            size = 21.sp,
                            lineHeight = 27.sp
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
                    Text(
                        text = "${provider.name} · ${provider.type.label}",
                        color = colors.textMuted,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SteadyTextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = "Search ${provider.models.size} models",
                            modifier = Modifier.weight(1f)
                        )
                        SecondaryButton(
                            text = if (fetching) "Fetching..." else "Refresh",
                            onClick = { if (!fetching) onRefresh() },
                            minHeight = 48.dp
                        )
                    }

                    if (fetching) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                color = colors.accent,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Asking the provider for its model list...",
                                color = colors.textSecondary,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        }
                    }
                    if (!error.isNullOrBlank()) {
                        Text(
                            text = "Fetch error: $error",
                            color = colors.accent,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }

                    if (provider.models.isEmpty()) {
                        Text(
                            text = "No fetched models to show yet. Tap Refresh, or enter a model ID below.",
                            color = colors.textMuted,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    } else if (filtered.isEmpty()) {
                        Text(
                            text = "No model matches \"${query.trim()}\". Try another search or enter the ID below.",
                            color = colors.textMuted,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            filtered.take(200).forEach { model ->
                                val selected = model == provider.selectedModel
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelect(model) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) colors.accentSoft else colors.bgSubtle,
                                    contentColor = colors.textPrimary,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) colors.accent.copy(alpha = 0.55f) else colors.borderMuted
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = model,
                                            modifier = Modifier.weight(1f),
                                            color = colors.textPrimary,
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                        if (selected) {
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = "Selected",
                                                color = colors.accent,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                            if (filtered.size > 200) {
                                Text(
                                    text = "Showing the first 200 of ${filtered.size} models. Type in the search box to narrow the list.",
                                    color = colors.textMuted,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .padding(top = 2.dp)
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = colors.borderMuted,
                            content = {}
                        )
                    }

                    CoachFieldLabel("Or enter a model ID manually")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SteadyTextField(
                            value = manual,
                            onValueChange = { manual = it },
                            placeholder = "e.g. gpt-4o-mini",
                            modifier = Modifier.weight(1f)
                        )
                        AccentButton(
                            text = "Use",
                            onClick = { onSelect(manual.trim()) },
                            enabled = manual.isNotBlank(),
                            minHeight = 48.dp
                        )
                    }
                    Text(
                        text = "Manual entry works even when the provider does not offer a model list endpoint.",
                        color = colors.textMuted,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun DeleteProviderDialog(
    provider: AiProvider,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val colors = LocalSteadyColors.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 400.dp),
                shape = RoundedCornerShape(16.dp),
                color = colors.bgElevated,
                contentColor = colors.textPrimary,
                border = BorderStroke(1.dp, colors.borderMuted)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    EditorialTitle("Remove AI Provider?", size = 21.sp, lineHeight = 27.sp)
                    BodyText(
                        text = "This removes ${provider.name}, its API key and its model list from this phone. Chats, memories and saved guidance are kept.",
                        size = 14.sp,
                        lineHeight = 21.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SecondaryButton(text = "Cancel", onClick = onDismiss, modifier = Modifier.weight(1f))
                        AccentButton(text = "Remove Provider", onClick = onConfirm, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
