package com.amupoti.resol.ui

import androidx.compose.runtime.getValue
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.Locales
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.then
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amupoti.resol.learning.DictationStep
import com.amupoti.resol.learning.LearningProgress
import com.amupoti.resol.learning.LessonId
import com.amupoti.resol.learning.LessonProgress
import com.amupoti.resol.learning.PracticeMode
import com.amupoti.resol.model.ThemePreference
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DictationTest {
    @get:Rule
    val rule = createComposeRule()

    private val player = SilentPlayer()
    private var opened: LessonId? = null

    private fun show(vararg done: LessonId, fontScale: Float = 1f): DictationViewModel {
        val repository = temporaryRepository(
            LearningProgress(lessons = done.associate { it.name to LessonProgress(timesCompleted = 1) }),
        )
        val viewModel = DictationViewModel(player, repository, Random(5))
        rule.setContent {
            DeviceConfigurationOverride(
                DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 720.dp)) then
                    DeviceConfigurationOverride.Locales(LocaleList("ca")) then
                    DeviceConfigurationOverride.FontScale(fontScale),
            ) {
                AppTheme(ThemePreference.DARK) {
                    val dictation by viewModel.state.collectAsStateWithLifecycle()
                    val open = dictation
                    if (open == null) {
                        LearningHomeScreen(
                            repository, PracticeMode.SOUND, {}, { id, _ -> opened = id }, {},
                            onOpenDictation = viewModel::open,
                        )
                    } else {
                        DictationScreen(open, viewModel)
                    }
                }
            }
        }
        return viewModel
    }

    private fun main() = rule.onNodeWithTag("dictation_main")

    private fun answer(viewModel: DictationViewModel, wrongAt: Int? = null) {
        val dictation = viewModel.state.value!!.dictation!!
        dictation.solution.forEachIndexed { index, offer ->
            val chosen = if (index == wrongAt) (offer + 1) % dictation.offers.size else offer
            rule.onNodeWithTag("offer_$chosen").performScrollTo().performClick()
        }
        main().performClick()
    }

    @Test
    fun withoutTheChordsOfAKeyItLeadsToTheirLesson() {
        show(LessonId.A01)
        rule.onNodeWithTag("dictation").performScrollTo().performClick()
        assertEquals(LessonId.B02, opened)
    }

    @Test
    fun aMistakeIsHeardAndCorrectedInItsPlace() {
        val viewModel = show(LessonId.B02)
        rule.onNodeWithTag("dictation").performScrollTo().performClick()
        assertTrue("nothing sounds before starting", player.requests.isEmpty())
        main().performClick()
        val dictation = viewModel.state.value!!.dictation!!
        assertEquals(dictation.reference.single(), player.requests.single().first())
        assertEquals(dictation.sound, player.requests.single().drop(2))
        main().assertIsNotEnabled()
        answer(viewModel, wrongAt = 1)
        assertEquals(setOf(1), viewModel.state.value!!.wrong)
        main().assertIsNotEnabled()
        rule.onNodeWithTag("play_answer").performScrollTo().performClick()
        assertTrue(player.requests.last() != dictation.sound)
        rule.onNodeWithTag("play_dictation").performScrollTo().performClick()
        assertEquals(dictation.sound, player.requests.last())
        rule.onNodeWithTag("offer_${dictation.solution[1]}").performClick()
        main().assertIsEnabled().performClick()
        rule.onNodeWithTag("dictation_message").assertTextEquals("Correcte!")
        rule.onNodeWithTag("dictation_score").assertTextEquals("A la primera: 0 de 1")
    }

    @Test
    fun threeInARowBringNewChords() {
        val viewModel = show(LessonId.B02)
        rule.onNodeWithTag("dictation").performScrollTo().performClick()
        main().performClick()
        repeat(3) {
            assertEquals(DictationStep.PRIMARY, viewModel.state.value!!.step)
            answer(viewModel)
            assertTrue(viewModel.state.value!!.solved)
            if (it == 2) {
                rule.onNodeWithTag("dictation_message").assertTextContains("Ja domines", substring = true)
            }
            main().performClick()
        }
        assertEquals(DictationStep.WITH_SIXTH, viewModel.state.value!!.step)
        rule.runOnIdle { viewModel.close() }
        assertNull(viewModel.state.value)
        rule.onNodeWithTag("dictation").assertTextContains("I  IV  V  vi")
    }

    @Test
    fun theLongestOffersFitWithVeryLargeTextAndTheSolutionCanBeSeen() {
        val viewModel = show(*LessonId.entries.toTypedArray(), fontScale = 2f)
        rule.onNodeWithTag("dictation").performScrollTo().performClick()
        rule.onNodeWithTag("step_APPLIED_ALL").performScrollTo().performClick()
        main().performClick()
        rule.onNodeWithTag("play_dictation").performScrollTo().assertIsDisplayed()
        answer(viewModel, wrongAt = 0)
        rule.onNodeWithTag("show_solution").assertIsDisplayed().performClick()
        assertTrue(viewModel.state.value!!.shown)
        main().assertIsDisplayed().performClick()
        assertEquals(DictationStep.APPLIED_ALL, viewModel.state.value!!.step)
    }
}
