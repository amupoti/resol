package com.marcel.harmoningo.music

object ChordBuilder {
    /** Lowest C of the on-screen keyboard. */
    const val LOWEST_OCTAVE = 4

    /** Compact root position, from the lowest note to the highest. */
    fun build(chord: Chord, octave: Int = LOWEST_OCTAVE): List<ChordTone> {
        val root = Note(chord.root, octave)
        return chord.quality.intervals.map { ChordTone(root.up(it), it) }
    }

    fun names(chord: Chord): List<String> = build(chord).map { it.note.name.toString() }
}
