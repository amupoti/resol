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
    fun buildsMinorSeventhDiminishedAndAugmented() {
        assertChord("C", ChordQuality.MINOR_SEVENTH, "Cm7", "C Eb G Bb")
        assertChord("D", ChordQuality.MINOR_SEVENTH, "Dm7", "D F A C")
        assertChord("B", ChordQuality.DIMINISHED, "Bdim", "B D F")
        assertChord("C", ChordQuality.DIMINISHED, "Cdim", "C Eb Gb")
        assertChord("B", ChordQuality.HALF_DIMINISHED, "Bm7b5", "B D F A")
        assertChord("F#", ChordQuality.HALF_DIMINISHED, "F#m7b5", "F# A C E")
        assertChord("B", ChordQuality.DIMINISHED_SEVENTH, "Bdim7", "B D F Ab")
        assertChord("C", ChordQuality.DIMINISHED_SEVENTH, "Cdim7", "C Eb Gb Bbb")
        // The raised fifth of C is G#, not Ab, although it is the same key.
        assertChord("C", ChordQuality.AUGMENTED, "Caug", "C E G#")
        assertChord("F", ChordQuality.AUGMENTED, "Faug", "F A C#")
        assertEquals("1 – b3 – b5 – bb7", ChordQuality.DIMINISHED_SEVENTH.formula)
        assertEquals("1 – b3 – b5 – b7", ChordQuality.HALF_DIMINISHED.formula)
        assertEquals("1 – 3 – #5", ChordQuality.AUGMENTED.formula)
    }

    @Test
    fun suspensionsReplaceTheThirdAndAdd9KeepsIt() {
        assertChord("C", ChordQuality.SUSPENDED_SECOND, "Csus2", "C D G")
        assertChord("C", ChordQuality.SUSPENDED_FOURTH, "Csus4", "C F G")
        assertChord("A", ChordQuality.SUSPENDED_FOURTH, "Asus4", "A D E")
        assertChord("C", ChordQuality.ADDED_NINTH, "Cadd9", "C E G D")
        assertChord("D", ChordQuality.ADDED_NINTH, "Dadd9", "D F# A E")
        val ninth = ChordBuilder.build(Chord(NoteName.parse("C"), ChordQuality.ADDED_NINTH)).last()
        assertEquals("a ninth is one octave above the second", 74, ninth.note.midi)
        assertEquals("1 – 3 – 5 – 9", ChordQuality.ADDED_NINTH.formula)
    }

    @Test
    fun inversionsKeepTheNotesAndChangeTheBass() {
        val c = NoteName.parse("C")
        val first = Chord(c, ChordQuality.MAJOR, NoteName.parse("E"))
        assertEquals("C/E", first.symbol)
        assertEquals(listOf(64, 67, 72), ChordBuilder.build(first).map { it.note.midi })
        assertEquals(listOf("3", "5", "1"), ChordBuilder.build(first).map { it.interval.label })
        val second = Chord(c, ChordQuality.MINOR, NoteName.parse("G"))
        assertEquals("Cm/G", second.symbol)
        assertEquals(listOf(67, 72, 75), ChordBuilder.build(second).map { it.note.midi })
        assertThrows(IllegalArgumentException::class.java) {
            ChordBuilder.build(Chord(c, ChordQuality.MAJOR, NoteName.parse("D")))
        }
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
