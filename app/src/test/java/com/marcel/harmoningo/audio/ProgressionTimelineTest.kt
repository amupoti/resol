package com.marcel.harmoningo.audio

import com.marcel.harmoningo.music.Chord
import com.marcel.harmoningo.music.ChordBuilder
import com.marcel.harmoningo.music.ChordQuality
import com.marcel.harmoningo.music.NoteName
import com.marcel.harmoningo.music.TonalContext
import com.marcel.harmoningo.music.Voicing
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionTimelineTest {
    private val c = TonalContext(NoteName.parse("C"))
    private val cadence = listOf(c.triad(1), c.seventh(2), c.seventh(5), c.triad(1))

    @Test
    fun everyChordFitsTheKeyboardWithItsRootInTheBass() {
        val roots = listOf("C", "Db", "D", "Eb", "E", "F", "F#", "G", "Ab", "A", "Bb", "B")
        for (root in roots) for (quality in ChordQuality.entries) {
            if (quality == ChordQuality.ADDED_NINTH) continue
            val chord = Chord(NoteName.parse(root), quality)
            val notes = Voicing.progression(listOf(chord)).single()
            assertTrue(chord.symbol, notes.all { it.midi in Voicing.RANGE })
            assertEquals(chord.symbol, notes.sortedBy { it.midi }, notes)
            assertEquals(chord.root, notes.first().name)
            // Larger chords leave out notes on purpose; see AdvancedTheoryTest.
            if (quality.intervals.size > 4) continue
            assertEquals(chord.symbol, ChordBuilder.names(chord).toSet(), notes.map { "${it.name}" }.toSet())
        }
    }

    @Test
    fun upperVoicesMoveLittleBetweenChords() {
        Voicing.progression(cadence).zipWithNext { a, b ->
            for (voice in 1..3) assertTrue(abs(a[voice].midi - b[voice].midi) <= 5)
        }
    }

    @Test
    fun oneStepForEachChord() {
        val steps = ProgressionTimeline.steps(cadence)
        assertEquals(Voicing.progression(cadence), steps.map { it.notes })
        assertTrue(steps.last().durationMs > steps.first().durationMs)
    }

    @Test
    fun aQuestionSetsTheKeyFirstAndThenWaits() {
        val steps = ProgressionTimeline.question(cadence, listOf(c.triad(4)))
        assertEquals(listOf(4), steps.indices.filter { steps[it].notes.isEmpty() })
        assertEquals("F", steps.last().notes.first().name.toString())
        val samples = NoteSynthesizer.render(steps)
        val silence = steps.take(4).sumOf { NoteSynthesizer.frames(it.durationMs) }
        assertTrue((silence until silence + 1000).all { samples[it].toInt() == 0 })
    }
}
