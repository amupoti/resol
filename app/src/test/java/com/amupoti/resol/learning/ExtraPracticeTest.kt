package com.amupoti.resol.learning

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExtraPracticeTest {
    private val seeds = (100L..107L).toList()

    private fun finished(id: LessonId, kind: SessionKind = SessionKind.LESSON, seed: Long = 1) =
        LessonSession.start(id, seed, kind).let { it.copy(index = it.lesson.activities.size) }

    private fun keys(session: LessonSession) =
        session.lesson.activities.filterIsInstance<Exercise>().map { it.key }

    @Test
    fun everyLessonOffersNewQuestionsOnTheSameConcepts() {
        val stale = LessonId.entries.filter { id ->
            val lesson = finished(id)
            val round = lesson.practice(PracticeMode.SOUND, seeds)!!
            assertEquals(id, round.lesson.id)
            assertEquals(SessionKind.PRACTICE, round.lesson.kind)
            assertFalse("$id", round.finished)
            assertTrue("$id", round.lesson.activities.all { it is Exercise })
            assertEquals(keys(lesson).size, keys(round).size)
            val new = keys(round).count { it !in keys(lesson) }
            assertTrue("$id", new > 0)
            new * 2 < keys(round).size
        }
        // Four of its five songs come out each time.
        assertEquals("Mostly the same questions again", listOf(LessonId.L03), stale)
    }

    @Test
    fun aRoundCanBeFollowedByAnother() {
        val round = finished(LessonId.A02, SessionKind.PRACTICE)
        assertNotNull(round.practice(PracticeMode.SOUND, seeds))
    }

    @Test
    fun itIsOnlyOfferedAtTheEndOfALesson() {
        assertNull(LessonSession.start(LessonId.A02, 1).practice(PracticeMode.SOUND, seeds))
        assertNull(finished(LessonId.A02, SessionKind.EAR).practice(PracticeMode.SOUND, seeds))
        val review = LessonSession.review(listOf(Skill(Concept.TRIADS, Modality.THEORY)), 1)
        val done = review.copy(index = review.lesson.activities.size)
        assertNull(done.practice(PracticeMode.SOUND, seeds))
    }

    @Test
    fun inSilenceItAsksNothingToListenTo() {
        for (id in LessonId.entries) {
            var round = finished(id).practice(PracticeMode.SILENT, seeds) ?: continue
            assertFalse("$id", round.finished)
            while (!round.finished) {
                val exercise = round.current as Exercise
                assertEquals("$id", Modality.THEORY, exercise.modality)
                round = round.copy(index = round.index + 1).adapt(PracticeMode.SILENT)
            }
        }
    }

    @Test
    fun itNeitherCompletesTheLessonAgainNorIsLeftHalfway() {
        val progress = LearningProgress().recordCompletion(finished(LessonId.A02))
        val round = finished(LessonId.A02).practice(PracticeMode.SOUND, seeds)!!
        assertEquals(progress, progress.withSession(round))
        val done = round.copy(index = round.lesson.activities.size)
        assertEquals(progress, progress.recordCompletion(done))
        val answered = progress.recordAnswer(
            Concept.TRIADS, Modality.THEORY, Outcome.WRONG, LocalDate.of(2026, 12, 29),
        )
        assertTrue(answered.skill(Concept.TRIADS, Modality.THEORY)!!.pendingMistake)
    }
}
