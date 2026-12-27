package com.amupoti.resol.learning

import com.amupoti.resol.audio.ProgressionTimeline
import com.amupoti.resol.music.Note
import com.amupoti.resol.music.NoteName
import com.amupoti.resol.music.TonalContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HarmonizationTest {
    private fun exercise(melody: String, borrowed: Boolean = false) = HarmonizeExercise(
        "a1", Concept.FREE_HARMONIZATION, raw(""), TonalContext(NoteName.parse("C")),
        melody.split(" ").map { Note(NoteName.parse(it), 5) }, Harmonization.offers(borrowed), borrowed,
        raw(""), raw(""), "test",
    )

    private fun HarmonizeExercise.check(answer: String) =
        AnswerEvaluator.evaluate(this, Answer.Harmony(answer.split(" ").map(offers::indexOf)))

    @Test
    fun differentAnswersAreRight() {
        val melody = exercise("E F D C")
        for (answer in listOf("I IV V I", "I ii V I", "vi IV V I", "iii IV V I", "vi ii V I")) {
            assertTrue(answer, melody.check(answer).correct)
        }
        assertEquals(6, Harmonization.solutions(melody).size)
    }

    @Test
    fun eachMistakeMarksItsNote() {
        val melody = exercise("E F D C")
        assertEquals(setOf(1), melody.check("I V V I").wrongSlots - 2)
        assertEquals(setOf(1), melody.check("vi I V I").wrongSlots)
        assertEquals(setOf(3), melody.check("I IV V vi").wrongSlots)
        assertEquals(setOf(2), melody.check("I IV ii I").wrongSlots)
        assertEquals(setOf(1), exercise("E G D C").check("I I V I").wrongSlots)
    }

    @Test
    fun aBorrowedChordCanBeRequired() {
        val melody = exercise("C F C C", borrowed = true)
        val plain = melody.check("vi IV iv I")
        assertTrue(plain.correct)
        val missing = melody.check("vi ii IV I")
        assertFalse(missing.correct)
        assertEquals(emptySet<Int>(), missing.wrongSlots)
        assertTrue(melody.check("vi bVII iv I").correct)
    }

    /** The evaluator and the list of solutions were written apart and must agree. */
    @Test
    fun theSolutionsAreExactlyWhatTheEvaluatorAccepts() {
        for (seed in 0L..8L) {
            Lessons.create(LessonId.K07, seed).activities.filterIsInstance<HarmonizeExercise>()
                .filter { it.melody.size == 4 }.forEach { exercise ->
                    val all = exercise.offers.indices.toList()
                    val accepted = all.flatMap { a -> all.flatMap { b -> all.flatMap { c -> all.map { listOf(a, b, c, it) } } } }
                        .filter { AnswerEvaluator.evaluate(exercise, Answer.Harmony(it)).correct }
                    assertEquals(accepted.toSet(), Harmonization.solutions(exercise).toSet())
                    assertTrue(accepted.size >= 4)
                }
        }
    }

    @Test
    fun theMelodySoundsAboveTheChordsChosenSoFar() {
        val melody = exercise("E F D C")
        val steps = ProgressionTimeline.harmonized(melody.melody, listOf(melody.chords[0], null, melody.chords[4], null))
        assertEquals(listOf(5, 1, 5, 1), steps.map { it.notes.size })
        steps.forEachIndexed { index, step -> assertEquals(melody.melody[index], step.notes.maxBy { it.midi }) }
    }
}
