package com.steadyinthestorm.app.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import com.steadyinthestorm.app.ui.LText as Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SteadyCard(
    modifier: Modifier = Modifier,
    subtle: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalSteadyColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(if (subtle) 12.dp else 16.dp),
        color = if (subtle) colors.bgSubtle else colors.bgElevated,
        contentColor = colors.textPrimary,
        border = BorderStroke(1.dp, colors.borderMuted)
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier, size: TextUnit = 11.sp) {
    val colors = LocalSteadyColors.current
    Text(
        text = text.uppercase(),
        modifier = modifier,
        color = colors.accent,
        fontSize = size,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.3.sp,
        lineHeight = size * 1.35f
    )
}

@Composable
fun EditorialTitle(
    text: String,
    modifier: Modifier = Modifier,
    size: TextUnit = 22.sp,
    lineHeight: TextUnit = TextUnit.Unspecified,
    color: Color = LocalSteadyColors.current.textPrimary,
    textAlign: TextAlign? = null,
    fontStyle: FontStyle? = null
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontSize = size,
        lineHeight = lineHeight,
        textAlign = textAlign,
        fontStyle = fontStyle,
        style = TextStyle(fontFamily = LoraFamily, fontWeight = FontWeight.Bold)
    )
}

@Composable
fun BodyText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalSteadyColors.current.textSecondary,
    size: TextUnit = 15.sp,
    lineHeight: TextUnit = 23.sp,
    fontWeight: FontWeight = FontWeight.Normal,
    textAlign: TextAlign? = null,
    fontStyle: FontStyle? = null
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontSize = size,
        lineHeight = lineHeight,
        fontWeight = fontWeight,
        textAlign = textAlign,
        fontStyle = fontStyle
    )
}

@Composable
fun AccentButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minHeight: Dp = 46.dp
) {
    val colors = LocalSteadyColors.current
    val haptics = rememberSteadyHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.965f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 420f),
        label = "accentPress"
    )
    LaunchedEffect(pressed) { if (pressed && enabled) haptics.tick() }
    Button(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .heightIn(min = minHeight.coerceAtLeast(46.dp))
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .then(
                if (enabled) Modifier
                else Modifier.border(1.dp, colors.borderMuted, RoundedCornerShape(12.dp))
            ),
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.accent,
            contentColor = colors.onAccent,
            disabledContainerColor = colors.bgSubtle,
            disabledContentColor = colors.textMuted
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentColor: Color = LocalSteadyColors.current.textPrimary,
    minHeight: Dp = 46.dp,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true
) {
    val colors = LocalSteadyColors.current
    val haptics = rememberSteadyHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = 420f),
        label = "secondaryPress"
    )
    LaunchedEffect(pressed) { if (pressed && enabled) haptics.tick() }
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .heightIn(min = minHeight.coerceAtLeast(42.dp))
            .graphicsLayer(scaleX = scale, scaleY = scale),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colors.bgSubtle,
            contentColor = contentColor,
            disabledContainerColor = colors.bgSubtle,
            disabledContentColor = colors.textMuted
        ),
        border = BorderStroke(1.dp, colors.border),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun InfoBox(
    label: String,
    text: String,
    modifier: Modifier = Modifier,
    accentBar: Boolean = false
) {
    val colors = LocalSteadyColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = colors.bgSubtle,
        contentColor = colors.textPrimary,
        border = BorderStroke(1.dp, colors.borderMuted)
    ) {
        if (accentBar) {
            Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(colors.accent)
                )
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                    InfoBoxText(label, text)
                }
            }
        } else {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                InfoBoxText(label, text)
            }
        }
    }
}

@Composable
private fun InfoBoxText(label: String, text: String) {
    if (label.isNotBlank()) {
        SectionLabel(label, size = 10.sp)
        Spacer(Modifier.height(3.dp))
    }
    BodyText(text, color = LocalSteadyColors.current.textPrimary, size = 14.sp, lineHeight = 21.sp)
}

