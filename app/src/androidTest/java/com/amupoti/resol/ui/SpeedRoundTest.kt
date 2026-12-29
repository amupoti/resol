package com.amupoti.resol.ui

import androidx.compose.runtime.getValue
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.Locales
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.then
import androidx.compose.ui.text.intl.LocaleList
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amupoti.resol.learning.LearningProgress
import com.amupoti.resol.learning.LessonId
import com.amupoti.resol.learning.LessonProgress
import com.amupoti.resol.learning.PracticeMode
import com.amupoti.resol.model.ThemePreference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class SpeedRoundTest {
    @get:Rule
    val rule = createComposeRule()

    private val repository = temporaryRepository(
        LearningProgress(lessons = mapOf(LessonId.A01.name to LessonProgress(timesCompleted = 1))),
    )
    private val viewModel = SpeedRoundViewModel(repository)

    private fun show(fontScale: Float = 1f) = rule.setContent {
        DeviceConfigurationOverride(
            DeviceConfigurationOverride.Locales(LocaleList("ca")) then
                DeviceConfigurationOverride.FontScale(fontScale),
        ) {
            AppTheme(ThemePreference.DARK) {
                val round by viewModel.state.collectAsStateWithLifecycle()
                val open = round
                if (open == null) {
                    LearningHomeScreen(
                        repository, PracticeMode.SILENT, {}, { _, _ -> }, {}, onOpenRound = viewModel::open,
                    )
                } else {
                    SpeedRoundScreen(open, viewModel)
                }
            }
        }
    }

    private fun start() {
        rule.onNodeWithTag("round").performClick()
        rule.onNodeWithTag("round_kinds").assertTextEquals("C  ·  Cm")
        // From here on time only goes by when the test says so.
        rule.mainClock.autoAdvance = false
        rule.onNodeWithTag("round_start").performClick()
        rule.mainClock.advanceTimeBy(100)
    }

    private fun answer(right: Boolean) {
        val question = viewModel.state.value!!.question!!
        val option = if (right) question.correct else (question.correct + 1) % question.options.size
        rule.onNodeWithTag("option_$option").performClick()
        rule.mainClock.advanceTimeBy(if (right) 400 else 1700)
    }

    @Test
    fun aWholeRoundSetsARecord() {
        show()
        start()
        repeat(4) { answer(right = true) }
        answer(right = false)
        rule.onNodeWithTag("round_right").assertTextEquals("Encerts: 4")
        rule.onNodeWithText("Nivell 2").assertIsDisplayed()
        assertEquals(LessonId.A01.name, repository.progress.value.lessons.keys.single())
        rule.mainClock.advanceTimeBy(61_000)
        rule.mainClock.autoAdvance = true
        rule.onNodeWithText("Nou rècord!").assertIsDisplayed()
        rule.onNodeWithTag("round_start").assertIsDisplayed()
        assertEquals(4, repository.progress.value.bestRound(2))
        assertEquals("a round does not change what is learned", 0, repository.progress.value.skills.size)
        rule.onNodeWithText("Torna a les lliçons").performClick()
        rule.onNodeWithText("El teu rècord amb aquests acords: 4").assertIsDisplayed()
    }

    @Test
    fun theClockStopsWithoutFramesAndLeavingKeepsNothing() {
        show(fontScale = 2f)
        start()
        rule.onNodeWithTag("round_symbol").assertIsDisplayed()
        rule.onNodeWithTag("option_0").assertIsDisplayed()
        val before = viewModel.state.value!!.remainingMs
        Thread.sleep(300)
        assertEquals(before, viewModel.state.value!!.remainingMs)
        assertNotNull(viewModel.state.value!!.question)
        rule.runOnIdle { viewModel.close() }
        assertNull(viewModel.state.value)
        assertEquals(0, repository.progress.value.bestRound(2))
    }
}
