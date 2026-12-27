package com.amupoti.resol.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Structural checks of every lesson with many seeds. */
class LessonsTest {
    private val ids = Curriculum.lessons.map { it.id }

    @Test
    fun everyLessonIsWellFormedForAnySeed() {
        for (id in ids) for (seed in 0L..150L) {
            val lesson = Lessons.create(id, seed)
            val where = "$id seed $seed"
            assertTrue(where, lesson.activities.first() is Explanation)
            assertEquals(where, lesson.activities.size, lesson.activities.map { it.id }.toSet().size)
            val exercises = lesson.activities.filterIsInstance<Exercise>()
            assertTrue(where, exercises.size in 5..12)
            exercises.filterIsInstance<ChoiceExercise>().forEach {
                assertTrue("$where ${it.key}", it.correct in it.options.indices)
                assertTrue("$where ${it.key}", it.options.size >= 2)
                assertEquals("$where ${it.key}", it.options.size, it.options.map { o -> o.label }.toSet().size)
            }
            exercises.forEach {
                assertTrue("$where ${it.key}", AnswerEvaluator.evaluate(it, rightAnswer(it)).correct)
            }
            assertEquals(where, lesson, Lessons.create(id, seed))
        }
    }

    @Test
    fun questionsUseVariedRoots() {
        for (id in ids) {
            val keys = (0L..60L).flatMap { seed ->
                Lessons.create(id, seed).activities.filterIsInstance<Exercise>().map { it.key }
            }.toSet()
            // A song has one key and a few chords: variety there means more songs.
            val enough = if (Curriculum.info(id).route == Route.SONGS) 12 else 30
            assertTrue("$id has only ${keys.size} questions", keys.size >= enough)
        }
    }

    @Test
    fun theReviewCoversEveryConceptOfTheItinerary() {
        for (seed in 0L..40L) {
            val concepts = Lessons.create(LessonId.A10, seed).activities
                .filterIsInstance<Exercise>().map { it.concept }.toSet()
            assertEquals(SymbolLessons.CONCEPT_QUALITIES.keys + Concept.INVERSION, concepts)
        }
    }
}
