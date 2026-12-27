package com.marcel.harmoningo.music

object ChordBuilder {
    /** Lowest C of the on-screen keyboard. */
    const val LOWEST_OCTAVE = 4

    /** Compact voicing, from the lowest note to the highest; the bass must be a chord note. */
    fun build(chord: Chord, octave: Int = LOWEST_OCTAVE): List<ChordTone> {
        val root = Note(chord.root, octave)
        val tones = chord.quality.intervals.map { ChordTone(root.up(it), it) }
        if (chord.bass == null) return tones
        val first = tones.indexOfFirst { it.note.name == chord.bass }
        require(first >= 0) { "${chord.bass} is not in ${chord.root}${chord.quality.suffix}" }
        return tones.drop(first) +
            tones.take(first).map { it.copy(note = it.note.shiftOctave(1)) }
    }

    fun names(chord: Chord): List<String> = build(chord).map { it.note.name.toString() }
}
