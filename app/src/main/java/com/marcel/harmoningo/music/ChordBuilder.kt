package com.marcel.harmoningo.music

object ChordBuilder {
    /** Lowest C of the on-screen keyboard. */
    const val LOWEST_OCTAVE = 4

    /** Compact voicing, from the lowest note to the highest. */
    fun build(chord: Chord, octave: Int = LOWEST_OCTAVE): List<ChordTone> {
        val root = Note(chord.root, octave)
        val tones = chord.quality.intervals.map { ChordTone(root.up(it), it) }
        if (chord.bass == null) return tones
        val first = tones.indexOfFirst { it.note.name == chord.bass }
        if (first < 0) return overForeignBass(chord.bass, root, tones)
        return tones.drop(first) +
            tones.take(first).map { it.copy(note = it.note.shiftOctave(1)) }
    }

    /** A pedal, as in G7/C: the whole chord sounds above a note that is not in it. */
    private fun overForeignBass(bass: NoteName, root: Note, tones: List<ChordTone>): List<ChordTone> {
        val lowest = Note(bass, root.octave)
        val above = if (lowest.midi < root.midi) tones else tones.map { it.copy(note = it.note.shiftOctave(1)) }
        val number = (bass.letter.ordinal - root.name.letter.ordinal).mod(7) + 1
        val semitones = (bass.pitchClass - root.pitchClass).mod(12)
        return listOf(ChordTone(lowest, Interval(number, semitones))) + above
    }

    fun names(chord: Chord): List<String> = build(chord).map { it.note.name.toString() }
}
