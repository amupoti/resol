package com.marcel.harmoningo.music

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/** Expected notes are written by hand from the plan's table, never computed. */
class ChordBuilderTest {
    private fun assertChord(root: String, quality: ChordQuality, symbol: String, notes: String) {
        val chord = Chord(NoteName.parse(root), quality)
        assertEquals(symbol, chord.symbol)
        assertEquals(symbol, notes.split(" "), ChordBuilder.names(chord))
    }

    @Test
    fun buildsTheReferenceChordsOnC() {
        assertChord("C", ChordQuality.MAJOR, "C", "C E G")
        assertChord("C", ChordQuality.MINOR, "Cm", "C Eb G")
        assertChord("C", ChordQuality.DOMINANT_SEVENTH, "C7", "C E G Bb")
        assertChord("C", ChordQuality.MAJOR_SEVENTH, "Cmaj7", "C E G B")
    }

    @Test
    fun spellsOtherRootsByLetter() {
        assertChord("D", ChordQuality.MAJOR, "D", "D F# A")
        assertChord("F", ChordQuality.MINOR, "Fm", "F Ab C")
        assertChord("Bb", ChordQuality.DOMINANT_SEVENTH, "Bb7", "Bb D F Ab")
        assertChord("A", ChordQuality.MAJOR_SEVENTH, "Amaj7", "A C# E G#")
        assertChord("Eb", ChordQuality.MAJOR_SEVENTH, "Ebmaj7", "Eb G Bb D")
        assertChord("G#", ChordQuality.MAJOR, "G#", "G# B# D#")
        assertChord("Gb", ChordQuality.MINOR, "Gbm", "Gb Bbb Db")
    }

    @Test
    fun formulasDifferOnlyInTheSeventh() {
        assertEquals("1 – 3 – 5 – b7", ChordQuality.DOMINANT_SEVENTH.formula)
        assertEquals("1 – 3 – 5 – 7", ChordQuality.MAJOR_SEVENTH.formula)
        assertEquals("1 – b3 – 5", ChordQuality.MINOR.formula)
    }

    @Test
    fun keepsOctavesAscendingAcrossC() {
        val tones = ChordBuilder.build(Chord(NoteName.parse("B"), ChordQuality.MAJOR_SEVENTH))
        assertEquals(listOf(71, 75, 78, 82), tones.map { it.note.midi })
        assertEquals(listOf(4, 5, 5, 5), tones.map { it.note.octave })
    }

    @Test
    fun separatesNamePitchClassAndOctave() {
        assertEquals(1, NoteName.parse("C#").pitchClass)
        assertEquals(1, NoteName.parse("Db").pitchClass)
        assertEquals(60, Note(NoteName.parse("C"), 4).midi)
        assertEquals(59, Note(NoteName.parse("Cb"), 4).midi)
        assertEquals(60, Note(NoteName.parse("B#"), 3).midi)
        assertEquals(440.0, Note(NoteName.parse("A"), 4).frequency, 1e-9)
        assertEquals(261.6256, Note(NoteName.parse("C"), 4).frequency, 1e-3)
        assertThrows(IllegalArgumentException::class.java) { NoteName.parse("Hb") }
        assertThrows(IllegalArgumentException::class.java) { NoteName.parse("C#b") }
    }
}
