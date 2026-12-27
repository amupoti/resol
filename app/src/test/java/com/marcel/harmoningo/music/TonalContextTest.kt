package com.marcel.harmoningo.music

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Reference tables written by hand, not produced by the code under test. */
class TonalContextTest {
    private fun key(tonic: String) = TonalContext(NoteName.parse(tonic))
    private fun assertKey(tonic: String, scale: String, triads: String) {
        assertEquals(scale, key(tonic).scale.joinToString(" "))
        assertEquals(triads, key(tonic).triads.joinToString(" ") { it.symbol })
    }

    @Test
    fun scalesAndTriadsOfSevenKeys() {
        assertKey("C", "C D E F G A B", "C Dm Em F G Am Bdim")
        assertKey("G", "G A B C D E F#", "G Am Bm C D Em F#dim")
        assertKey("D", "D E F# G A B C#", "D Em F#m G A Bm C#dim")
        assertKey("A", "A B C# D E F# G#", "A Bm C#m D E F#m G#dim")
        assertKey("F", "F G A Bb C D E", "F Gm Am Bb C Dm Edim")
        assertKey("Bb", "Bb C D Eb F G A", "Bb Cm Dm Eb F Gm Adim")
        assertKey("Eb", "Eb F G Ab Bb C D", "Eb Fm Gm Ab Bb Cm Ddim")
    }

    @Test
    fun seventhsAndRomanNumerals() {
        val g = key("G")
        assertEquals(
            "Gmaj7 Am7 Bm7 Cmaj7 D7 Em7 F#m7b5",
            g.sevenths.joinToString(" ") { it.symbol },
        )
        assertEquals("I ii iii IV V vi vii°", g.triads.joinToString(" ") { g.roman(it)!! })
        assertEquals(
            "Imaj7 ii7 iii7 IVmaj7 V7 vi7 viiø7",
            g.sevenths.joinToString(" ") { g.roman(it)!! },
        )
    }

    @Test
    fun theDominantOfTheDominantInSevenKeys() {
        val expected = mapOf(
            "C" to ("D7" to "F#"), "G" to ("A7" to "C#"), "D" to ("E7" to "G#"), "A" to ("B7" to "D#"),
            "F" to ("G7" to "B"), "Bb" to ("C7" to "E"), "Eb" to ("F7" to "A"),
        )
        expected.forEach { (tonic, answer) ->
            val chord = key(tonic).secondaryDominant
            assertEquals(answer.first, chord.symbol)
            assertEquals("V7/V", key(tonic).roman(chord))
            val foreign = ChordBuilder.build(chord).map { it.note.name } - key(tonic).scale.toSet()
            assertEquals(listOf(answer.second), foreign.map { "$it" })
            assertEquals(HarmonicFunction.SECONDARY_DOMINANT, key(tonic).function(chord))
        }
        val dMajor = Chord(NoteName.parse("D"), ChordQuality.MAJOR)
        assertEquals("V/V", key("C").roman(dMajor))
        assertEquals("V", key("G").roman(dMajor))
        assertEquals(HarmonicFunction.PREDOMINANT, key("C").function(key("C").seventh(2)))
    }

    @Test
    fun theSameChordHasAnotherDegreeInAnotherKey() {
        val chord = Chord(NoteName.parse("G"), ChordQuality.MAJOR)
        assertEquals(listOf("V", "I", "IV"), listOf("C", "G", "D").map { key(it).roman(chord) })
        assertEquals("V/V", key("F").roman(chord))
        assertNull(key("Eb").roman(chord))
        assertNull(key("C").degreeOf(NoteName.parse("F#")))
    }
}
