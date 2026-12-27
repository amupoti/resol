package com.amupoti.resol.music

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Expected notes and chords are written by hand, never computed. */
class AdvancedTheoryTest {
    private fun note(text: String) = NoteName.parse(text)
    private fun key(tonic: String, minor: Boolean = false) = TonalContext(note(tonic), minor)
    private fun chords(tonic: String, pattern: String, minor: Boolean = false) =
        RomanNumerals.chords(key(tonic, minor), pattern).joinToString(" ") { it.symbol }
    private fun names(chord: Chord) = ChordBuilder.names(chord).joinToString(" ")

    @Test
    fun theCircleClosesInBothDirections() {
        assertEquals("C G D A E B F# Db Ab Eb Bb F", CircleOfFifths.KEYS.joinToString(" "))
        assertEquals("F#/Gb", CircleOfFifths.LABELS[6])
        assertEquals(0, CircleOfFifths.move(11, 1))
        assertEquals(11, CircleOfFifths.move(0, -1))
        for (position in 0..11) {
            val scale = TonalContext(CircleOfFifths.KEYS[position]).scale
            assertEquals(CircleOfFifths.signature(position), scale.sumOf { it.accidental })
            val next = CircleOfFifths.KEYS[CircleOfFifths.move(position, 1)]
            assertEquals((CircleOfFifths.KEYS[position].pitchClass + 7) % 12, next.pitchClass)
        }
    }

    @Test
    fun minorKeysAndTheirRelatives() {
        assertEquals("A B C D E F G", key("A", true).scale.joinToString(" "))
        assertEquals("C D Eb F G Ab Bb", key("C", true).scale.joinToString(" "))
        assertEquals("Am Bdim C Dm Em F G", key("A", true).triads.joinToString(" ") { it.symbol })
        assertEquals("i ii° III iv v VI VII", key("E", true).run { triads.joinToString(" ") { roman(it)!! } })
        assertEquals("Em7 F#m7b5 Gmaj7 Am7 Bm7 Cmaj7 D7", key("E", true).sevenths.joinToString(" ") { it.symbol })
        val pairs = mapOf("C" to "A", "G" to "E", "D" to "B", "F" to "D", "Bb" to "G", "Eb" to "C", "A" to "F#")
        pairs.forEach { (major, minor) ->
            assertEquals(key(minor, true), key(major).relative)
            assertEquals(key(major), key(minor, true).relative)
        }
    }

    @Test
    fun diatonicPatternsInOtherKeys() {
        assertEquals("C F Bdim Em Am Dm G C", chords("C", "I IV vii° iii vi ii V I"))
        assertEquals("G Em Am D", chords("G", "I vi ii V"))
        assertEquals("Gm Ebmaj7 Bb/D", chords("Bb", "vi IVmaj7 I6"))
        assertEquals("Bm7b5 E7 Am", chords("A", "iiø7 V7 i", minor = true))
        assertEquals("Am Dm Em E Am", chords("A", "i iv v V i", minor = true))
        assertEquals("G#dim7", chords("A", "vii°7", minor = true))
    }

    @Test
    fun secondaryDominantsAndTheirRelatives() {
        assertEquals("C A7 Dm G7 C", chords("C", "I V7/ii ii V7 I"))
        assertEquals("D7 E7 B7 C7", chords("C", "V7/V V7/vi V7/iii V7/IV"))
        assertEquals("Em7b5 A7 Gm7 C7 Bm7b5 E7", chords("C", "iiø7/ii V7/ii ii7/IV V7/IV iiø7/vi V7/vi"))
        assertEquals("C#dim7 F#dim7 G#dim7", chords("C", "vii°7/ii vii°7/V vii°7/vi"))
        assertEquals("C# E G Bb", names(RomanNumerals.chord(key("C"), "vii°7/ii")))
        assertEquals("B7 Em A7 D", chords("D", "V7/ii ii V7 I"))
    }

    @Test
    fun borrowedAndChromaticChords() {
        assertEquals("C F Fm C", chords("C", "I IV iv I"))
        assertEquals("Bb Ab Eb", chords("C", "bVII bVI bIII"))
        assertEquals("C Bb Gm F#m A", chords("D", "bVII bVI iv iii V"))
        assertEquals("E A Eb Ab", chords("C", "III VI bIII bVI"))
        assertEquals("Bb/D", chords("A", "bII6", minor = true))
        assertEquals("F(#6)", chords("A", "+6", minor = true))
        assertEquals("F A C D#", names(RomanNumerals.chord(key("A", true), "+6")))
        assertEquals("Ab C Eb F#", names(RomanNumerals.chord(key("C"), "+6")))
    }

    @Test
    fun modulationsAndPivots() {
        assertEquals("C Am D7 G Am D7 G", chords("C", "I vi=ii V7/V V ii/V V7/V V"))
        assertEquals("C Eb7 Ab Ab(#6) G7 C", chords("C", "I V7/bVI bVI +6 V7 I"))
        assertEquals("D A7 D Db Ab7", chords("C", "II V7/II II bII V7/bII"))
        assertEquals("vi = ii", RomanNumerals.shown("vi=ii"))
        assertEquals("V7", RomanNumerals.shown("V7^1"))
    }

