package com.marcel.harmoningo.ui

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.marcel.harmoningo.ui.components.KeyMark
import com.marcel.harmoningo.ui.components.MarkedKey
import com.marcel.harmoningo.ui.components.PianoKeyboard
import com.marcel.harmoningo.ui.components.PianoLayout
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class PianoAnswerTest {
    @get:Rule
    val rule = createComposeRule()

    @Before
    fun show() = rule.setContent {
        var keys by remember { mutableStateOf(emptySet<Int>()) }
        PianoKeyboard(
            range = 60..83,
            marks = keys.associateWith { MarkedKey(KeyMark.SELECTED, PianoLayout.neutralName(it)) },
            modifier = Modifier.width(320.dp),
            onToggle = { keys = if (it in keys) keys - it else keys + it },
        )
    }

    @Test
    fun keysToggleOnAndOff() {
        val black = rule.onNodeWithTag("key_61")
        black.assertIsOff().performClick().assertIsOn().performClick().assertIsOff()
        rule.onNodeWithTag("key_60").assertIsOff()
    }

    @Test
    fun farKeysAreReachableByScrollingAndWideEnough() {
        rule.onNodeWithTag("key_83").performScrollTo().performClick().assertIsOn()
        rule.onNodeWithTag("key_60").assertWidthIsAtLeast(48.dp)
        rule.onNodeWithTag("key_61").assertWidthIsAtLeast(32.dp).assertHeightIsAtLeast(48.dp)
    }
}
