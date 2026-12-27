package com.marcel.harmoningo.ui

import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marcel.harmoningo.learning.LearningProgress
import com.marcel.harmoningo.learning.LessonId
import com.marcel.harmoningo.learning.LessonSession
import com.marcel.harmoningo.music.Voicing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class ProgressionPlaybackTest {
    @get:Rule
    val rule = createComposeRule()

    private val player = SilentPlayer()

    private fun openScale(): LessonViewModel {
        val saved = LessonSession.start(LessonId.B02, 3).save()
        val viewModel = LessonViewModel(player, temporaryRepository(LearningProgress(session = saved)))
        viewModel.open(LessonId.B02)
        rule.setContent {
            val ui by viewModel.state.collectAsStateWithLifecycle()
            ui?.let { LessonScreen(it, viewModel) {} }
        }
        return viewModel
    }

    @Test
    fun theSoundingChordIsTheOneShown() {
        openScale()
        rule.onNodeWithTag("play_progression").performScrollTo().performClick()
        val steps = player.requests.single()
        assertEquals(7, steps.size)
        for (step in listOf(0, 4, 6)) {
            player.playingStep.value = step
            rule.onNodeWithTag("chord_$step").assertIsSelected()
            for (note in steps[step].notes) rule.onNodeWithTag("key_${note.midi}").assertExists()
        }
        rule.onNodeWithTag("chord_4").assertTextContains("V").assertTextContains("G")
        // While it plays, the same button stops it.
        rule.onNodeWithTag("play_progression").performScrollTo().performClick()
        assertEquals(1, player.requests.size)
        assertNull(player.playingStep.value)
        rule.onNodeWithTag("play_progression").performClick()
        assertEquals(2, player.requests.size)
    }

    @Test
    fun touchingAChordShowsItInSilenceAndLeavingStopsTheSound() {
        val viewModel = openScale()
        player.playingStep.value = 0
        rule.onNodeWithTag("chord_3").performScrollTo().performClick()
        rule.onNodeWithTag("chord_3").assertIsSelected()
        assertNull(player.playingStep.value)
        assertEquals(0, player.requests.size)
        assertEquals(24, Voicing.RANGE.count())
        player.playingStep.value = 2
        rule.runOnIdle { viewModel.close() }
        assertNull(player.playingStep.value)
    }
}
