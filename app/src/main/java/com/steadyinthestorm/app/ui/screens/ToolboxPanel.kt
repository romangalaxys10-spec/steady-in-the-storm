package com.steadyinthestorm.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.steadyinthestorm.app.ai.AiExecutor
import com.steadyinthestorm.app.ai.AppDatabase
import com.steadyinthestorm.app.ai.ToolboxDraft
import com.steadyinthestorm.app.ai.ToolboxGrower
import com.steadyinthestorm.app.ai.ToolboxItem
import com.steadyinthestorm.app.ai.ToolboxKind
import com.steadyinthestorm.app.ui.AccentButton
import com.steadyinthestorm.app.ui.BodyText
import com.steadyinthestorm.app.ui.EditorialTitle
import com.steadyinthestorm.app.ui.InfoBox
import com.steadyinthestorm.app.ui.LocalSteadyColors
import com.steadyinthestorm.app.ui.SecondaryButton
import com.steadyinthestorm.app.ui.SectionLabel
import com.steadyinthestorm.app.ui.SteadyCard
import com.steadyinthestorm.app.ui.SteadyTextField
import com.steadyinthestorm.app.ui.copyToClipboard
import kotlinx.coroutines.launch

private const val FILTER_ALL = "all"

@Composable
fun ToolboxPanel(
    ai: AiExecutor?,
    db: AppDatabase,
    onToast: (String) -> Unit,
    onToolboxChanged: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalSteadyColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var items by remember { mutableStateOf(db.toolboxItems()) }
    var filter by remember { mutableStateOf(FILTER_ALL) }
    var growing by remember { mutableStateOf(false) }
    var growingError by remember { mutableStateOf<String?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var showHow by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<String?>(null) }
    var formKind by remember { mutableStateOf(ToolboxKind.REPLY) }
    var formTitle by remember { mutableStateOf("") }
    var formSituation by remember { mutableStateOf("") }
    var formContent by remember { mutableStateOf("") }

    fun refresh() {
        items = db.toolboxItems()
        onToolboxChanged()
    }

    fun openEditor(item: ToolboxItem?) {
        editingId = item?.id
        formKind = item?.kind ?: ToolboxKind.REPLY
        formTitle = item?.title ?: ""
        formSituation = item?.situation ?: ""
        formContent = item?.content ?: ""
        showForm = true
    }

    fun closeEditor() {
        showForm = false
        editingId = null
        formTitle = ""
        formSituation = ""
        formContent = ""
    }

    val visible = if (filter == FILTER_ALL) items else items.filter { it.kind == filter }
    val counts = remember(items) {
        ToolboxKind.all.associateWith { kind -> items.count { it.kind == kind } }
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
                SectionLabel("Self-Building Toolbox")
                Spacer(Modifier.height(5.dp))
                EditorialTitle("Your growing playbook", size = 24.sp, lineHeight = 30.sp)
                Spacer(Modifier.height(8.dp))
                BodyText(
                    text = "Ready-to-send lines and if-then plans. One tap adds more.",
                    size = 14.sp,
                    lineHeight = 21.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (showHow) "Hide how it works" else "How it works",
                    modifier = Modifier
                        .clickable { showHow = !showHow }
                        .padding(vertical = 4.dp),
                    color = colors.textMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (showHow) {
                    InfoBox(
                        label = "How the toolbox grows",
                        text = "Tap Grow with AI for 3 to 5 new items from your memories and chats. Duplicates are skipped. You can add or delete anything by hand."
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AccentButton(
                        text = if (growing) "Growing..." else "Grow with AI",
                        onClick = {
                            if (ai == null) {
                                onToast("Set up AI first to grow the toolbox")
                                return@AccentButton
                            }
                            if (growing) return@AccentButton
                            growing = true
                            growingError = null
                            scope.launch {
                                try {
                                    val added = ToolboxGrower.growWithAi(ai, db)
                                    growing = false
                                    refresh()
                                    if (added.isEmpty()) {
                                        growingError = "The model did not find a new item to add. Try again after another chat or add one manually."
                                    } else {
                                        onToast("Added ${added.size} new toolbox item${if (added.size == 1) "" else "s"}")
                                    }
                                } catch (e: Exception) {
                                    growing = false
                                    growingError = e.message ?: "Could not grow the toolbox right now."
                                }
                            }
                        },
                        enabled = !growing,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryButton(
                        text = if (showForm) "Close form" else "Add item",
                        onClick = { if (showForm) closeEditor() else openEditor(null) }
                    )
                }
                if (ai == null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Manual items and starter tools work without AI. Turn on AI in AI & Models to grow the toolbox automatically.",
                        color = colors.textMuted,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
                if (growing) {
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = colors.accent,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Looking for patterns and drafting new tools...",
                            color = colors.textSecondary,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                }
                growingError?.let { message ->
                    Spacer(Modifier.height(10.dp))
                    AiErrorCard(message = message)
                }
            }

            if (showForm) {
                SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(20.dp)) {
                    SectionLabel(if (editingId == null) "New item" else "Edit item")
                    Spacer(Modifier.height(6.dp))
                    EditorialTitle(
                        text = when (formKind) {
                            ToolboxKind.REPLY -> "Ready-to-send reply"
                            ToolboxKind.PREDICTION -> "Upcoming situation plan"
                            else -> "Practical suggestion"
                        },
                        size = 20.sp,
                        lineHeight = 26.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    CoachFieldLabel("Type")
                    Spacer(Modifier.height(4.dp))
                    ChoiceChips(
                        options = ToolboxKind.all.map { kind -> kind to ToolboxKind.label(kind) },
                        selected = formKind,
                        onSelect = { formKind = it }
                    )
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SteadyTextField(
                            value = formTitle,
                            onValueChange = { formTitle = it },
                            placeholder = "Short title, e.g. Late-night money demand",
                            modifier = Modifier.fillMaxWidth()
                        )
                        SteadyTextField(
                            value = formSituation,
                            onValueChange = { formSituation = it },
                            placeholder = "When to use it",
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = false,
                            minLines = 2,
                            maxLines = 4
                        )
                        SteadyTextField(
                            value = formContent,
                            onValueChange = { formContent = it },
                            placeholder = if (formKind == ToolboxKind.REPLY) {
                                "Exact words you can send or say"
                            } else {
                                "Concrete steps or if-then plan"
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = false,
                            minLines = 3,
                            maxLines = 10
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AccentButton(
                                text = if (editingId == null) "Save tool" else "Update tool",
                                onClick = {
                                    val title = formTitle.trim()
                                    val content = formContent.trim()
                                    if (title.length < 3 || content.length < 8) {
                                        onToast("Add a clear title and a longer content")
                                        return@AccentButton
                                    }
                                    val existing = items.firstOrNull { it.id == editingId }
                                    val now = System.currentTimeMillis()
                                    db.saveToolboxItem(
                                        ToolboxItem(
                                            id = existing?.id ?: "tb-manual-$now",
                                            kind = formKind,
                                            title = title,
                                            situation = formSituation.trim(),
                                            content = content,
                                            tags = existing?.tags.orEmpty(),
                                            source = existing?.source ?: "Manual",
                                            language = existing?.language ?: "en",
                                            useCount = existing?.useCount ?: 0,
                                            lastUsedAt = existing?.lastUsedAt ?: 0L,
                                            createdAt = existing?.createdAt ?: now,
                                            updatedAt = now
                                        )
                                    )
                                    refresh()
                                    closeEditor()
                                    onToast(if (existing == null) "Tool saved" else "Tool updated")
                                },
                                enabled = formTitle.isNotBlank() && formContent.isNotBlank(),
                                modifier = Modifier.weight(1f)
                            )
                            SecondaryButton(
                                text = "Cancel",
                                onClick = { closeEditor() }
                            )
                        }
                    }
                }
            }

            // Filters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ToolboxFilterChip(
                    label = "All (${items.size})",
                    active = filter == FILTER_ALL,
                    onClick = { filter = FILTER_ALL }
                )
                ToolboxKind.all.forEach { kind ->
                    ToolboxFilterChip(
                        label = "${ToolboxKind.shortLabel(kind)} (${counts[kind] ?: 0})",
                        active = filter == kind,
                        onClick = { filter = kind }
                    )
                }
            }

            if (visible.isEmpty()) {
                SteadyCard(modifier = Modifier.fillMaxWidth(), subtle = true, contentPadding = PaddingValues(18.dp)) {
                    BodyText(
                        text = if (items.isEmpty()) {
                            "No tools yet. Add one by hand or tap Grow with AI."
                        } else {
                            "Nothing in this category yet."
                        },
                        color = colors.textSecondary,
                        size = 13.sp,
                        lineHeight = 19.sp
                    )
                }
            } else {
                visible.forEach { item ->
                    ToolboxCard(
                        item = item,
                        onCopy = {
                            db.incrementToolboxUse(item.id)
                            refresh()
                            if (copyToClipboard(context, item.content)) onToast("Copied to clipboard")
                            else onToast("Could not copy text")
                        },
                        onEdit = { openEditor(item) },
                        onDelete = {
                            db.deleteToolboxItem(item.id)
                            refresh()
                            onToast("Tool removed")
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ToolboxFilterChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalSteadyColors.current
    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = if (active) colors.accent else colors.bgSubtle,
        contentColor = if (active) colors.onAccent else colors.textSecondary,
        border = BorderStroke(1.dp, if (active) colors.accent else colors.borderMuted)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun ToolboxCard(
    item: ToolboxItem,
    onCopy: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = LocalSteadyColors.current
    SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = colors.accentSoft
            ) {
                Text(
                    text = ToolboxKind.label(item.kind),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    color = colors.accent,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${item.source}${if (item.useCount > 0) " · used ${item.useCount}x" else ""}",
                modifier = Modifier.weight(1f),
                color = colors.textMuted,
                fontSize = 10.sp,
                lineHeight = 14.sp
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = item.title,
            color = colors.textPrimary,
            fontSize = 16.sp,
            lineHeight = 21.sp,
            fontWeight = FontWeight.Bold
        )
        if (item.situation.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "When: ${item.situation}",
                color = colors.textMuted,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
        Spacer(Modifier.height(8.dp))
        BodyText(
            text = item.content,
            color = colors.textPrimary,
            size = 14.sp,
            lineHeight = 21.sp
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AccentButton(
                text = "Copy",
                onClick = onCopy,
                modifier = Modifier.weight(1f),
                minHeight = 38.dp
            )
            SecondaryButton(text = "Edit", onClick = onEdit, minHeight = 38.dp)
            SecondaryButton(text = "Delete", onClick = onDelete, minHeight = 38.dp)
        }
    }
}
