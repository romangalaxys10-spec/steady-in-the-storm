package com.steadyinthestorm.app.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HumanizeTextTest {

    @Test
    fun removesCannedSignoffsAndConnectors() {
        val raw = "Great question!\n\nIt's important to note that you can say one line.\n\nI hope this helps!\n\nLet me know if you'd like to dive deeper!\n\nIn conclusion, hold the tone gate."
        val clean = HumanizeText.clean(raw)
        println("CLEAN_DEBUG=[$clean]")
        assertFalse(clean.contains("Great question"))
        assertFalse(clean.contains("I hope this helps"))
        assertFalse(clean.contains("Let me know"))
        assertFalse(clean.contains("In conclusion"))
        assertFalse(clean.contains("It's important to note"))
        assertTrue(clean.contains("hold the tone gate"))
    }

    @Test
    fun convertsEmDashesAndCurlyQuotes() {
        val clean = HumanizeText.clean("Don't debate — pause.\nThey said “drop it”")
        assertFalse(clean.contains("—"))
        assertFalse(clean.contains("—"))
        assertFalse(clean.contains("\u2018"))
        assertTrue(clean.contains("Don't debate, pause."))
        assertTrue(clean.contains("drop it"))
    }

    @Test
    fun stripsGenerativeUiLeakBeforeCleaning() {
        val raw = "Has she said this in front of other people, or only to you?\n\n```steady-ui\n{\"catalog\":\"steady.v1\"}\n```"
        val clean = HumanizeText.cleanReply(raw)
        assertTrue(!clean.contains("steady-ui"))
        assertTrue(!clean.contains("steady.v1"))
        assertTrue(clean.startsWith("Has she said this in front of other people, or only to you?"))
    }
}
