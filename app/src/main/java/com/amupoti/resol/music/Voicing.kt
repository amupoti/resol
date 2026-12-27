package com.amupoti.resol.music

import kotlin.math.abs

/** Places the chords of a progression so that they connect smoothly. */
object Voicing {
    /** Lowest and highest key ever used: two octaves, so the keyboard fits on a phone. */
    val RANGE = 48..71

    /**
     * The bass plays the root (or the slash note) between C3 and B3. Three upper voices
     * stay as close as possible to the previous chord. In a seventh chord they are the
     * third, the fifth and the seventh, because the bass already plays the root. A larger
     * chord leaves out its fifth: the third, the seventh and the highest note define it.
     */
    fun progression(chords: List<Chord>): List<List<Note>> {
        var previous: List<Note>? = null
        return chords.map { chord ->
            val tones = ChordBuilder.build(chord.copy(bass = null)).map { it.note.name }
            val bass = inOctaveFrom(chord.bass ?: chord.root, RANGE.first)
            val candidates = positions(upperVoices(tones, chord))
                .filter { it.first().midi > bass.midi }
            val upper = candidates.minBy { distance(it, previous) }
            previous = upper
            listOf(bass) + upper
        }
    }

    private fun upperVoices(tones: List<NoteName>, chord: Chord): List<NoteName> = when {
        tones.size <= 3 -> tones
        // Every alteration counts here, so this one has a voice more.
        chord.quality == ChordQuality.ALTERED_DOMINANT -> tones.drop(1)
        tones.size > 4 -> listOf(tones[1], tones[3], tones.last())
        // Over a pedal nobody else plays the root; the fifth is the one to spare.
        chord.bass != null && chord.bass !in tones -> listOf(tones[0], tones[1], tones[3])
        else -> tones.drop(1)
    }

    /** Close positions, one with each tone on top, in the octave that ends at B4. */
    private fun positions(names: List<NoteName>): List<List<Note>> = names.map { top ->
        val highest = inOctaveFrom(top, RANGE.last - 11)
        val below = (names - top).map { name ->
            val same = inOctaveFrom(name, RANGE.last - 11)
            if (same.midi < highest.midi) same else same.shiftOctave(-1)
        }
        (below + highest).sortedBy { it.midi }
    }

    /** Without a previous chord, the one nearest to the middle of the register. */
    private fun distance(voices: List<Note>, previous: List<Note>?): Int {
        val before = previous?.map { it.midi } ?: CENTER
        if (before.size == voices.size) return voices.indices.sumOf { abs(voices[it].midi - before[it]) }
        return voices.sumOf { voice -> before.minOf { abs(voice.midi - it) } }
    }

    private fun inOctaveFrom(name: NoteName, lowest: Int): Note =
        (0..8).map { Note(name, it) }.first { it.midi >= lowest }

    private val CENTER = listOf(60, 64, 67)
}
