package com.marcel.harmoningo.music

import kotlin.math.pow

enum class Letter(val semitone: Int) {
    C(0), D(2), E(4), F(5), G(7), A(9), B(11),
}

/** Written name of a note, without octave. C# and Db are different names. */
data class NoteName(val letter: Letter, val accidental: Int = 0) {
    val pitchClass: Int get() = (letter.semitone + accidental).mod(12)

    override fun toString(): String =
        letter.name + if (accidental >= 0) "#".repeat(accidental) else "b".repeat(-accidental)

    companion object {
        fun parse(text: String): NoteName {
            val letter = Letter.valueOf(text.take(1))
            val rest = text.drop(1)
            require(rest.all { it == '#' } || rest.all { it == 'b' }) { "Invalid note: $text" }
            return NoteName(letter, if (rest.startsWith("b")) -rest.length else rest.length)
        }
    }
}

/** A written name in a concrete octave. B#3 and C4 share the same midi number. */
data class Note(val name: NoteName, val octave: Int) {
    val midi: Int get() = 12 * (octave + 1) + name.letter.semitone + name.accidental
    val pitchClass: Int get() = name.pitchClass
    val frequency: Double get() = 440.0 * 2.0.pow((midi - 69) / 12.0)

    fun up(interval: Interval): Note {
        val steps = name.letter.ordinal + interval.number - 1
        val letter = Letter.entries[steps % 7]
        val newOctave = octave + steps / 7
        val natural = 12 * (newOctave + 1) + letter.semitone
        return Note(NoteName(letter, midi + interval.semitones - natural), newOctave)
    }

    fun shiftOctave(by: Int): Note = copy(octave = octave + by)
}

/** Number is the written distance (3 = third); semitones is the sounding one. */
data class Interval(val number: Int, val semitones: Int) {
    /** Label relative to the major scale: 1, b3, #5, bb7, 9… */
    val label: String
        get() {
            val major = MAJOR_SCALE[(number - 1) % 7] + 12 * ((number - 1) / 7)
            val alteration = semitones - major
            val prefix = if (alteration >= 0) "#".repeat(alteration) else "b".repeat(-alteration)
            return prefix + number
        }

    companion object {
        val MAJOR_SCALE = listOf(0, 2, 4, 5, 7, 9, 11)
    }
}
