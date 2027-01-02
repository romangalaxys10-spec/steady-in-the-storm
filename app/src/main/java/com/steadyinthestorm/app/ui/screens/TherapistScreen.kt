package com.steadyinthestorm.app.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import com.steadyinthestorm.app.ui.LText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.steadyinthestorm.app.ai.Therapist
import com.steadyinthestorm.app.ai.defaultTherapists
import com.steadyinthestorm.app.ui.AccentButton
import com.steadyinthestorm.app.ui.BodyText
import com.steadyinthestorm.app.ui.EditorialTitle
import com.steadyinthestorm.app.ui.InfoBox
import com.steadyinthestorm.app.ui.LocalSteadyColors
import com.steadyinthestorm.app.ui.SecondaryButton
import com.steadyinthestorm.app.ui.SectionLabel
import com.steadyinthestorm.app.ui.SteadyCard
import com.steadyinthestorm.app.ui.SteadyTextField

@Composable
fun TherapistScreen(
    therapists: List<Therapist>,
    activeTherapistId: String,
    roundtableEnabled: Boolean,
    roundtableIds: List<String>,
    onSelectTherapist: (String) -> Unit,
    onRoundtableChange: (Boolean) -> Unit,
    onRoundtableIdsChange: (List<String>) -> Unit,
    onSaveTherapist: (Therapist) -> Unit,
    onDeleteTherapist: (String) -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSteadyColors.current
    var editing by remember { mutableStateOf<Therapist?>(null) }
    var adding by remember { mutableStateOf(false) }
    var showHow by remember { mutableStateOf(false) }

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
                SectionLabel("Care Team")
                Spacer(Modifier.height(5.dp))
                EditorialTitle("Your therapists", size = 24.sp, lineHeight = 30.sp)
                Spacer(Modifier.height(8.dp))
                BodyText(
                    text = "Pick one voice, or let a panel answer together.",
                    size = 14.sp,
                    lineHeight = 21.sp
                )
                Spacer(Modifier.height(10.dp))
                AccentButton(
                    text = "+ Add therapist",
                    onClick = {
                        editing = null
                        adding = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minHeight = 52.dp
                )
                Text(
                    text = if (showHow) "Hide details" else "How personas work",
                    modifier = Modifier
                        .clickable { showHow = !showHow }
                        .padding(vertical = 4.dp),
                    color = colors.textMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (showHow) {
                    InfoBox(
                        label = "How personas work",
                        text = "Each therapist adds their own tone and method on top of the shared safety rules and memory. Saved only on this phone until you export a backup."
                    )
                }
                if (editing == null && !adding) {
                    Text(
                        text = "Reset default therapists",
                        modifier = Modifier
                            .clickable {
                                defaultTherapists.forEach { onSaveTherapist(it) }
                                onToast("Default therapists restored")
                            }
                            .padding(vertical = 6.dp),
                        color = colors.textMuted,
                        fontSize = 12.sp
                    )
                }
            }

            if (adding || editing != null) {
                TherapistEditorCard(
                    initial = editing,
                    onCancel = {
                        adding = false
                        editing = null
                    },
                    onSave = { therapist ->
                        onSaveTherapist(therapist)
                        adding = false
                        editing = null
                        onToast("Therapist saved")
                    }
                )
            }

            // Roundtable controls
            SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        SectionLabel("Roundtable")
                        Spacer(Modifier.height(4.dp))
                        EditorialTitle("Multi-therapist session", size = 20.sp, lineHeight = 26.sp)
                    }
                    Spacer(Modifier.width(10.dp))
                    Surface(
                        modifier = Modifier.clickable {
                            onRoundtableChange(!roundtableEnabled)
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (roundtableEnabled) colors.accent else colors.bgSubtle,
                        contentColor = if (roundtableEnabled) colors.onAccent else colors.textSecondary,
                        border = BorderStroke(1.dp, if (roundtableEnabled) colors.accent else colors.borderMuted)
                    ) {
                        Text(
                            text = if (roundtableEnabled) "On" else "Off",
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                BodyText(
                    text = "Turn on Roundtable to use the panel in Coach chat. Choose at least two therapists; answers arrive one by one, then a chair pulls them into one plan.",
                    size = 13.sp,
                    lineHeight = 19.sp
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Choose panel members (${roundtableIds.count { id -> therapists.any { it.id == id } }} selected)",
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    therapists.forEach { therapist ->
                        val selected = therapist.id in roundtableIds
                        val selectedCount = roundtableIds.count { id -> therapists.any { it.id == id } }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (selected && selectedCount <= 2) {
                                        onToast("Keep at least two therapists in the roundtable")
                                    } else {
                                        val updated = if (selected) {
                                            roundtableIds.filterNot { it == therapist.id }
                                        } else {
                                            roundtableIds + therapist.id
                                        }
                                        onRoundtableIdsChange(updated)
                                    }
                                },
                            shape = RoundedCornerShape(12.dp),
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
                                    text = therapist.emoji.ifBlank { "🧭" },
                                    fontSize = 18.sp,
                                    lineHeight = 22.sp
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = therapist.name,
                                        color = colors.textPrimary,
                                        fontSize = 14.sp,
                                        lineHeight = 19.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = therapist.role,
                                        color = colors.textMuted,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp
                                    )
                                }
                                Text(
                                    text = if (selected) "In panel" else "Add",
                                    color = if (selected) colors.accent else colors.textMuted,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            therapists.forEach { therapist ->
                val active = therapist.id == activeTherapistId
                SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.bgSubtle,
                            contentColor = colors.textPrimary
                        ) {
                            Text(
                                text = therapist.emoji.ifBlank { "🧭" },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                fontSize = 20.sp,
                                lineHeight = 24.sp
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = therapist.name,
                                    modifier = Modifier.weight(1f),
                                    color = colors.textPrimary,
                                    fontSize = 17.sp,
                                    lineHeight = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (active) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = colors.accentSoft
                                    ) {
                                        Text(
                                            text = "Active",
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                            color = colors.accent,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Text(
                                text = therapist.role,
                                color = colors.accent,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (therapist.description.isNotBlank()) {
                                Spacer(Modifier.height(5.dp))
                                BodyText(
                                    text = therapist.description,
                                    size = 13.sp,
                                    lineHeight = 19.sp
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!active) {
                            AccentButton(
                                text = "Use in chat",
                                onClick = {
                                    onSelectTherapist(therapist.id)
                                    onRoundtableChange(false)
                                    onToast("${therapist.name} is now your coach")
                                },
                                modifier = Modifier.weight(1f),
                                minHeight = 40.dp
                            )
                        }
                        SecondaryButton(
                            text = "Edit",
                            onClick = {
                                adding = false
                                editing = therapist
                            },
                            modifier = if (active) Modifier.weight(1f) else Modifier,
                            minHeight = 40.dp
                        )
                        SecondaryButton(
                            text = "Delete",
                            onClick = {
                                if (therapists.size <= 1) {
                                    onToast("Keep at least one therapist")
                                } else {
                                    onDeleteTherapist(therapist.id)
                                    onToast("Therapist removed")
                                }
                            },
                            minHeight = 40.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TherapistEditorCard(
    initial: Therapist?,
    onCancel: () -> Unit,
    onSave: (Therapist) -> Unit
) {
    val colors = LocalSteadyColors.current
    var emoji by remember(initial?.id) { mutableStateOf(initial?.emoji ?: "🧭") }
    var name by remember(initial?.id) { mutableStateOf(initial?.name ?: "") }
    var role by remember(initial?.id) { mutableStateOf(initial?.role ?: "") }
    var description by remember(initial?.id) { mutableStateOf(initial?.description ?: "") }
    var prompt by remember(initial?.id) { mutableStateOf(initial?.prompt ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    SteadyCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(20.dp)) {
        SectionLabel(if (initial == null) "New therapist" else "Edit therapist")
        Spacer(Modifier.height(6.dp))
        EditorialTitle(
            text = if (initial == null) "Create a persona" else initial.name,
            size = 20.sp,
            lineHeight = 26.sp
        )
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                SteadyTextField(
                    value = emoji,
                    onValueChange = { emoji = it.take(4) },
                    placeholder = "Icon",
                    modifier = Modifier.width(86.dp)
                )
                SteadyTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = "Name",
                    modifier = Modifier.weight(1f)
                )
            }
            SteadyTextField(
                value = role,
                onValueChange = { role = it },
                placeholder = "Role, e.g. Communication specialist",
                modifier = Modifier.fillMaxWidth()
            )
            SteadyTextField(
                value = description,
                onValueChange = { description = it },
                placeholder = "Short description shown on the card",
                modifier = Modifier.fillMaxWidth(),
                singleLine = false,
                minLines = 2,
                maxLines = 4
            )
            CoachFieldLabel("Persona prompt")
            SteadyTextField(
                value = prompt,
                onValueChange = { prompt = it },
                placeholder = "How should this therapist think, speak and focus? What should they avoid?",
                modifier = Modifier.fillMaxWidth(),
                singleLine = false,
                minLines = 4,
                maxLines = 10
            )
            Text(
                text = "The persona prompt is layered over the built-in safety rules, the four rules and memory. Keep it focused on tone, method and priorities.",
                color = colors.textMuted,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AccentButton(
                    text = if (initial == null) "Save therapist" else "Update therapist",
                    onClick = {
                        val cleanName = name.trim()
                        val cleanRole = role.trim()
                        if (cleanName.isBlank() || cleanRole.isBlank()) {
                            error = "Add both a name and a short role."
                            return@AccentButton
                        }
                        error = null
                        onSave(
                            Therapist(
                                id = initial?.id ?: "th-${System.currentTimeMillis()}",
                                name = cleanName,
                                role = cleanRole,
                                description = description.trim(),
                                prompt = prompt.trim(),
                                emoji = emoji.trim().ifBlank { "🧭" },
                                createdAt = initial?.createdAt ?: System.currentTimeMillis(),
                                updatedAt = System.currentTimeMillis()
                            )
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = "Cancel",
                    onClick = onCancel
                )
            }
            error?.let { message ->
                Text(
                    text = message,
                    color = colors.accent,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }
    }
}