@Composable
fun AccordionCard(
    eyebrow: String,
    title: String,
    modifier: Modifier = Modifier,
    initiallyOpen: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalSteadyColors.current
    var open by remember { mutableStateOf(initiallyOpen) }
    val rotation by animateFloatAsState(if (open) 180f else 0f, label = "chevron")
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = colors.bgElevated,
        contentColor = colors.textPrimary,
        border = BorderStroke(1.dp, colors.borderMuted)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { open = !open }
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    SectionLabel(eyebrow)
                    Spacer(Modifier.height(4.dp))
                    EditorialTitle(title, size = 19.sp, lineHeight = 25.sp)
                }
                Spacer(Modifier.width(12.dp))
                Icon(
                    imageVector = Icons.Outlined.ExpandMore,
                    contentDescription = if (open) "Collapse" else "Expand",
                    tint = colors.textMuted,
                    modifier = Modifier
                        .padding(top = 3.dp)
                        .size(24.dp)
                        .rotate(rotation)
                )
            }
            AnimatedVisibility(
                visible = open,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
                    content = content
                )
            }
        }
    }
}

@Composable
fun SteadyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailingIcon: (@Composable () -> Unit)? = null,
    textStyle: TextStyle? = null,
    pill: Boolean = false
) {
    val colors = LocalSteadyColors.current
    val shape = if (pill) RoundedCornerShape(50) else RoundedCornerShape(12.dp)
    val container = if (pill) colors.bgElevated else colors.bgPrimary
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = {
            Text(text = placeholder, color = colors.textMuted, fontSize = 14.sp)
        },
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        trailingIcon = trailingIcon,
        shape = shape,
        textStyle = (textStyle ?: MaterialTheme.typography.bodyMedium).copy(color = colors.textPrimary),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = colors.textPrimary,
            unfocusedTextColor = colors.textPrimary,
            focusedContainerColor = container,
            unfocusedContainerColor = container,
            disabledContainerColor = container,
            cursorColor = colors.accent,
            focusedBorderColor = if (pill) colors.borderMuted else colors.accent,
            unfocusedBorderColor = if (pill) colors.borderMuted else colors.border,
            disabledBorderColor = colors.borderMuted,
            focusedPlaceholderColor = colors.textMuted,
            unfocusedPlaceholderColor = colors.textMuted
        )
    )
}

@Composable
fun AuditCheckRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalSteadyColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = colors.bgSubtle,
        contentColor = colors.textPrimary,
        border = BorderStroke(1.dp, colors.borderMuted)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCheckedChange(!checked) }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (checked) colors.accent else Color.Transparent)
                    .then(
                        if (checked) Modifier
                        else Modifier.background(colors.bgPrimary)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (checked) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = colors.onAccent,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(6.dp))
                    ) {
                        Surface(
                            modifier = Modifier.size(22.dp),
                            shape = RoundedCornerShape(6.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.5.dp, colors.border)
                        ) {}
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = label,
                color = colors.textPrimary,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

fun copyToClipboard(context: Context, text: String): Boolean {
    return try {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Steady in the Storm", text))
        true
    } catch (e: Exception) {
        false
    }
}

data class ToastMessage(val id: Long, val text: String)

@Composable
fun SectionHeading(
    title: String,
    trailing: String? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalSteadyColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        EditorialTitle(title, size = 20.sp, lineHeight = 26.sp, modifier = Modifier.weight(1f))
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            Text(text = trailing, color = colors.textMuted, fontSize = 12.sp)
        }
    }
}


/**
 * Responsive grid that never squeezes a single item into half the row width.
 * On narrow screens the caller passes columns = 1 and items fill the width.
 */
@Composable
fun <T> AdaptiveColumnGrid(
    items: List<T>,
    columns: Int,
    modifier: Modifier = Modifier,
    spacing: Dp = 12.dp,
    itemContent: @Composable (T, Modifier) -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        if (columns <= 1) {
            items.forEach { item -> itemContent(item, Modifier.fillMaxWidth()) }
        } else {
            items.chunked(columns).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                    verticalAlignment = Alignment.Top
                ) {
                    rowItems.forEach { item -> itemContent(item, Modifier.weight(1f)) }
                    if (rowItems.size < columns) {
                        repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

/**
 * Horizontal row with a soft edge fade so clipped chips clearly signal more content to swipe.
 */
@Composable
fun FadingHorizontalRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(8.dp),
    fadeColor: Color = LocalSteadyColors.current.bgPrimary,
    content: @Composable RowScope.() -> Unit
) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = horizontalArrangement,
            content = content
        )
        Box(modifier = Modifier.matchParentSize()) {
            Box(
                modifier = Modifier
                    .align(if (rtl) Alignment.CenterStart else Alignment.CenterEnd)
                    .width(28.dp)
                    .fillMaxHeight()
                    .background(
                        Brush.horizontalGradient(
                            if (rtl) listOf(fadeColor, Color.Transparent)
                            else listOf(Color.Transparent, fadeColor)
                        )
                    )
            )
        }
    }
}
