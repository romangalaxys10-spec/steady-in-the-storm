package com.steadyinthestorm.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import com.steadyinthestorm.app.ui.LText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.steadyinthestorm.app.ai.AiExecutor
import com.steadyinthestorm.app.ai.AiGateway
import com.steadyinthestorm.app.ai.AiProvider
import com.steadyinthestorm.app.ai.AiSettingsStore
import com.steadyinthestorm.app.ai.AppDatabase
import com.steadyinthestorm.app.ai.LocalModels
import com.steadyinthestorm.app.ai.ProviderType
import com.steadyinthestorm.app.ai.Therapist
import com.steadyinthestorm.app.ai.CallContextInput
import com.steadyinthestorm.app.ai.TherapistCallContext
import com.steadyinthestorm.app.ai.buildMemoryContext
import com.steadyinthestorm.app.ai.guessModel
import com.steadyinthestorm.app.data.Audit
import com.steadyinthestorm.app.data.Morning
import com.steadyinthestorm.app.data.Script
import com.steadyinthestorm.app.data.Store
import com.steadyinthestorm.app.data.todayKey
import com.steadyinthestorm.app.i18n.AppLanguage
import com.steadyinthestorm.app.i18n.AppStrings
import com.steadyinthestorm.app.ui.screens.AiSettingsScreen
import com.steadyinthestorm.app.ui.screens.BackupScreen
import com.steadyinthestorm.app.ui.screens.COACH_CHAT
import com.steadyinthestorm.app.ui.screens.CoachScreen
import com.steadyinthestorm.app.ui.screens.DailyLoopScreen
import com.steadyinthestorm.app.ui.screens.GuideScreen
import com.steadyinthestorm.app.ui.screens.MORE_AI
import com.steadyinthestorm.app.ui.screens.MORE_BACKUP
import com.steadyinthestorm.app.ui.screens.MORE_HOME
import com.steadyinthestorm.app.ui.screens.MORE_MEMORY
import com.steadyinthestorm.app.ui.screens.MORE_REFS
import com.steadyinthestorm.app.ui.screens.MORE_THERAPISTS
import com.steadyinthestorm.app.ui.screens.MORE_TOOLBOX
import com.steadyinthestorm.app.ui.screens.MemoryScreen
import com.steadyinthestorm.app.ui.screens.OnboardingDecisions
import com.steadyinthestorm.app.ui.screens.OnboardingWizard
import com.steadyinthestorm.app.ui.screens.MoreHubScreen
import com.steadyinthestorm.app.ui.screens.ReferencesScreen
import com.steadyinthestorm.app.ui.screens.SosScreen
import com.steadyinthestorm.app.ui.screens.TherapistScreen
import com.steadyinthestorm.app.ui.screens.TherapistCallOverlay
import com.steadyinthestorm.app.ui.screens.ToolboxPanel
import java.time.Instant
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val DAY_MS = 24 * 60 * 60 * 1000L

private const val TAB_GUIDE = "guide"
private const val TAB_SOS = "sos"
private const val TAB_COACH = "coach"
private const val TAB_LOOP = "loop"
private const val TAB_MEMORY = "memory"
private const val TAB_AI = "ai"
private const val TAB_REFS = "refs"
private const val TAB_THERAPISTS = "therapists"
private const val TAB_TOOLBOX = "toolbox"
private const val TAB_BACKUP = "backup"
private const val TAB_MORE = "more"

private data class NavItem(val id: String, val title: String, val icon: ImageVector)

private val wideTabs = listOf(
    NavItem(TAB_GUIDE, "Field Guide", Icons.Outlined.MenuBook),
    NavItem(TAB_SOS, "Emergency SOS", Icons.Outlined.WarningAmber),
    NavItem(TAB_COACH, "AI Coach", Icons.Outlined.Psychology),
    NavItem(TAB_THERAPISTS, "Therapists", Icons.Outlined.Groups),
    NavItem(TAB_TOOLBOX, "Toolbox", Icons.Outlined.AutoAwesome),
    NavItem(TAB_LOOP, "Daily Loop", Icons.Outlined.FactCheck),
    NavItem(TAB_MEMORY, "Memory", Icons.Outlined.Memory),
    NavItem(TAB_AI, "AI & Models", Icons.Outlined.Tune),
    NavItem(TAB_BACKUP, "Backup", Icons.Outlined.CloudUpload),
    NavItem(TAB_REFS, "References", Icons.Outlined.LibraryBooks)
)

private val phoneTabs = listOf(
    NavItem(TAB_GUIDE, "Guide", Icons.Outlined.MenuBook),
    NavItem(TAB_SOS, "SOS", Icons.Outlined.WarningAmber),
    NavItem(TAB_COACH, "Coach", Icons.Outlined.Psychology),
    NavItem(TAB_LOOP, "Daily", Icons.Outlined.FactCheck),
    NavItem(TAB_MORE, "More", Icons.Outlined.MoreHoriz)
)

