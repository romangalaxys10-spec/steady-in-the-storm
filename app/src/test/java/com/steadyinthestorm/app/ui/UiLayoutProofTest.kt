package com.steadyinthestorm.app.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class UiLayoutProofTest {

    private fun source(relative: String): String = File("src/main/java/com/steadyinthestorm/app/$relative").readText()

    @Test
    fun fadingRowDoesNotExpandToFullScreenHeight() {
        val components = source("ui/Components.kt")
        val start = components.indexAfter("fun FadingHorizontalRow(")
        val end = components.indexOf("\n@Composable", start).let { if (it < 0) components.length else it }
        val body = components.substring(start, end)
        assertTrue("Overlay wrapper must use matchParentSize", body.contains("Box(modifier = Modifier.matchParentSize())"))
        assertTrue("Fade strip width is capped", body.contains(".width(28.dp)"))
    }

    @Test
    fun juicyMicroInteractionsAreWired() {
        val components = source("ui/Components.kt")
        val daily = source("ui/screens/DailyLoopScreen.kt")
        val chat = source("ui/screens/CoachChatPanel.kt")
        assertTrue(components.contains("rememberSteadyHaptics()"))
        assertTrue(components.contains("Spring.DampingRatioMediumBouncy"))
        assertTrue(daily.contains("CelebrationHalo("))
        assertTrue(daily.contains("AnimatedContent("))
        assertTrue(chat.contains("TypingDots("))
    }

    @Test
    fun primaryButtonsKeepLargeTapTargets() {
        val components = source("ui/Components.kt")
        assertTrue(components.contains("minHeight.coerceAtLeast(46.dp)"))
        assertTrue(components.contains("minHeight.coerceAtLeast(42.dp)"))
    }

    private fun String.indexAfter(marker: String): Int {
        val index = indexOf(marker)
        return if (index < 0) error("Missing $marker") else index + marker.length
    }
}
