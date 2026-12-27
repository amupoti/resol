package com.marcel.harmoningo.audio

import com.marcel.harmoningo.music.Note
import com.marcel.harmoningo.music.NoteName
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteSynthesizerTest {
    private fun note(name: String, octave: Int = 4) = Note(NoteName.parse(name), octave)

    private fun energy(samples: ShortArray, frequency: Double): Double {
        var re = 0.0
        var im = 0.0
        samples.forEachIndexed { i, s ->
            val angle = 2 * PI * frequency * i / NoteSynthesizer.SAMPLE_RATE
            re += s * cos(angle)
            im += s * sin(angle)
        }
        return hypot(re, im) / samples.size
    }

    @Test
    fun durationMatchesTheRequestedSteps() {
        val samples = NoteSynthesizer.render(NoteSynthesizer.arpeggio(listOf(note("C"), note("E"))))
        assertEquals(44_100 * (480 + 480 + 2000) / 1000, samples.size)
    }

    @Test
    fun soundsTheChordNotesAndNotTheirNeighbours() {
        val samples = NoteSynthesizer.render(
            NoteSynthesizer.chord(listOf(note("C"), note("E"), note("G"), note("Bb")), 1000),
        )
        // Reference frequencies in equal temperament, A4 = 440 Hz.
        for (present in listOf(261.63, 329.63, 392.00, 466.16)) {
            assertTrue("$present Hz", energy(samples, present) > 300)
        }
        for (absent in listOf(277.18, 349.23, 493.88)) {
            assertTrue("$absent Hz", energy(samples, absent) < 100)
        }
    }

    @Test
    fun fiveVoicesDoNotSaturateAndEdgesAreSilent() {
        val samples = NoteSynthesizer.render(
            NoteSynthesizer.chord(listOf("C", "E", "G", "B", "D").map { note(it) }),
        )
        val peak = samples.maxOf { abs(it.toInt()) }
        assertTrue("peak $peak", peak in 6_000..32_000)
        assertEquals(0, samples.first().toInt())
        assertTrue(abs(samples.last().toInt()) < 50)
    }

    @Test
    fun isDeterministic() {
        val steps = NoteSynthesizer.chord(listOf(note("A")), 200)
        assertArrayEquals(NoteSynthesizer.render(steps), NoteSynthesizer.render(steps))
    }
}
