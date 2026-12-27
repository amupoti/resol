package com.marcel.harmoningo.music

/** What a chord does inside a key. The same chord does something else in another key. */
enum class HarmonicFunction { TONIC, PREDOMINANT, DOMINANT, SECONDARY_DOMINANT }

/**
 * A key: its scale, the chords made only of its notes, and their degrees. The scale of a
 * minor key is the natural one; the raised leading tone belongs to the chords that use it.
 */
data class TonalContext(val tonic: NoteName, val minor: Boolean = false) {
    val scale: List<NoteName> = (if (minor) MINOR_SCALE else Interval.MAJOR_SCALE).mapIndexed { index, semitones ->
        Note(tonic, 4).up(Interval(index + 1, semitones)).name
    }

    val triads: List<Chord> = scale.zip(if (minor) MINOR_TRIADS else TRIADS, ::Chord)

    val sevenths: List<Chord> = scale.zip(if (minor) MINOR_SEVENTHS else SEVENTHS, ::Chord)

    fun triad(degree: Int): Chord = triads[degree - 1]

    fun seventh(degree: Int): Chord = sevenths[degree - 1]

    /** 1 to 7, or null when the note is not in the scale. */
    fun degreeOf(note: NoteName): Int? = (scale.indexOf(note) + 1).takeIf { it > 0 }

    /** V7/V, the dominant of the dominant. Its third is outside the scale. */
    val secondaryDominant: Chord = Chord(scale[1], ChordQuality.DOMINANT_SEVENTH)

    /** Roman numeral of a chord of this key, or of its V/V; null for any other chord. */
    fun roman(chord: Chord): String? {
        val degree = degreeOf(chord.root) ?: return null
        val plain = chord.copy(bass = null)
        if (plain == secondaryDominant) return "V7/V"
        if (plain == secondaryDominant.copy(quality = ChordQuality.MAJOR)) return "V/V"
        if (plain != triad(degree) && plain != seventh(degree)) return null
        val numeral = NUMERALS[degree - 1]
        return when (chord.quality) {
            ChordQuality.MAJOR -> numeral
            ChordQuality.DOMINANT_SEVENTH -> numeral + "7"
            ChordQuality.MAJOR_SEVENTH -> numeral + "maj7"
            ChordQuality.MINOR -> numeral.lowercase()
            ChordQuality.MINOR_SEVENTH -> numeral.lowercase() + "7"
            ChordQuality.DIMINISHED -> numeral.lowercase() + "°"
            else -> numeral.lowercase() + "ø7"
        }
    }

    /** Null for chords that have no numeral here. */
    fun function(chord: Chord): HarmonicFunction? {
        val numeral = roman(chord) ?: return null
        if (numeral.endsWith("/V")) return HarmonicFunction.SECONDARY_DOMINANT
        return when (degreeOf(chord.root)) {
            2, 4 -> HarmonicFunction.PREDOMINANT
            5, 7 -> HarmonicFunction.DOMINANT
            else -> HarmonicFunction.TONIC
        }
    }

    /** The major key with the same notes as this minor one, or the other way round. */
    val relative: TonalContext get() = TonalContext(scale[if (minor) 2 else 5], !minor)

    /** The same tonic with the other mode. */
    val parallel: TonalContext get() = copy(minor = !minor)

    companion object {
        val MINOR_SCALE = listOf(0, 2, 3, 5, 7, 8, 10)
        private val NUMERALS = listOf("I", "II", "III", "IV", "V", "VI", "VII")
        private val TRIADS = listOf(
            ChordQuality.MAJOR, ChordQuality.MINOR, ChordQuality.MINOR, ChordQuality.MAJOR,
            ChordQuality.MAJOR, ChordQuality.MINOR, ChordQuality.DIMINISHED,
        )
        private val SEVENTHS = listOf(
            ChordQuality.MAJOR_SEVENTH, ChordQuality.MINOR_SEVENTH, ChordQuality.MINOR_SEVENTH,
            ChordQuality.MAJOR_SEVENTH, ChordQuality.DOMINANT_SEVENTH, ChordQuality.MINOR_SEVENTH,
            ChordQuality.HALF_DIMINISHED,
        )
        private val MINOR_TRIADS = List(7) { TRIADS[(it + 5) % 7] }
        private val MINOR_SEVENTHS = List(7) { SEVENTHS[(it + 5) % 7] }
    }
}
