package com.steadyinthestorm.app.ui.generative

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import com.steadyinthestorm.app.ui.LText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.steadyinthestorm.app.ai.SteadyComponent
import com.steadyinthestorm.app.ui.LocalSteadyColors
import com.steadyinthestorm.app.ui.juicyPress

sealed interface SteadyUiAction {
    data class Fill(val text: String) : SteadyUiAction
    data class Copy(val text: String) : SteadyUiAction
    data class SaveToolbox(val title: String, val content: String) : SteadyUiAction
    data object OpenReset : SteadyUiAction
}

@Composable
fun SteadySurface(
    components: List<SteadyComponent>,
    onAction: (SteadyUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    if (components.isEmpty()) return
    val colors = LocalSteadyColors.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Spacer(Modifier.height(2.dp))
        components.forEachIndexed { index, component ->
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(tween(220 + index * 60)) + slideInVertically { it / 10 }
            ) {
                when (component) {
                    is SteadyComponent.ActionChips -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = colors.bgSubtle,
                            border = BorderStroke(1.dp, colors.borderMuted)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (component.title.isNotBlank()) {
                                    Text(
                                        text = component.title,
                                        color = colors.accent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                component.items.forEach { item ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .juicyPress {
                                                onAction(
                                                    if (item.action == "fill") SteadyUiAction.Fill(item.value)
                                                    else SteadyUiAction.Copy(item.value)
                                                )
                                            },
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.bgPrimary,
                                        border = BorderStroke(1.dp, colors.borderMuted)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = item.label,
                                                modifier = Modifier.weight(1f),
                                                color = colors.textPrimary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = if (item.action == "fill") "Use →" else "Copy",
                                                color = colors.accent,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is SteadyComponent.Checklist -> {
                        val checked = remember(component.title, component.items) {
                            mutableStateListOf(*BooleanArray(component.items.size).toTypedArray())
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = colors.bgSubtle,
                            border = BorderStroke(1.dp, colors.borderMuted)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (component.title.isNotBlank()) {
                                    Text(
                                        text = component.title,
                                        color = colors.accent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                component.items.forEachIndexed { itemIndex, label ->
                                    val isChecked = checked[itemIndex]
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .juicyPress { checked[itemIndex] = !isChecked },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isChecked) colors.accentSoft else colors.bgPrimary,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isChecked) colors.accent else colors.borderMuted
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (isChecked) "✓" else "○",
                                                translate = false,
                                                color = colors.accent,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = label,
                                                modifier = Modifier.padding(start = 10.dp),
                                                color = if (isChecked) colors.textMuted else colors.textPrimary,
                                                fontSize = 13.sp,
                                                lineHeight = 18.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    is SteadyComponent.IfThen -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = colors.accentSoft,
                            border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(13.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (component.title.isNotBlank()) {
                                    Text(
                                        text = component.title,
                                        color = colors.accent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "IF  ${component.trigger}",
                                    translate = false,
                                    color = colors.textPrimary,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp
                                )
                                Text(
                                    text = "THEN  ${component.action}",
                                    translate = false,
                                    color = colors.textPrimary,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    is SteadyComponent.Launch -> {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .juicyPress {
                                    when (component.action) {
                                        "openReset" -> onAction(SteadyUiAction.OpenReset)
                                        "saveToolbox" -> onAction(
                                            SteadyUiAction.SaveToolbox(
                                                title = component.title.ifBlank { "Coach suggestion" },
                                                content = component.value.ifBlank { component.button }
                                            )
                                        )
                                        else -> onAction(SteadyUiAction.Copy(component.value.ifBlank { component.button }))
                                    }
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = colors.bgSubtle,
                            border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    if (component.title.isNotBlank()) {
                                        Text(
                                            text = component.title,
                                            color = colors.textSecondary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Text(
                                        text = component.button,
                                        color = colors.accent,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(text = "→", translate = false, color = colors.accent, fontSize = 17.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
