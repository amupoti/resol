package com.marcel.harmoningo.ui

import com.marcel.harmoningo.ui.components.PianoLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PianoLayoutTest {
    @Test
    fun oneOctaveHasSevenWhiteKeys() {
        assertEquals(listOf(60, 62, 64, 65, 67, 69, 71), PianoLayout.whiteKeys(60..71))
    }

    @Test
    fun blackKeysSitBetweenTheirNeighbours() {
        assertEquals(1, PianoLayout.whitesBefore(61, 60..71))
        assertEquals(4, PianoLayout.whitesBefore(66, 60..71))
    }

    @Test
    fun rangeNeverCutsANoteAndStartsAndEndsOnWhiteKeys() {
        assertEquals(60..71, PianoLayout.rangeFor(listOf(60, 64, 67, 70)))
        assertEquals(65..83, PianoLayout.rangeFor(listOf(71, 75, 78, 82)))
        for (low in 55..75) {
            val range = PianoLayout.rangeFor(listOf(low, low + 14))
            assertTrue(low in range && low + 14 in range)
            assertTrue(PianoLayout.isWhite(range.first) && PianoLayout.isWhite(range.last))
        }
    }
}
