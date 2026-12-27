package com.marcel.harmoningo.ui

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.marcel.harmoningo.music.Chord
import com.marcel.harmoningo.music.ChordQuality
import com.marcel.harmoningo.music.NoteName
import com.marcel.harmoningo.ui.components.ChordCard
import org.junit.Rule
import org.junit.Test

class PianoKeyboardTest {
    @get:Rule
    val rule = createComposeRule()

    private fun show(root: String, quality: ChordQuality) = rule.setContent {
        ChordCard(Chord(NoteName.parse(root), quality), Modifier.width(328.dp))
    }

    @Test
    fun lightsTheKeysOfC7IncludingTheBlackOne() {
        show("C", ChordQuality.DOMINANT_SEVENTH)
        rule.onNodeWithText("C7").assertIsDisplayed()
        for (midi in listOf(60, 64, 67, 70)) rule.onNodeWithTag("key_$midi").assertIsDisplayed()
        rule.onNodeWithContentDescription("Bb", substring = true).assertIsDisplayed()
        rule.onNodeWithContentDescription("B,", substring = true).assertDoesNotExist()
    }

    @Test
    fun widestChordFitsANarrowPhone() {
        show("B", ChordQuality.MAJOR_SEVENTH)
        for (name in listOf("B,", "D#,", "F#,", "A#,")) {
            rule.onNodeWithContentDescription(name, substring = true).assertIsDisplayed()
        }
    }

    @Test
    fun aNinthOutsideTheFirstOctaveIsVisibleToo() {
        show("B", ChordQuality.ADDED_NINTH)
        for (midi in listOf(71, 75, 78, 85)) rule.onNodeWithTag("key_$midi").assertIsDisplayed()
    }
}
