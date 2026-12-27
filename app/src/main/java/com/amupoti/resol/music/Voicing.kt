package com.amupoti.resol.music

import kotlin.math.abs

/** Places the chords of a progression so that they connect smoothly. */
object Voicing {
    /** The usual keys: two octaves, so the keyboard fits on a phone. */
    val RANGE = 48..71

    /** For a bass line that would otherwise jump an octave in the middle of a step. */
    val WIDE_RANGE = 41..71

    fun rangeFor(voices: List<List<Note>>): IntRange =
        if (voices.flatten().all { it.midi in RANGE }) RANGE else WIDE_RANGE

    /**
     * The bass plays the root (or the slash note), see [bassLine]. Three upper voices
     * stay as close as possible to the previous chord. In a seventh chord they are the
     * third, the fifth and the seventh, because the bass already plays the root. A larger
     * chord leaves out its fifth: the third, the seventh and the highest note define it.
     */
    fun progression(chords: List<Chord>): List<List<Note>> {
        var previous: List<Note>? = null
        val basses = bassLine(chords.map { it.bass ?: it.root })
        return chords.mapIndexed { index, chord ->
            val tones = ChordBuilder.build(chord.copy(bass = null)).map { it.note.name }
            val bass = basses[index]
            val candidates = positions(upperVoices(tones, chord))
                .filter { it.first().midi > bass.midi }
            val upper = candidates.minBy { distance(it, previous) }
            previous = upper
            listOf(bass) + upper
        }
    }

    /**
     * Between C3 and B3 when that sings; it goes lower only to avoid leaps of more than a
     * fifth, so that a line written as steps sounds as steps.
     */
    private fun bassLine(names: List<NoteName>): List<Note> {
        var lines = listOf(0 to emptyList<Note>())
        for (name in names) {
            val octaves = (1..4).map { Note(name, it) }.filter { it.midi in WIDE_RANGE.first..HIGHEST_BASS }
            lines = octaves.map { note ->
                lines.map { (cost, line) -> cost + bassCost(line.lastOrNull(), note) to line + note }.minBy { it.first }
            }
        }
        return lines.minBy { it.first }.second
    }

    private fun bassCost(from: Note?, to: Note): Int {
        val leap = if (from == null) 0 else abs(to.midi - from.midi)
        return (leap - FIFTH).coerceAtLeast(0) * 10 + if (to.midi < RANGE.first) 1 else 0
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

    private const val HIGHEST_BASS = 59
    private const val FIFTH = 7
    private val CENTER = listOf(60, 64, 67)
}
