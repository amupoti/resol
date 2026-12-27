package com.marcel.harmoningo.music

import kotlin.math.abs

/** How three voices in close position get from one triad to the next. */
object VoiceLeading {
    /** A position of the second chord and how far the three voices move in total. */
    data class Connection(val chord: Chord, val from: List<Note>, val to: List<Note>) {
        val semitones: Int get() = from.indices.sumOf { abs(from[it].midi - to[it].midi) }
    }

    /** Every inversion of [to] in every nearby octave, from the smallest movement up. */
    fun connections(from: Chord, to: Chord): List<Connection> {
        val start = ChordBuilder.build(from).map { it.note }
        val tones = ChordBuilder.build(to).map { it.note.name }
        val positions = listOf(to) + tones.drop(1).map { to.copy(bass = it) }
        return positions.flatMap { chord ->
            (3..5).map { octave -> Connection(chord, start, ChordBuilder.build(chord, octave).map { it.note }) }
        }.sortedBy { it.semitones }
    }

    /** Null when two positions are equally close: both would be right. */
    fun nearest(from: Chord, to: Chord): Connection? =
        connections(from, to).let { all -> all[0].takeIf { it.semitones < all[1].semitones } }

    fun common(from: Chord, to: Chord): List<NoteName> =
        ChordBuilder.build(from).map { it.note.name }.filter { note ->
            ChordBuilder.build(to).any { it.note.name == note }
        }
}
