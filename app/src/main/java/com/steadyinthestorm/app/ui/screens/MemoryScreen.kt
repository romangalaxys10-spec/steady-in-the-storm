package com.steadyinthestorm.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import com.steadyinthestorm.app.ui.LText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.steadyinthestorm.app.ai.MemoryEntry
import com.steadyinthestorm.app.ai.memoryCategories
import com.steadyinthestorm.app.ui.AccentButton
import com.steadyinthestorm.app.ui.BodyText
import com.steadyinthestorm.app.ui.EditorialTitle
import com.steadyinthestorm.app.ui.LocalSteadyColors
import com.steadyinthestorm.app.ui.OnAccent
import com.steadyinthestorm.app.ui.SecondaryButton
import com.steadyinthestorm.app.ui.SectionLabel
import com.steadyinthestorm.app.ui.SteadyCard
import com.steadyinthestorm.app.ui.SteadyTextField

@Composable
fun MemoryScreen(
    memories: List<MemoryEntry>,
    memoryInPrompt: Boolean,
    autoMemory: Boolean,
    onMemoryInPromptChange: (Boolean) -> Unit,
    onAutoMemoryChange: (Boolean) -> Unit,
    onAddMemory: (category: String, content: String) -> Unit,
    onUpdateMemory: (id: Long, category: String, content: String) -> Unit,
    onTogglePin: (MemoryEntry) -> Unit,
    onDeleteMemory: (Long) -> Unit,
    onClearMemories: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSteadyColors.current
    var category by remember { mutableStateOf(memoryCategories.first()) }
    var content by remember { mutableStateOf("") }
    var showClearDialog by remember { mutableStateOf(false) }
    val pinnedCount = memories.count { it.pinned }

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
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
            SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(24.dp)) {
                SectionLabel("Built-in Memory")
                Spacer(Modifier.height(5.dp))
                EditorialTitle("What Steady remembers about you", size = 26.sp, lineHeight = 32.sp)
                Spacer(Modifier.height(8.dp))
                BodyText(
                    text = "Your private memory lives in this app on this phone. It stays with you when you switch AI providers or turn AI off. In AI mode, relevant memories are added to the prompt so the coach knows your context.",
                    size = 14.sp,
                    lineHeight = 21.sp
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "${memories.size} memories · $pinnedCount pinned · stored on this phone",
                    color = colors.accent,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(20.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    EditorialTitle("Add a memory", size = 19.sp, lineHeight = 25.sp)
                    BodyText(
                        text = "Write short, durable facts. Good examples: what helps you calm down, a recurring trigger, a boundary you want to keep, or a pattern you noticed.",
                        color = colors.textMuted,
                        size = 12.sp,
                        lineHeight = 18.sp
                    )
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        if (maxWidth >= 680.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                CoachSelectField(
                                    selected = category,
                                    options = memoryCategories,
                                    onSelect = { category = it },
                                    modifier = Modifier.weight(0.9f)
                                )
                                SteadyTextField(
                                    value = content,
                                    onValueChange = { content = it },
                                    placeholder = "A trigger, preference, boundary or important fact...",
                                    modifier = Modifier.weight(2f),
                                    singleLine = false,
                                    minLines = 2,
                                    maxLines = 4
                                )
                                AccentButton(
                                    text = "Add",
                                    onClick = {
                                        if (content.isBlank()) {
                                            onToast("Write a memory first")
                                        } else {
                                            onAddMemory(category, content.trim())
                                            content = ""
                                            onToast("Memory saved")
                                        }
                                    },
                                    enabled = content.isNotBlank(),
                                    modifier = Modifier.width(96.dp)
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                CoachSelectField(
                                    selected = category,
                                    options = memoryCategories,
                                    onSelect = { category = it }
                                )
                                SteadyTextField(
                                    value = content,
                                    onValueChange = { content = it },
                                    placeholder = "A trigger, preference, boundary or important fact...",
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = false,
                                    minLines = 2,
                                    maxLines = 5
                                )
                                AccentButton(
                                    text = "Add to Memory",
                                    onClick = {
                                        if (content.isBlank()) {
                                            onToast("Write a memory first")
                                        } else {
                                            onAddMemory(category, content.trim())
                                            content = ""
                                            onToast("Memory saved")
                                        }
                                    },
                                    enabled = content.isNotBlank(),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(20.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLabel("How Memory Is Used")
                    Spacer(Modifier.height(1.dp))
                    MemoryToggleRow(
                        title = "Use memory in AI prompts",
                        description = "Add saved memories to AI requests. Turn this off to keep the coach context-free.",
                        checked = memoryInPrompt,
                        onCheckedChange = onMemoryInPromptChange
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(colors.borderMuted)
                    )
                    MemoryToggleRow(
                        title = "Let AI suggest new memories",
                        description = "Cloud chats and all debriefs can save one durable fact. A small extra request is sent only when you chat with a cloud provider.",
                        checked = autoMemory,
                        onCheckedChange = onAutoMemoryChange
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EditorialTitle(
                    text = "Saved Memories",
                    modifier = Modifier.weight(1f),
                    size = 20.sp,
                    lineHeight = 26.sp
                )
                if (memories.isNotEmpty()) {
                    Text(
                        text = "Clear All",
                        modifier = Modifier
                            .clickable { showClearDialog = true }
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        color = colors.accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (memories.isEmpty()) {
                SteadyCard(modifier = Modifier.fillMaxWidth(), subtle = true, contentPadding = PaddingValues(24.dp)) {
                    Text(
                        text = "No memories yet. Add one above, or let the AI Coach save durable facts from chats and debriefs.",
                        modifier = Modifier.fillMaxWidth(),
                        color = colors.textMuted,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                memories.forEach { memory ->
                    MemoryCard(
                        memory = memory,
                        onUpdate = { newCategory, newContent ->
                            onUpdateMemory(memory.id, newCategory, newContent)
                            onToast("Memory updated")
                        },
                        onTogglePin = { onTogglePin(memory) },
                        onDelete = {
                            onDeleteMemory(memory.id)
                            onToast("Memory removed")
                        },
                        onToast = onToast
                    )
                }
            }
        }
    }

    if (showClearDialog) {
        ClearMemoryDialog(
            onDismiss = { showClearDialog = false },
            onConfirm = {
                showClearDialog = false
                onClearMemories()
                onToast("All memories cleared")
            }
        )
    }
}

@Composable
private fun MemoryToggleRow(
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
                checkedThumbColor = OnAccent,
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
private fun MemoryCard(
    memory: MemoryEntry,
    onUpdate: (String, String) -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit,
    onToast: (String) -> Unit
) {
    val colors = LocalSteadyColors.current
    var editing by remember { mutableStateOf(false) }
    var editCategory by remember(memory.id) { mutableStateOf(memory.category) }
    var editContent by remember(memory.id) { mutableStateOf(memory.content) }

    SteadyCard(modifier = Modifier.fillMaxWidth(), subtle = true, contentPadding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = RoundedCornerShape(50), color = colors.accentSoft) {
                Text(
                    text = memory.category.uppercase(),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    color = colors.accent,
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp,
                    maxLines = 1
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = if (memory.pinned) "Pinned" else "Pin",
                modifier = Modifier
                    .clickable { onTogglePin() }
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                color = if (memory.pinned) colors.accent else colors.textMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            if (!editing) {
                Text(
                    text = "Edit",
                    modifier = Modifier
                        .clickable { editing = true }
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                text = "Delete",
                modifier = Modifier
                    .clickable { onDelete() }
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                color = colors.textMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Spacer(Modifier.height(8.dp))
        if (editing) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CoachSelectField(
                    selected = editCategory,
                    options = memoryCategories,
                    onSelect = { editCategory = it }
                )
                SteadyTextField(
                    value = editContent,
                    onValueChange = { editContent = it },
                    placeholder = "Memory text",
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    minLines = 2,
                    maxLines = 5
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SecondaryButton(
                        text = "Cancel",
                        onClick = {
                            editCategory = memory.category
                            editContent = memory.content
                            editing = false
                        },
                        minHeight = 40.dp
                    )
                    AccentButton(
                        text = "Save",
                        onClick = {
                            if (editContent.isBlank()) {
                                onToast("Memory cannot be empty")
                            } else {
                                onUpdate(editCategory, editContent.trim())
                                editing = false
                            }
                        },
                        enabled = editContent.isNotBlank(),
                        minHeight = 40.dp
                    )
                }
            }
        } else {
            BodyText(text = memory.content, color = colors.textPrimary, size = 14.sp, lineHeight = 21.sp)
            Spacer(Modifier.height(7.dp))
            Text(
                text = "From ${memory.source.lowercase()} · ${formatShortDate(memory.updatedAt)}",
                color = colors.textMuted,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
private fun ClearMemoryDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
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
                    EditorialTitle("Clear All Memories?", size = 21.sp, lineHeight = 27.sp)
                    BodyText(
                        text = "This removes every saved memory from this phone. Chats, phrasebook scripts, timers and audits are not affected.",
                        size = 14.sp,
                        lineHeight = 21.sp
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SecondaryButton(text = "Cancel", onClick = onDismiss, modifier = Modifier.weight(1f))
                        AccentButton(text = "Yes, Clear Memories", onClick = onConfirm, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
