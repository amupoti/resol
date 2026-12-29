package com.amupoti.resol.data

import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.amupoti.resol.MainActivity
import com.amupoti.resol.ReSolApplication
import com.amupoti.resol.learning.LearningProgress
import com.amupoti.resol.model.AppLanguage
import com.amupoti.resol.model.ChordDisplay
import com.amupoti.resol.model.NoteNaming
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class LearningProgressPersistenceTest {
    @get:Rule
    val rule = createEmptyComposeRule()

    private val app = InstrumentationRegistry.getInstrumentation().targetContext
        .applicationContext as ReSolApplication

    @Before
    fun clean() = app.progressRepository.update { LearningProgress() }

    @Test
    fun changingTheLanguageKeepsTheLessonInProgress() {
        val settings = SettingsRepository(app)
        settings.saveLanguage(AppLanguage.CATALAN)
        try {
            ActivityScenario.launch(MainActivity::class.java).use {
                rule.onNodeWithTag("recommended").performScrollTo().performClick()
                rule.onNodeWithTag("primary").performClick()
                rule.onNodeWithTag("option_0").performClick()
                rule.onNodeWithTag("primary").performClick()
                val before = app.progressRepository.progress.value
                rule.onNodeWithContentDescription("Surt de la lliçó").performClick()
                rule.onNodeWithContentDescription("Ajustos").performClick()
                rule.onNodeWithText("English").performClick()
                rule.waitUntil(5_000) {
                    rule.onAllNodesWithText("Settings").fetchSemanticsNodes().isNotEmpty()
                }
                rule.onNodeWithContentDescription("Back to lessons").performClick()
                rule.onNodeWithTag("recommended").performScrollTo().performClick()
                rule.onNodeWithTag("option_0").assertExists()
                // The first option may have been the right one: then the lesson goes on.
                val left = before.session!!
                val solved = left.results.values.single().solved
                val expected = left.copy(index = left.index + if (solved) 1 else 0)
                assertEquals(before.copy(session = expected), app.progressRepository.progress.value)
            }
        } finally {
            settings.saveLanguage(AppLanguage.CATALAN)
        }
    }

    @Test
    fun theNoteNamesChangeAtOnce() {
        val settings = SettingsRepository(app)
        try {
            ActivityScenario.launch(MainActivity::class.java).use {
                rule.onNodeWithContentDescription("Ajustos").performClick()
                rule.onNodeWithTag("naming_SOLFEGE").performScrollTo().performClick()
                rule.onNodeWithContentDescription("Torna a les lliçons").performClick()
                rule.onNodeWithText("Do7 i Domaj7").assertExists()
                assertEquals(NoteNaming.SOLFEGE, settings.noteNaming())
            }
        } finally {
            settings.saveNoteNaming(NoteNaming.LETTERS)
        }
    }

    @Test
    fun theChordsOfTheExplanationsChangeInSettings() {
        val settings = SettingsRepository(app)
        try {
            ActivityScenario.launch(MainActivity::class.java).use {
                rule.onNodeWithContentDescription("Ajustos").performClick()
                rule.onNodeWithTag("display_STAFF").performScrollTo().performClick()
                rule.onNodeWithContentDescription("Torna a les lliçons").performClick()
                rule.onNodeWithTag("recommended").performScrollTo().performClick()
                rule.onAllNodesWithTag("staff").onFirst().assertExists()
                rule.onAllNodesWithTag("piano").assertCountEquals(0)
                assertEquals(ChordDisplay.STAFF, settings.chordDisplay())
            }
        } finally {
            settings.saveChordDisplay(ChordDisplay.BOTH)
        }
    }

    @Test
    fun answersSurviveRotationAndAreOnDisk() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            rule.onNodeWithTag("recommended").performScrollTo().performClick()
            rule.onNodeWithTag("primary").performClick()
            rule.onNodeWithTag("option_0").performClick()
            rule.onNodeWithTag("primary").performClick()
            scenario.recreate()
            rule.onNodeWithTag("option_0").assertExists()

            val memory = app.progressRepository.progress.value
            assertNotNull(memory.session)
            assertEquals(1, memory.skills.values.single().attempts)
            scenario.moveToState(Lifecycle.State.CREATED)
            rule.waitForIdle()
            Thread.sleep(300)
            val disk = LearningProgressStore(File(app.filesDir, "learning_progress.json")).load()
            assertEquals(memory, disk.progress)
            // Closing a stopped activity makes ActivityScenario wait for its 45 s limit.
            scenario.moveToState(Lifecycle.State.RESUMED)
        }
    }
}
