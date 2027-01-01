package com.steadyinthestorm.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import com.steadyinthestorm.app.ui.LText as Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val bulletRegex = Regex("^\\s*[-*•+]\\s+")
private val dividerRegex = Regex("^\\s*([-*_])\\1{2,}\\s*$")

/**
 * Small, dependency-free Markdown renderer for AI answers.
 * Supports headings, bullets, bold text and inline code. Unknown syntax is shown as plain text.
 */
@Composable
fun AiMarkdown(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalSteadyColors.current.textPrimary,
    fontSize: TextUnit = 14.sp,
    lineHeight: TextUnit = 22.sp,
    headingSize: TextUnit = 17.sp,
    bulletIndent: Dp = 16.dp
) {
    val colors = LocalSteadyColors.current
    val lines = text.replace("\r\n", "\n").replace("\r", "\n").lines()

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        lines.forEach { rawLine ->
            val trimmed = rawLine.trim()
            when {
                trimmed.isEmpty() -> Spacer(Modifier.height(3.dp))
                dividerRegex.matches(trimmed) -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .height(1.dp)
                        .background(colors.borderMuted)
                )
                trimmed.startsWith("### ") || trimmed.startsWith("## ") || trimmed.startsWith("# ") -> {
                    val heading = trimmed.trimStart('#').trim()
                    Text(
                        text = inlineMarkdown(heading, colors.textPrimary, baseBold = true),
                        color = colors.textPrimary,
                        fontFamily = LoraFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = headingSize,
                        lineHeight = headingSize * 1.3f
                    )
                }
                bulletRegex.containsMatchIn(rawLine) -> {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "•",
                            modifier = Modifier.width(bulletIndent),
                            color = colors.accent,
                            fontSize = fontSize,
                            lineHeight = lineHeight,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = inlineMarkdown(rawLine.replaceFirst(bulletRegex, ""), color, baseBold = false),
                            modifier = Modifier.weight(1f),
                            color = color,
                            fontSize = fontSize,
                            lineHeight = lineHeight
                        )
                    }
                }
                else -> {
                    Text(
                        text = inlineMarkdown(rawLine.trim(), color, baseBold = false),
                        color = color,
                        fontSize = fontSize,
                        lineHeight = lineHeight
                    )
                }
            }
        }
    }
}

private fun inlineMarkdown(text: String, baseColor: Color, baseBold: Boolean): AnnotatedString {
    val cleaned = text
        .replace(Regex("^\\*\\*(.+)\\*\\*$"), "$1")
    val pattern = Regex("\\*\\*(.+?)\\*\\*|__(.+?)__|`([^`]+)`")
    val result = buildAnnotatedString {
        var cursor = 0
        pattern.findAll(cleaned).forEach { match ->
            if (match.range.first > cursor) {
                val before = cleaned.substring(cursor, match.range.first)
                if (baseBold) withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = baseColor)) { append(before) }
                else append(before)
            }
            val boldText = match.groups[1]?.value ?: match.groups[2]?.value
            val codeText = match.groups[3]?.value
            if (boldText != null) {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = baseColor)) { append(boldText) }
            } else if (codeText != null) {
                withStyle(SpanStyle(fontFamily = InterFamily, fontWeight = FontWeight.Medium)) { append(codeText) }
            }
            cursor = match.range.last + 1
        }
        if (cursor < cleaned.length) {
            val rest = cleaned.substring(cursor)
            if (baseBold) withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = baseColor)) { append(rest) }
            else append(rest)
        }
    }
    return result
}
