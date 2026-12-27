package com.amupoti.resol.learning

import com.amupoti.resol.R
import com.amupoti.resol.music.ChordBuilder
import com.amupoti.resol.music.Note
import com.amupoti.resol.music.RomanNumerals
import com.amupoti.resol.music.TonalContext

/**
 * The rules of a harmonization, few and checkable: every note belongs to its chord, chords
 * change with each note, and it ends on the tonic after a dominant or a subdominant.
 */
object Harmonization {
    private val DIATONIC = listOf("I", "ii", "iii", "IV", "V", "vi")
    private val BORROWED = listOf("iv", "bVI", "bVII")
    private val BEFORE_LAST = setOf("V", "IV", "iv")

    /** The rest can wait for the next try; the notes to change are all marked anyway. */
    private const val MAX_DETAILS = 2

    fun offers(borrowed: Boolean): List<String> = if (borrowed) DIATONIC + BORROWED else DIATONIC

    private fun fits(key: TonalContext, note: Note, numeral: String): Boolean =
        "${note.name}" in ChordBuilder.names(RomanNumerals.chord(key, numeral))

    /** Every right answer, as positions in [HarmonizeExercise.offers]. */
    fun solutions(exercise: HarmonizeExercise): List<List<Int>> = with(exercise) {
        val last = melody.lastIndex
        fun allowed(slot: Int, numeral: String) = fits(tonality, melody[slot], numeral) &&
            (slot != last || numeral == "I") && (slot != last - 1 || numeral in BEFORE_LAST)
        melody.indices.fold(listOf(emptyList<Int>())) { found, slot ->
            val here = offers.indices.filter { allowed(slot, offers[it]) }
            found.flatMap { start -> here.filter { it != start.lastOrNull() }.map { start + it } }
        }.filter { answer -> !needsBorrowed || answer.any { offers[it] in BORROWED } }
    }

    fun evaluate(exercise: HarmonizeExercise, answer: List<Int>): Feedback = with(exercise) {
        val numerals = answer.map { offers[it] }
        val foreign = melody.indices.filter { !fits(tonality, melody[it], numerals[it]) }
        val repeated = (1..melody.lastIndex).filter { numerals[it] == numerals[it - 1] }
        val last = melody.lastIndex
        val wrong = (foreign + repeated).toMutableSet()
        val details = buildList {
            foreign.forEach {
                add(res(R.string.harmonize_foreign, raw("${melody[it].name}"), raw(chords[answer[it]].symbol)))
            }
            if (repeated.isNotEmpty()) add(res(R.string.harmonize_repeated))
            if (numerals[last] != "I") {
                add(res(R.string.harmonize_ending, raw(RomanNumerals.chord(tonality, "I").symbol)))
                wrong += last
            }
            if (numerals[last - 1] !in BEFORE_LAST) {
                val names = offers.filter { it in BEFORE_LAST }
                add(res(R.string.harmonize_cadence, raw(names.joinToString(", "))))
                wrong += last - 1
            }
            if (needsBorrowed && numerals.none { it in BORROWED }) {
                add(res(R.string.harmonize_borrowed, raw(BORROWED.joinToString(", "))))
            }
        }
        Feedback(
            correct = details.isEmpty(),
            detail = Label.Joined(details.take(MAX_DETAILS), "\n").takeIf { details.isNotEmpty() },
            wrongSlots = wrong,
        )
    }
}

private val SHORT = listOf("I IV V I", "I vi IV I", "vi ii V I", "I iii IV I", "I ii V I")
private val LONG = listOf("I vi IV ii V I", "I iii vi ii V I", "I V vi iii IV I", "I IV ii vi V I")
private val SHORT_BORROWED = listOf("I IV iv I", "I bVI iv I", "vi bVI V I", "I bVII IV I")
private val LONG_BORROWED = listOf("I vi IV iv V I", "I bVII IV bVI V I", "I V bVI bVII iv I")

/** The melody comes from a progression that works, and is kept only if others do too. */
fun LessonMaker.harmonize(keys: List<TonalContext>, long: Boolean = false, borrowed: Boolean = false) = ask {
    val key = key(keys)
    val patterns = when {
        borrowed -> if (long) LONG_BORROWED else SHORT_BORROWED
        else -> if (long) LONG else SHORT
    }
    generateSequence {
        val pattern = patterns.random(random)
        val melody = LessonMaker.split(pattern)
            .map { Note(LessonMaker.names(LessonMaker.chord(key, it)).random(random), MELODY_OCTAVE) }
        harmony(key, melody, borrowed, pattern)
    }.first { Harmonization.solutions(it).size >= ENOUGH }
}

private const val MELODY_OCTAVE = 5
private const val ENOUGH = 4