    @Test
    fun jazzChords() {
        assertEquals("Dm7 Db7 Cmaj7", chords("C", "ii7 subV7 Imaj7"))
        assertEquals("Dm9 G13 Cmaj9 G7b9", chords("C", "ii9 V13 Imaj9 V7b9"))
        assertEquals("Fm7 Bb7 C#dim7 D#dim7", chords("C", "iv7 bVII7 #i°7 #ii°7"))
        assertEquals("G B D F A E", names(RomanNumerals.chord(key("C"), "V13")))
        assertEquals("G B D F Ab", names(RomanNumerals.chord(key("C"), "V7b9")))
        assertEquals("Db F Ab Cb", names(RomanNumerals.chord(key("C"), "subV7")))
        assertEquals("D F A C E", names(RomanNumerals.chord(key("C"), "ii9")))
    }

    @Test
    fun aPedalSoundsBelowTheWholeChord() {
        val chord = RomanNumerals.chord(key("C"), "V7^1")
        assertEquals("G7/C", chord.symbol)
        assertEquals("C G B D F", names(chord))
        assertEquals(ChordBuilder.build(chord).map { it.note.midi }.sorted(), ChordBuilder.build(chord).map { it.note.midi })
        val high = ChordBuilder.build(RomanNumerals.chord(key("F"), "V^1"))
        assertEquals("F C E G", high.joinToString(" ") { "${it.note.name}" })
        assertEquals(high.map { it.note.midi }.sorted(), high.map { it.note.midi })
        assertEquals("4", high.first().interval.label)
    }

    @Test
    fun everyVoicingFitsAndKeepsWhatDefinesTheChord() {
        val pattern = "ii9 V13 Imaj9 V7b9 subV7 bVII7 I IV^1 V7^1 +6 bII6"
        for (tonic in listOf("C", "G", "D", "F", "Bb")) {
            Voicing.progression(RomanNumerals.chords(key(tonic), pattern)).forEach { notes ->
                assertEquals(4, notes.size)
                assertEquals(notes.map { it.midi }.sorted(), notes.map { it.midi })
                assert(notes[0].midi in Voicing.WIDE_RANGE && notes.drop(1).all { it.midi in Voicing.RANGE }) { "$tonic $notes" }
            }
        }
        val dominant = Voicing.progression(RomanNumerals.chords(key("C"), "V13")).single()
        assertEquals(setOf("G", "B", "F", "E"), dominant.map { "${it.name}" }.toSet())
        val altered = Voicing.progression(RomanNumerals.chords(key("C"), "ii7 V7alt Imaj7"))
        assertEquals(setOf("G", "B", "F", "A#", "Eb"), altered[1].map { "${it.name}" }.toSet())
        assertEquals(listOf(4, 5, 4), altered.map { it.size })
        val pedal = Voicing.progression(RomanNumerals.chords(key("C"), "V7^1")).single()
        assertEquals(setOf("C", "G", "B", "F"), pedal.map { "${it.name}" }.toSet())
    }

    @Test
    fun scalesAndModes() {
        val expected = mapOf(
            Scale.HARMONIC_MINOR to ("A" to "A B C D E F G#"), Scale.MELODIC_MINOR to ("A" to "A B C D E F# G#"),
            Scale.DORIAN to ("D" to "D E F G A B C"), Scale.PHRYGIAN to ("E" to "E F G A B C D"),
            Scale.LYDIAN to ("F" to "F G A B C D E"), Scale.MIXOLYDIAN to ("G" to "G A B C D E F"),
        )
        expected.forEach { (scale, example) ->
            assertEquals(example.second, scale.names(note(example.first)).joinToString(" "))
        }
        val colours = mapOf(Scale.DORIAN to "B", Scale.PHRYGIAN to "F", Scale.LYDIAN to "B", Scale.MIXOLYDIAN to "F")
        colours.forEach { (scale, colour) ->
            assertEquals(colour, "${scale.names(note(expected.getValue(scale).first))[scale.degree - 1]}")
        }
    }

    @Test
    fun theShortestWayToTheNextChord() {
        val key = key("C")
        val toF = VoiceLeading.nearest(key.triad(1), key.triad(4))!!
        assertEquals("F/C", toF.chord.symbol)
        assertEquals("C F A", toF.to.joinToString(" ") { "${it.name}" })
        assertEquals(3, toF.semitones)
        assertEquals("G/B", VoiceLeading.nearest(key.triad(1), key.triad(5))!!.chord.symbol)
        assertEquals("Am/C", VoiceLeading.nearest(key.triad(1), key.triad(6))!!.chord.symbol)
        assertEquals(emptyList<NoteName>(), VoiceLeading.common(key.triad(4), key.triad(5)))
        val chords = key.triads
        for (from in chords) for (to in chords - from) {
            val all = VoiceLeading.connections(from, to)
            val tied = all[0].semitones == all[1].semitones
            if (tied) assertNull(VoiceLeading.nearest(from, to))
        }
    }
}