@Composable
fun SteadyApp() {
    val context = LocalContext.current.applicationContext
    val store = remember { Store(context) }
    val aiPrefs = remember { AiSettingsStore(context) }
    val db = remember { AppDatabase(context) }
    val gateway = remember { AiGateway(context) }
    val scope = rememberCoroutineScope()

    var theme by remember { mutableStateOf(store.theme) }
    var language by remember { mutableStateOf(AppLanguage.fromCode(store.language).code) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showTherapistCall by remember { mutableStateOf(false) }
    var showOnboarding by remember {
        mutableStateOf(
            OnboardingDecisions.shouldShow(
                done = store.onboardingDone,
                hasSettings = store.hasAnyPriorSettings(),
                hasUserContent = db.hasUserContent()
            )
        )
    }
    var tabId by rememberSaveable { mutableStateOf(TAB_GUIDE) }
    var moreSection by rememberSaveable { mutableStateOf(MORE_HOME) }
    var coachSection by rememberSaveable { mutableStateOf(COACH_CHAT) }
    var draftSituation by rememberSaveable { mutableStateOf("") }

    var freezeEnd by remember { mutableStateOf(store.freezeEnd) }
    var freezeCompleted by remember { mutableStateOf(store.freezeCompleted) }
    var langMode by remember { mutableStateOf(store.langMode) }
    var customScripts by remember { mutableStateOf(store.customScripts()) }
    var mornings by remember { mutableStateOf(store.mornings()) }
    var audits by remember { mutableStateOf(store.audits()) }
    var therapists by remember { mutableStateOf(db.therapists()) }
    var activeTherapistId by remember { mutableStateOf(aiPrefs.activeTherapistId) }
    var roundtableEnabled by remember { mutableStateOf(aiPrefs.roundtableEnabled) }
    var roundtableTherapistIds by remember {
        mutableStateOf(
            aiPrefs.roundtableTherapistIds.split(",").map { it.trim() }.filter { it.isNotBlank() }
        )
    }

    // AI state
    var aiEnabled by remember { mutableStateOf(aiPrefs.aiEnabled) }
    var providers by remember { mutableStateOf(aiPrefs.providers()) }
    var activeProviderId by remember { mutableStateOf(aiPrefs.activeProviderId) }
    var activeLocalModelId by remember { mutableStateOf(aiPrefs.activeLocalModelId) }
    var localModelsVersion by remember { mutableStateOf(0) }
    var memoryInPrompt by remember { mutableStateOf(aiPrefs.memoryInPrompt) }
    var autoMemory by remember { mutableStateOf(aiPrefs.autoMemory) }
    var autoToolbox by remember { mutableStateOf(aiPrefs.autoToolbox) }
    var outputLanguage by remember {
        mutableStateOf(aiPrefs.outputLanguage.takeIf { it in AppLanguage.codes } ?: language)
    }
    var memories by remember { mutableStateOf(db.memories()) }
    var fetchingIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var fetchErrors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    var toast by remember { mutableStateOf<ToastMessage?>(null) }

    val showToast: (String) -> Unit = { message ->
        toast = ToastMessage(id = System.nanoTime(), text = message)
    }
    LaunchedEffect(toast?.id) {
        if (toast != null) {
            delay(2200)
            toast = null
        }
    }

    val selectLanguage: (String) -> Unit = { code ->
        val chosen = AppLanguage.fromCode(code)
        language = chosen.code
        store.language = chosen.code
        outputLanguage = chosen.code
        aiPrefs.outputLanguage = chosen.code
        showLanguageDialog = false
        showToast("Language changed")
    }

    val refreshMemories: () -> Unit = { memories = db.memories() }

    fun fetchModelsFor(providerId: String) {
        val provider = providers.firstOrNull { it.id == providerId } ?: return
        if (providerId in fetchingIds) return
        fetchingIds = fetchingIds + providerId
        fetchErrors = fetchErrors - providerId
        scope.launch {
            try {
                val fetched = gateway.fetchModels(provider).map { it.trim() }.filter { it.isNotBlank() }.distinct().sorted()
                val updated = providers.map { current ->
                    if (current.id != providerId) current else {
                        current.copy(
                            models = fetched,
                            selectedModel = current.selectedModel.ifBlank { guessModel(current.type, fetched) }
                        )
                    }
                }
                providers = updated
                aiPrefs.saveProviders(updated)
                fetchingIds = fetchingIds - providerId
                if (fetched.isEmpty()) {
                    fetchErrors = fetchErrors + (providerId to "The provider returned an empty model list. Enter a model ID manually.")
                }
            } catch (e: Exception) {
                fetchingIds = fetchingIds - providerId
                fetchErrors = fetchErrors + (providerId to (e.message ?: "Could not fetch the model list."))
            }
        }
    }

    val localCatalog = remember(localModelsVersion) { LocalModels.catalog(aiPrefs.customLocalModels()) }
    val activeLocalSpec = localCatalog.firstOrNull { it.id == activeLocalModelId }
    val activeRemote = providers.firstOrNull { it.id == activeProviderId }
    val localStorageReady = activeProviderId == "local" && activeLocalSpec != null && LocalModels.isInstalled(context, activeLocalSpec)

    val aiExecutor: AiExecutor? = when {
        !aiEnabled -> null
        activeProviderId == "local" -> {
            val spec = activeLocalSpec
            if (spec != null && LocalModels.isInstalled(context, spec)) {
                AiExecutor(
                    provider = AiProvider(
                        id = "local",
                        name = "On-device model",
                        type = ProviderType.LOCAL,
                        selectedModel = activeLocalModelId
                    ),
                    providerLabel = "On-device",
                    memoryContext = if (memoryInPrompt) buildMemoryContext(memories, 2600) else "",
                    outputLanguage = outputLanguage,
                    autoMemory = autoMemory,
                    localModels = localCatalog,
                    gateway = gateway,
                    autoToolbox = autoToolbox
                )
            } else {
                null
            }
        }
        activeRemote != null && activeRemote.selectedModel.isNotBlank() -> AiExecutor(
            provider = activeRemote,
            providerLabel = activeRemote.name,
            memoryContext = if (memoryInPrompt) buildMemoryContext(memories, 4000) else "",
            outputLanguage = outputLanguage,
            autoMemory = autoMemory,
            localModels = localCatalog,
            gateway = gateway,
            autoToolbox = autoToolbox
        )
        else -> null
    }

    val aiStatusTitle: String = when {
        aiExecutor != null && aiExecutor.isLocal ->
            "On-device model: ${activeLocalSpec?.name ?: "local model"}"
        aiExecutor != null ->
            "${activeRemote?.name ?: "Cloud provider"} · ${activeRemote?.selectedModel ?: ""}"
        aiEnabled -> "AI is on, but no model is ready"
        else -> "AI mode is off"
    }
    val aiStatusDetail: String = when {
        aiExecutor != null && aiExecutor.isLocal ->
            "Private: runs only on this phone. No API key and no network call. Memory sent with prompts: " +
                (if (memoryInPrompt) "${memories.size} saved" else "off") + "."
        aiExecutor != null ->
            "${activeRemote?.type?.label ?: "Cloud provider"} over the internet. Memory sent with prompts: " +
                (if (memoryInPrompt) "${memories.size} saved" else "off") + "."
        aiEnabled -> when {
            activeProviderId == "local" && activeLocalSpec != null ->
                "The selected on-device model is not downloaded. Open AI & Models to download it or choose a different model."
            providers.isEmpty() && activeLocalSpec == null ->
                "Add a cloud provider or download an on-device model in AI & Models."
            else ->
                "Choose a provider and a model in AI & Models. You can also switch to an on-device model."
        }
        else ->
            "Every non-AI tool works offline. Turn on AI when you want the coach, reply lab, debriefs and AI reviews."
    }

    val openAiSetup: () -> Unit = {
        tabId = TAB_AI
        moreSection = MORE_AI
    }
    val openMemory: () -> Unit = {
        tabId = TAB_MEMORY
        moreSection = MORE_MEMORY
    }
    val openCoachSection: (String) -> Unit = { section ->
        coachSection = section
        tabId = TAB_COACH
    }

    val isLight = theme == "light"
    val toggleTheme: () -> Unit = {
        val next = if (theme == "light") "dark" else "light"
        theme = next
        store.theme = next
    }

    val onLangModeChange: (String) -> Unit = {
        langMode = it
        store.langMode = it
    }
    val onAddScript: (String, String, String) -> Unit = { label, en, ru ->
        val updated = customScripts + Script(
            id = "usr-${System.currentTimeMillis()}",
            label = label,
            en = en,
            ru = ru
        )
        customScripts = updated
        store.saveCustomScripts(updated)
    }
    val onDeleteScript: (String) -> Unit = { id ->
        val updated = customScripts.filterNot { it.id == id }
        customScripts = updated
        store.saveCustomScripts(updated)
        showToast("Custom script removed")
    }
    val onStartFreeze: () -> Unit = {
        val end = System.currentTimeMillis() + DAY_MS
        freezeEnd = end
        freezeCompleted = false
        store.freezeEnd = end
        store.freezeCompleted = false
    }
    val onCancelFreeze: () -> Unit = {
        freezeEnd = 0L
        freezeCompleted = false
        store.freezeEnd = 0L
        store.freezeCompleted = false
    }
    val onFreezeExpired: () -> Unit = {
        freezeEnd = 0L
        freezeCompleted = true
        store.freezeEnd = 0L
        store.freezeCompleted = true
    }
    val onSaveMorning: (String, String) -> Unit = { friction, anchor ->
        val today = todayKey()
        store.saveMorning(
            today,
            Morning(
                friction = friction,
                anchor = anchor,
                completedAt = Instant.now().toString()
            )
        )
        mornings = store.mornings()
    }
    val onSaveAudit: (Boolean, Boolean, Boolean, Boolean, String) -> Unit = { tone, oneshot, freeze, jade, note ->
        val today = todayKey()
        store.saveAudit(
            Audit(
                date = today,
                tone = tone,
                oneshot = oneshot,
                freeze = freeze,
                jade = jade,
                note = note
            )
        )
        audits = store.audits()
    }
    val onClearData: () -> Unit = {
        store.clearPersonalData()
        freezeEnd = 0L
        freezeCompleted = false
        customScripts = emptyList()
        mornings = emptyMap()
        audits = emptyMap()
    }
    val refreshTherapists: () -> Unit = {
        val fresh = db.therapists()
        therapists = fresh
        val ids = fresh.map { it.id }.toSet()
        if (activeTherapistId !in ids) {
            val fallback = fresh.firstOrNull()?.id.orEmpty()
            activeTherapistId = fallback
            aiPrefs.activeTherapistId = fallback
        }
        val cleanedPanel = roundtableTherapistIds.filter { it in ids }
        val normalizedPanel = if (cleanedPanel.size >= 2) cleanedPanel else fresh.take(3).map { it.id }
        if (normalizedPanel != roundtableTherapistIds) {
            roundtableTherapistIds = normalizedPanel
            aiPrefs.roundtableTherapistIds = normalizedPanel.joinToString(",")
        }
    }
    val onSelectTherapist: (String) -> Unit = { id ->
        activeTherapistId = id
        aiPrefs.activeTherapistId = id
    }
    val onRoundtableEnabledChange: (Boolean) -> Unit = { enabled ->
        roundtableEnabled = enabled
        aiPrefs.roundtableEnabled = enabled
    }
    val onRoundtableTherapistIdsChange: (List<String>) -> Unit = { ids ->
        roundtableTherapistIds = ids
        aiPrefs.roundtableTherapistIds = ids.joinToString(",")
    }
    LaunchedEffect(Unit) {
        refreshTherapists()
        if (!store.onboardingDone && (store.hasAnyPriorSettings() || db.hasUserContent())) {
            store.onboardingDone = true
        }
    }
    val onSaveTherapist: (Therapist) -> Unit = { therapist ->
        db.saveTherapist(therapist)
        refreshTherapists()
    }
    val onDeleteTherapist: (String) -> Unit = { id ->
        db.deleteTherapist(id)
        refreshTherapists()
    }
    val onRestoreApplied: () -> Unit = {
        theme = store.theme
        language = AppLanguage.fromCode(store.language).code
        freezeEnd = store.freezeEnd
        freezeCompleted = store.freezeCompleted
        langMode = store.langMode
        customScripts = store.customScripts()
        mornings = store.mornings()
        audits = store.audits()
        aiEnabled = aiPrefs.aiEnabled
        providers = aiPrefs.providers()
        activeProviderId = aiPrefs.activeProviderId
        activeLocalModelId = aiPrefs.activeLocalModelId
        localModelsVersion += 1
        memoryInPrompt = aiPrefs.memoryInPrompt
        autoMemory = aiPrefs.autoMemory
        autoToolbox = aiPrefs.autoToolbox
        outputLanguage = aiPrefs.outputLanguage.takeIf { it in AppLanguage.codes } ?: language
        memories = db.memories()
        therapists = db.therapists()
        activeTherapistId = aiPrefs.activeTherapistId
        roundtableEnabled = aiPrefs.roundtableEnabled
        roundtableTherapistIds = aiPrefs.roundtableTherapistIds
            .split(",").map { it.trim() }.filter { it.isNotBlank() }
        refreshTherapists()
    }

    val appStrings = remember(language) { AppStrings(language) }

    val callContext = remember(showTherapistCall, memories, activeTherapistId, audits, mornings) {
        if (!showTherapistCall) "" else {
            val conversationMessages = db.latestConversationId()?.let { db.messages(it) } ?: emptyList()
            val auditList = audits.toSortedMap().toList().takeLast(3)
            val morningList = mornings.toSortedMap().toList().takeLast(2)
            TherapistCallContext.build(
                CallContextInput(
                    memories = memories,
                    recentMessages = conversationMessages,
                    insights = db.insights(),
                    toolboxTitles = db.toolboxItems().take(8).map { it.title },
                    recentAudits = auditList,
                    recentMornings = morningList,
                    therapist = therapists.firstOrNull { it.id == activeTherapistId },
                    language = language
                )
            )
        }
    }

    SteadyTheme(theme = theme) {
        val colors = LocalSteadyColors.current
        CompositionLocalProvider(
            LocalAppStrings provides appStrings,
            LocalLayoutDirection provides if (appStrings.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
            LocalContentColor provides colors.textPrimary
        ) {

        // Shared section content, reused by the wide sidebar layout and the phone "More" hub.
        val memoryContent: @Composable (Modifier) -> Unit = { m ->
            MemoryScreen(
                memories = memories,
                memoryInPrompt = memoryInPrompt,
                autoMemory = autoMemory,
                onMemoryInPromptChange = {
                    memoryInPrompt = it
                    aiPrefs.memoryInPrompt = it
                },
                onAutoMemoryChange = {
                    autoMemory = it
                    aiPrefs.autoMemory = it
                },
                onAddMemory = { category, content ->
                    db.addMemory(category, content, "Manual")
                    refreshMemories()
                },
                onUpdateMemory = { id, category, content ->
                    val pinned = memories.firstOrNull { it.id == id }?.pinned ?: false
                    db.updateMemory(id, category, content, pinned)
                    refreshMemories()
                },
                onTogglePin = { entry ->
                    db.setMemoryPinned(entry.id, !entry.pinned)
                    refreshMemories()
                },
                onDeleteMemory = { id ->
                    db.deleteMemory(id)
                    refreshMemories()
                },
                onClearMemories = {
                    db.clearMemories()
                    refreshMemories()
                },
                onToast = showToast,
                modifier = m
            )
        }

        val therapistsContent: @Composable (Modifier) -> Unit = { m ->
            TherapistScreen(
                therapists = therapists,
                activeTherapistId = activeTherapistId,
                roundtableEnabled = roundtableEnabled,
                roundtableIds = roundtableTherapistIds,
                onSelectTherapist = onSelectTherapist,
                onRoundtableChange = onRoundtableEnabledChange,
                onRoundtableIdsChange = onRoundtableTherapistIdsChange,
                onSaveTherapist = onSaveTherapist,
                onDeleteTherapist = onDeleteTherapist,
                onToast = showToast,
                modifier = m
            )
        }

        val toolboxContent: @Composable (Modifier) -> Unit = { m ->
            ToolboxPanel(
                ai = aiExecutor,
                db = db,
                onToast = showToast,
                modifier = m
            )
        }

        val backupContent: @Composable (Modifier) -> Unit = { m ->
            BackupScreen(
                db = db,
                store = store,
                aiPrefs = aiPrefs,
                onRestoreApplied = onRestoreApplied,
                onToast = showToast,
                modifier = m
            )
        }

        val aiContent: @Composable (Modifier) -> Unit = { m ->
            AiSettingsScreen(
                aiEnabled = aiEnabled,
                onAiEnabledChange = { enabled ->
                    aiEnabled = enabled
                    aiPrefs.aiEnabled = enabled
                    showToast(if (enabled) "AI mode on" else "AI mode off")
                },
                providers = providers,
                activeProviderId = activeProviderId,
                activeLocalModelId = activeLocalModelId,
                localModelsVersion = localModelsVersion,
                fetchingIds = fetchingIds,
                fetchErrors = fetchErrors,
                onSaveProvider = { provider ->
                    val exists = providers.any { it.id == provider.id }
                    val updated = if (exists) {
                        providers.map { if (it.id == provider.id) provider else it }
                    } else {
                        providers + provider
                    }
                    providers = updated
                    aiPrefs.saveProviders(updated)
                    showToast(if (exists) "Provider updated" else "Provider saved")
                    fetchModelsFor(provider.id)
                },
                onDeleteProvider = { id ->
                    val updated = providers.filterNot { it.id == id }
                    providers = updated
                    aiPrefs.saveProviders(updated)
                    fetchingIds = fetchingIds - id
                    fetchErrors = fetchErrors - id
                    if (activeProviderId == id) {
                        activeProviderId = ""
                        aiPrefs.activeProviderId = ""
                    }
                },
                onUseProvider = { id ->
                    val provider = providers.firstOrNull { it.id == id }
                    if (provider != null) {
                        val chosen = provider.selectedModel.ifBlank { guessModel(provider.type, provider.models) }
                        if (chosen != provider.selectedModel) {
                            val updated = providers.map {
                                if (it.id == id) it.copy(selectedModel = chosen) else it
                            }
                            providers = updated
                            aiPrefs.saveProviders(updated)
                        }
                        activeProviderId = id
                        aiPrefs.activeProviderId = id
                        showToast("Now using ${provider.name}")
                    }
                },
                onFetchModels = { id -> fetchModelsFor(id) },
                onSelectModel = { id, model ->
                    val updated = providers.map {
                        if (it.id == id) it.copy(selectedModel = model) else it
                    }
                    providers = updated
                    aiPrefs.saveProviders(updated)
                    if (model.isBlank()) showToast("Model cleared") else showToast("Model selected")
                },
                onUseLocalModel = { id ->
                    activeLocalModelId = id
                    activeProviderId = "local"
                    aiPrefs.activeLocalModelId = id
                    aiPrefs.activeProviderId = "local"
                    if (!aiEnabled) {
                        aiEnabled = true
                        aiPrefs.aiEnabled = true
                    }
                    val name = localCatalog.firstOrNull { it.id == id }?.name ?: "on-device model"
                    showToast("Now using $name on this phone")
                },
                onLocalModelsChanged = { localModelsVersion += 1 },
                aiStatusTitle = aiStatusTitle,
                aiStatusDetail = aiStatusDetail,
                memoryInPrompt = memoryInPrompt,
                onMemoryInPromptChange = {
                    memoryInPrompt = it
                    aiPrefs.memoryInPrompt = it
                },
                autoMemory = autoMemory,
                onAutoMemoryChange = {
                    autoMemory = it
                    aiPrefs.autoMemory = it
                },
                autoToolbox = autoToolbox,
                onAutoToolboxChange = {
                    autoToolbox = it
                    aiPrefs.autoToolbox = it
                },
                outputLanguage = outputLanguage,
                onOutputLanguageChange = {
                    outputLanguage = it
                    aiPrefs.outputLanguage = it
                },
                onToast = showToast,
                modifier = m
            )
        }

        val refsContent: @Composable (Modifier) -> Unit = { m ->
            ReferencesScreen(modifier = m)
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.bgPrimary)
                .imePadding()
        ) {
            val wide = maxWidth >= 768.dp
            val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            val keyboardOpen = WindowInsets.ime.asPaddingValues().calculateBottomPadding() > 0.dp
            val bottomBarHeight = 65.dp + navBottom

            val resolvedTab: String = when (tabId) {
                TAB_GUIDE, TAB_SOS, TAB_COACH, TAB_LOOP, TAB_MEMORY, TAB_AI, TAB_REFS, TAB_THERAPISTS, TAB_TOOLBOX, TAB_BACKUP, TAB_MORE -> tabId
                else -> TAB_GUIDE
            }
            val effectiveMoreSection: String = when (resolvedTab) {
                TAB_MEMORY, TAB_AI, TAB_REFS, TAB_THERAPISTS, TAB_TOOLBOX, TAB_BACKUP -> resolvedTab
                TAB_MORE -> moreSection
                else -> MORE_HOME
            }
            val wideCurrent: String = when {
                resolvedTab == TAB_MORE -> when (moreSection) {
                    MORE_AI -> TAB_AI
                    MORE_REFS -> TAB_REFS
                    MORE_THERAPISTS -> TAB_THERAPISTS
                    MORE_TOOLBOX -> TAB_TOOLBOX
                    MORE_BACKUP -> TAB_BACKUP
                    else -> TAB_MEMORY
                }
                else -> resolvedTab
            }
            val phoneCurrent: String = when (resolvedTab) {
                TAB_MEMORY, TAB_AI, TAB_REFS, TAB_THERAPISTS, TAB_TOOLBOX, TAB_BACKUP, TAB_MORE -> TAB_MORE
                else -> resolvedTab
            }

            val content: @Composable (Dp) -> Unit = { bottomPadding ->
                val modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = bottomPadding)
                when (resolvedTab) {
                    TAB_GUIDE -> GuideScreen(
                        modifier = modifier,
                        onOpenSos = { tabId = TAB_SOS }
                    )
                    TAB_SOS -> SosScreen(
                        modifier = modifier,
                        freezeEnd = freezeEnd,
                        freezeCompleted = freezeCompleted,
                        langMode = langMode,
                        customScripts = customScripts,
                        ai = aiExecutor,
                        aiEnabled = aiEnabled,
                        onOpenCoachSection = openCoachSection,
                        onOpenAiSetup = openAiSetup,
                        onLangModeChange = onLangModeChange,
                        onAddScript = onAddScript,
                        onDeleteScript = onDeleteScript,
                        onStartFreeze = onStartFreeze,
                        onCancelFreeze = onCancelFreeze,
                        onFreezeExpired = onFreezeExpired,
                        onToast = showToast
                    )
                    TAB_COACH -> CoachScreen(
                        ai = aiExecutor,
                        aiEnabled = aiEnabled,
                        aiStatusTitle = aiStatusTitle,
                        aiStatusDetail = aiStatusDetail,
                        section = coachSection,
                        onSectionChange = { coachSection = it },
                        draftSituation = draftSituation,
                        onDraftSituationChange = { draftSituation = it },
                        db = db,
                        therapists = therapists,
                        activeTherapistId = activeTherapistId,
                        roundtableEnabled = roundtableEnabled,
                        roundtableTherapistIds = roundtableTherapistIds,
                        onSelectTherapist = onSelectTherapist,
                        onOpenTherapistCall = { showTherapistCall = true },
                        onRoundtableEnabledChange = onRoundtableEnabledChange,
                        onRoundtableTherapistIdsChange = onRoundtableTherapistIdsChange,
                        onToolboxChanged = {},
                        memoryCount = memories.size,
                        onMemoriesChanged = refreshMemories,
                        onAddPhrasebookScript = onAddScript,
                        onOpenAiSetup = openAiSetup,
                        onOpenMemory = openMemory,
                        onToast = showToast,
                        modifier = modifier
                    )
                    TAB_LOOP -> DailyLoopScreen(
                        mornings = mornings,
                        audits = audits,
                        memories = memories,
                        ai = aiExecutor,
                        db = db,
                        onOpenAiSetup = openAiSetup,
                        onMemoriesChanged = refreshMemories,
                        onSaveMorning = onSaveMorning,
                        onSaveAudit = onSaveAudit,
                        onClearData = onClearData,
                        onToast = showToast,
                        modifier = modifier
                    )
                    TAB_MEMORY -> memoryContent(modifier)
                    TAB_AI -> aiContent(modifier)
                    TAB_REFS -> refsContent(modifier)
                    TAB_THERAPISTS -> therapistsContent(modifier)
                    TAB_TOOLBOX -> toolboxContent(modifier)
                    TAB_BACKUP -> backupContent(modifier)
                    else -> MoreHubScreen(
                        section = effectiveMoreSection,
                        onSectionChange = { section ->
                            moreSection = section
                            tabId = TAB_MORE
                        },
                        memoryContent = { memoryContent(Modifier.fillMaxSize()) },
                        therapistsContent = { therapistsContent(Modifier.fillMaxSize()) },
                        aiContent = { aiContent(Modifier.fillMaxSize()) },
                        toolboxContent = { toolboxContent(Modifier.fillMaxSize()) },
                        backupContent = { backupContent(Modifier.fillMaxSize()) },
                        refsContent = { refsContent(Modifier.fillMaxSize()) },
                        modifier = modifier
                    )
                }
            }

            if (wide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    Sidebar(
                        current = wideCurrent,
                        onSelect = { id ->
                            if (id == TAB_MEMORY || id == TAB_AI || id == TAB_REFS || id == TAB_THERAPISTS || id == TAB_TOOLBOX || id == TAB_BACKUP) {
                                moreSection = id
                            }
                            tabId = id
                        },
                        isLight = isLight,
                        language = AppLanguage.fromCode(language),
                        onOpenLanguage = { showLanguageDialog = true },
                        onToggleTheme = toggleTheme
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(colors.bgPrimary)
                    ) {
                        content(0.dp)
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    MobileTopBar(
                        isLight = isLight,
                        language = AppLanguage.fromCode(language),
                        onOpenLanguage = { showLanguageDialog = true },
                        onToggleTheme = toggleTheme
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(colors.bgPrimary)
                    ) {
                        content(if (keyboardOpen) 0.dp else bottomBarHeight)
                    }
                }
                if (!keyboardOpen) {
                    MobileBottomBar(
                        modifier = Modifier.align(Alignment.BottomCenter),
                        current = phoneCurrent,
                        onSelect = { id ->
                            if (id == TAB_MORE && resolvedTab == TAB_MORE && moreSection != MORE_HOME) {
                                moreSection = MORE_HOME
                            } else {
                                tabId = id
                            }
                        }
                    )
                }
            }

            if (showLanguageDialog) {
                LanguageDialog(
                    current = language,
                    onDismiss = { showLanguageDialog = false },
                    onSelect = selectLanguage
                )
            }

            if (showTherapistCall) {
                TherapistCallOverlay(
                    ai = aiExecutor,
                    therapist = therapists.firstOrNull { it.id == activeTherapistId },
                    language = language,
                    contextText = callContext,
                    onDismiss = { showTherapistCall = false },
                    onToast = showToast
                )
            }

            if (showOnboarding) {
                OnboardingWizard(
                    initialLanguage = language,
                    onLanguagePreview = { code ->
                        val chosen = AppLanguage.fromCode(code)
                        language = chosen.code
                        store.language = chosen.code
                        outputLanguage = chosen.code
                        aiPrefs.outputLanguage = chosen.code
                    },
                    onFinish = { chosenLanguage, intention ->
                        val chosen = AppLanguage.fromCode(chosenLanguage)
                        language = chosen.code
                        store.language = chosen.code
                        outputLanguage = chosen.code
                        aiPrefs.outputLanguage = chosen.code
                        store.onboardingIntention = intention
                        store.onboardingDone = true
                        tabId = OnboardingDecisions.startTab(intention)
                        coachSection = OnboardingDecisions.startCoachSection(intention)
                        showOnboarding = false
                        showToast("Welcome to Steady in the Storm")
                    }
                )
            }

            toast?.let { message ->
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = if (wide) 28.dp else if (keyboardOpen) 16.dp else bottomBarHeight + 8.dp)
                        .padding(horizontal = 24.dp)
                        .width(360.dp),
                    shape = RoundedCornerShape(50),
                    color = colors.accent,
                    contentColor = colors.onAccent,
                    shadowElevation = 10.dp
                ) {
                    Text(
                        text = message.text,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        maxLines = 3
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun LanguageDialog(
    current: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    val colors = LocalSteadyColors.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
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
                    .widthIn(max = 430.dp),
                shape = RoundedCornerShape(18.dp),
                color = colors.bgElevated,
                contentColor = colors.textPrimary,
                border = BorderStroke(1.dp, colors.borderMuted)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionLabel("Language")
                    EditorialTitle("Choose language", size = 23.sp, lineHeight = 29.sp)
                    BodyText(
                        text = "The whole app, guide, phrasebook and AI replies use this language.",
                        color = colors.textSecondary,
                        size = 13.sp,
                        lineHeight = 19.sp
                    )
                    Spacer(Modifier.height(2.dp))
                    AppLanguage.all.forEach { lang ->
                        val active = lang.code == current
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(lang.code) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) colors.accentSoft else colors.bgSubtle,
                            contentColor = colors.textPrimary,
                            border = BorderStroke(
                                1.dp,
                                if (active) colors.accent.copy(alpha = 0.55f) else colors.borderMuted
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = lang.nativeName,
                                        translate = false,
                                        color = colors.textPrimary,
                                        fontSize = 15.sp,
                                        lineHeight = 20.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold
                                    )
                                    Text(
                                        text = lang.englishName,
                                        color = colors.textMuted,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp
                                    )
                                }
                                if (active) {
                                    Text(
                                        text = "✓",
                                        translate = false,
                                        color = colors.accent,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        SecondaryButton(
                            text = "Close",
                            onClick = onDismiss,
                            minHeight = 40.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Sidebar(
    current: String,
    onSelect: (String) -> Unit,
    isLight: Boolean,
    language: AppLanguage,
    onOpenLanguage: () -> Unit,
    onToggleTheme: () -> Unit
) {
    val colors = LocalSteadyColors.current
    Column(
        modifier = Modifier
            .width(256.dp)
            .fillMaxHeight()
            .background(colors.bgElevated)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            SectionLabel("Stoic Field Guide")
            Spacer(Modifier.height(4.dp))
            EditorialTitle("Steady in the Storm", size = 21.sp, lineHeight = 27.sp)
            Spacer(Modifier.height(4.dp))
            BodyText(
                text = "Four Rules for High-Conflict Relationships",
                color = colors.textMuted,
                size = 12.sp,
                lineHeight = 17.sp
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.borderMuted)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            wideTabs.forEach { tab ->
                val active = tab.id == current
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) colors.accentSoft else Color.Transparent)
                        .clickable { onSelect(tab.id) }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(22.dp)
                            .background(
                                color = if (active) colors.accent else Color.Transparent,
                                shape = RoundedCornerShape(2.dp)
                            )
                    )
                    Spacer(Modifier.width(11.dp))
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = null,
                        tint = if (active) colors.accent else colors.textMuted,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = tab.title,
                        color = if (active) colors.accent else colors.textMuted,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.borderMuted)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SecondaryButton(
                text = language.nativeName,
                onClick = onOpenLanguage,
                modifier = Modifier.fillMaxWidth(),
                minHeight = 42.dp
            )
            SecondaryButton(
                text = if (isLight) "Deep Charcoal" else "Editorial Light",
                onClick = onToggleTheme,
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = if (isLight) Icons.Outlined.DarkMode else Icons.Outlined.LightMode
            )
        }
    }
}

@Composable
private fun MobileTopBar(
    isLight: Boolean,
    language: AppLanguage,
    onOpenLanguage: () -> Unit,
    onToggleTheme: () -> Unit
) {
    val colors = LocalSteadyColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.navBg)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                SectionLabel("Stoic Field Guide", size = 10.sp)
                Spacer(Modifier.height(2.dp))
                EditorialTitle("Steady in the Storm", size = 19.sp, lineHeight = 24.sp)
            }
            Spacer(Modifier.width(8.dp))
            SecondaryButton(
                text = language.shortLabel,
                onClick = onOpenLanguage,
                minHeight = 44.dp
            )
            Spacer(Modifier.width(6.dp))
            SecondaryButton(
                text = if (isLight) "Dark" else "Light",
                onClick = onToggleTheme,
                minHeight = 44.dp,
                leadingIcon = if (isLight) Icons.Outlined.DarkMode else Icons.Outlined.LightMode
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.borderMuted)
        )
    }
}

@Composable
private fun MobileBottomBar(
    current: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSteadyColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.navBg)
            .navigationBarsPadding()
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
                .height(64.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            phoneTabs.forEach { tab ->
                val active = tab.id == current
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onSelect(tab.id) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.title,
                        tint = if (active) colors.accent else colors.textMuted,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = tab.title,
                        color = if (active) colors.accent else colors.textMuted,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
