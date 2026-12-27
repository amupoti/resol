package com.amupoti.resol.learning

import com.amupoti.resol.R
import com.amupoti.resol.music.ChordBuilder

object AnswerEvaluator {
    fun evaluate(exercise: Exercise, answer: Answer): Feedback = when (exercise) {
        is ChoiceExercise -> {
            val option = (answer as Answer.Choice).option
            Feedback(option == exercise.correct, exercise.options[option].whyWrong)
        }
        is KeysExercise -> keys(exercise, (answer as Answer.Keys).midis)
        is HarmonizeExercise -> Harmonization.evaluate(exercise, (answer as Answer.Harmony).offers)
    }

    /**
     * Compares pitch classes: the octave and repeated notes do not matter, and on
     * a keyboard C# and Db are the same key. Any foreign note makes it wrong.
     * Only slash chords care about the order, and only about the lowest note.
     */
    private fun keys(exercise: KeysExercise, midis: Set<Int>): Feedback {
        val tones = ChordBuilder.build(exercise.chord)
        val expected = tones.map { it.note.pitchClass }.toSet()
        val pressed = midis.map { it.mod(12) }.toSet()
        val extra = midis.filter { it.mod(12) !in expected }.toSet()
        val missing = tones.filter { it.note.pitchClass !in pressed }
        val details = buildList {
            if (missing.isNotEmpty()) {
                // Names the role, not the note, so that there is still something to work out.
                val roles = missing.map { res(ExerciseFactory.degreeName(it.interval.number)) }
                add(res(R.string.keys_missing, Label.Joined(roles, ", ")))
            }
            if (extra.isNotEmpty()) add(res(R.string.keys_extra, raw(extra.size.toString())))
            val bass = exercise.chord.bass
            if (isEmpty() && bass != null && midis.min().mod(12) != bass.pitchClass) {
                add(res(R.string.keys_wrong_bass))
            }
        }
        return Feedback(
            correct = details.isEmpty(),
            detail = Label.Joined(details, "\n").takeIf { details.isNotEmpty() },
            extraKeys = extra,
        )
    }
}
