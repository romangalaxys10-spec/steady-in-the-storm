package com.steadyinthestorm.app.ui

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.steadyinthestorm.app.R

data class SteadyColors(
    val bgPrimary: Color,
    val bgElevated: Color,
    val bgSubtle: Color,
    val border: Color,
    val borderMuted: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accent: Color,
    val accentHover: Color,
    val accentSoft: Color,
    val onAccent: Color,
    val slate: Color,
    val navBg: Color,
    val isDark: Boolean
)

val DarkPalette = SteadyColors(
    bgPrimary = Color(0xFF161A20),
    bgElevated = Color(0xFF1F252E),
    bgSubtle = Color(0xFF262E3A),
    border = Color(0xFF4A5F75),
    borderMuted = Color(0x994A5F75),
    textPrimary = Color(0xFFF2EAE0),
    textSecondary = Color(0xFFC3CCD6),
    textMuted = Color(0xFF99A7B6),
    accent = Color(0xFFE58E72),
    accentHover = Color(0xFFF0A288),
    accentSoft = Color(0x33E58E72),
    onAccent = Color(0xFF1B120E),
    slate = Color(0xFF4A5F75),
    navBg = Color(0xF0161A20),
    isDark = true
)

val LightPalette = SteadyColors(
    bgPrimary = Color(0xFFF7F3EC),
    bgElevated = Color(0xFFFFFFFF),
    bgSubtle = Color(0xFFEFE9DF),
    border = Color(0xFFB6C2CF),
    borderMuted = Color(0x99B6C2CF),
    textPrimary = Color(0xFF1B232D),
    textSecondary = Color(0xFF3B4A5A),
    textMuted = Color(0xFF556273),
    accent = Color(0xFF9C4630),
    accentHover = Color(0xFF833A27),
    accentSoft = Color(0x1F9C4630),
    onAccent = Color(0xFFFFF8F1),
    slate = Color(0xFF3B4F63),
    navBg = Color(0xF2F7F3EC),
    isDark = false
)

val LocalSteadyColors = staticCompositionLocalOf { DarkPalette }

val InterFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

val LoraFamily = FontFamily(
    Font(R.font.lora_medium, FontWeight.Medium),
    Font(R.font.lora_semibold, FontWeight.SemiBold),
    Font(R.font.lora_bold, FontWeight.Bold),
    Font(R.font.lora_italic, FontWeight.Normal, FontStyle.Italic)
)

private val SteadyTypography = Typography(
    bodyLarge = TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 23.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    bodySmall = TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp
    ),
    titleLarge = TextStyle(
        fontFamily = LoraFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = LoraFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleSmall = TextStyle(
        fontFamily = LoraFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    )
)

private val DarkScheme = darkColorScheme(
    primary = DarkPalette.accent,
    onPrimary = DarkPalette.onAccent,
    secondary = DarkPalette.accent,
    onSecondary = DarkPalette.onAccent,
    background = DarkPalette.bgPrimary,
    onBackground = DarkPalette.textPrimary,
    surface = DarkPalette.bgElevated,
    onSurface = DarkPalette.textPrimary,
    surfaceVariant = DarkPalette.bgSubtle,
    onSurfaceVariant = DarkPalette.textSecondary,
    outline = DarkPalette.border,
    outlineVariant = DarkPalette.borderMuted,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

private val LightScheme = lightColorScheme(
    primary = LightPalette.accent,
    onPrimary = LightPalette.onAccent,
    secondary = LightPalette.accent,
    onSecondary = LightPalette.onAccent,
    background = LightPalette.bgPrimary,
    onBackground = LightPalette.textPrimary,
    surface = LightPalette.bgElevated,
    onSurface = LightPalette.textPrimary,
    surfaceVariant = LightPalette.bgSubtle,
    onSurfaceVariant = LightPalette.textSecondary,
    outline = LightPalette.border,
    outlineVariant = LightPalette.borderMuted,
    error = Color(0xFFBA1A1A),
    onError = Color.White
)

@Composable
fun SteadyTheme(theme: String, content: @Composable () -> Unit) {
    val colors = if (theme == "light") LightPalette else DarkPalette
    val useDark = colors.isDark
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !useDark
            controller.isAppearanceLightNavigationBars = !useDark
        }
    }
    CompositionLocalProvider(LocalSteadyColors provides colors) {
        MaterialTheme(
            colorScheme = if (useDark) DarkScheme else LightScheme,
            typography = SteadyTypography,
            content = content
        )
    }
}
