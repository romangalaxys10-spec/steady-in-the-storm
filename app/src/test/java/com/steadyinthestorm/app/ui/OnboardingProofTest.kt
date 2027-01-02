package com.steadyinthestorm.app.ui

import com.steadyinthestorm.app.i18n.AppLanguage
import com.steadyinthestorm.app.ui.screens.OnboardingDecisions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class OnboardingProofTest {

    @Test
    fun firstRunOnlyShowsForBrandNewInstalls() {
        assertTrue(OnboardingDecisions.shouldShow(done = false, hasSettings = false, hasUserContent = false))
        assertFalse(OnboardingDecisions.shouldShow(done = true, hasSettings = false, hasUserContent = false))
        assertFalse(OnboardingDecisions.shouldShow(done = false, hasSettings = true, hasUserContent = false))
        assertFalse(OnboardingDecisions.shouldShow(done = false, hasSettings = false, hasUserContent = true))
    }

    @Test
    fun intentionChoosesTheRightStartingPlace() {
        assertEquals("sos", OnboardingDecisions.startTab(OnboardingDecisions.CALM))
        assertEquals("coach", OnboardingDecisions.startTab(OnboardingDecisions.REPLY))
        assertEquals("reply", OnboardingDecisions.startCoachSection(OnboardingDecisions.REPLY))
        assertEquals("coach", OnboardingDecisions.startTab(OnboardingDecisions.PATTERN))
        assertEquals("debrief", OnboardingDecisions.startCoachSection(OnboardingDecisions.PATTERN))
        assertEquals("loop", OnboardingDecisions.startTab(OnboardingDecisions.HABIT))
    }

    @Test
    fun allSixLanguagesAreAvailableInTheWizard() {
        assertEquals(6, AppLanguage.codes.size)
        assertTrue(AppLanguage.codes.containsAll(listOf("en", "ru", "he", "ar", "uk", "ka")))
    }

    @Test
    fun wizardAndPersistenceAreWired() {
        val store = File("src/main/java/com/steadyinthestorm/app/data/Store.kt").readText()
        val app = File("src/main/java/com/steadyinthestorm/app/ui/SteadyApp.kt").readText()
        val wizard = File("src/main/java/com/steadyinthestorm/app/ui/screens/OnboardingWizard.kt").readText()
        assertTrue(store.contains("onboarding_done"))
        assertTrue(store.contains("onboarding_intention"))
        assertTrue(store.contains("fun hasAnyPriorSettings()"))
        assertTrue(app.contains("OnboardingWizard("))
        assertTrue(app.contains("OnboardingDecisions.shouldShow("))
        assertTrue(wizard.contains("AnimatedContent("))
        assertTrue(wizard.contains("CelebrationHalo("))
    }
}
