package com.marcel.harmoningo.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.marcel.harmoningo.R
import com.marcel.harmoningo.learning.CirclePrompt
import com.marcel.harmoningo.music.Note
import com.marcel.harmoningo.ui.components.CircleOfFifthsExplorer
import com.marcel.harmoningo.ui.components.CircleOfFifthsPrompt
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CircleOfFifthsTest {
    @get:Rule
    val rule = createComposeRule()

    private val resources = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun touchingAKeyNamesItAndPlaysItsChord() {
        val played = mutableListOf<List<Note>>()
        rule.setContent { CircleOfFifthsExplorer { played += it } }
        for ((position, major, minor) in listOf(Triple(1, "G", "E"), Triple(6, "F#", "D#"), Triple(11, "F", "D"))) {
            rule.onNodeWithTag("circle_$position").performClick().assertIsSelected()
            rule.onNodeWithTag("circle_key").assertTextEquals(resources.getString(R.string.circle_key, major, minor))
        }
        assertEquals(listOf("G B D", "F# A# C#", "F A C"), played.map { notes -> notes.joinToString(" ") { "${it.name}" } })
    }

    @Test
    fun theMissingKeyAppearsOnlyOnceSolved() {
        var solved by mutableStateOf(false)
        rule.setContent { CircleOfFifthsPrompt(CirclePrompt(lit = setOf(0), hidden = 1), solved) }
        rule.onNodeWithContentDescription(resources.getString(R.string.circle_missing)).assertExists()
        rule.onNodeWithContentDescription("G").assertDoesNotExist()
        solved = true
        rule.onNodeWithContentDescription("G").assertExists()
    }
}
