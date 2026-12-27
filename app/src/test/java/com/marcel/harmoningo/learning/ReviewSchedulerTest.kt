package com.marcel.harmoningo.learning

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewSchedulerTest {
    private val monday = LocalDate.of(2026, 12, 28)
    private val tuesday = monday.plusDays(1)

    private fun LearningProgress.answer(
        concept: Concept,
        outcome: Outcome,
        day: LocalDate = monday,
        modality: Modality = Modality.THEORY,
    ) = recordAnswer(concept, modality, outcome, day)

    private fun queue(progress: LearningProgress, day: LocalDate, mode: PracticeMode = PracticeMode.SOUND) =
        ReviewScheduler.queue(progress, day, mode)

    @Test
    fun nothingIsDueOnTheSameDayAndEverythingAfterALongBreak() {
        val progress = LearningProgress()
            .answer(Concept.TRIADS, Outcome.CORRECT)
            .answer(Concept.SEVENTHS, Outcome.WRONG)
        assertTrue(queue(LearningProgress(), monday).isEmpty())
        assertTrue(queue(progress, monday).isEmpty())
        assertEquals(2, queue(progress, monday.plusDays(200)).size)
    }

    @Test
    fun mistakesComeFirstThenHelpedThenWeakest() {
        val progress = LearningProgress()
            .answer(Concept.TRIADS, Outcome.CORRECT)
            .answer(Concept.SEVENTHS, Outcome.HELPED)
            .answer(Concept.DIMINISHED, Outcome.CORRECT, monday.minusDays(1))
            .answer(Concept.DIMINISHED, Outcome.WRONG)
            // Getting it right straight away does not settle the mistake.
            .answer(Concept.DIMINISHED, Outcome.CORRECT)
        assertEquals(
            listOf(Concept.DIMINISHED, Concept.SEVENTHS, Concept.TRIADS),
            queue(progress, tuesday).map { it.concept },
        )
        val reviewed = progress.answer(Concept.DIMINISHED, Outcome.CORRECT, tuesday)
        assertFalse(reviewed.skill(Concept.DIMINISHED, Modality.THEORY)!!.pendingMistake)
        assertEquals(2, queue(reviewed, tuesday).size)
    }

    @Test
    fun silentModeLeavesEarMistakesForLater() {
        val progress = LearningProgress()
            .answer(Concept.TRIADS, Outcome.WRONG, modality = Modality.EAR)
            .answer(Concept.TRIADS, Outcome.CORRECT)
        val silent = queue(progress, tuesday, PracticeMode.SILENT)
        assertEquals(listOf(Modality.THEORY), silent.map { it.modality })
        val after = progress.answer(Concept.TRIADS, Outcome.CORRECT, tuesday)
        assertEquals(listOf(Modality.EAR), queue(after, tuesday).map { it.modality })
        // A review started with sound and finished in silence keeps the ear pending too.
        val session = LessonSession.review(queue(progress, tuesday).take(1), 1)
        assertTrue(session.adapt(PracticeMode.SILENT).finished)
        assertEquals(progress, progress.recordCompletion(session.adapt(PracticeMode.SILENT)))
    }

    @Test
    fun aClockSetWrongNeverLeavesSomethingDueForeverOrNever() {
        val ahead = LearningProgress().answer(Concept.TRIADS, Outcome.CORRECT, monday.plusYears(3))
        assertEquals(1, queue(ahead, monday).size)
        val answered = ahead.answer(Concept.TRIADS, Outcome.CORRECT, monday)
        assertTrue(queue(answered, monday).isEmpty())
        assertEquals(1, answered.skill(Concept.TRIADS, Modality.THEORY)!!.level)
        assertEquals(1, queue(answered, tuesday).size)
    }

    @Test
    fun unknownSkillsAreIgnored() {
        val old = SkillProgress().after(Outcome.WRONG, monday)
        val progress = LearningProgress(skills = mapOf("JAZZ:THEORY" to old, "TRIADS:SMELL" to old))
        assertTrue(queue(progress, tuesday).isEmpty())
        assertTrue(ReviewLessons.create(emptyList(), 1).activities.isEmpty())
    }

    @Test
    fun everySkillThatALessonCanRecordHasAReviewQuestion() {
        val skills = Curriculum.lessons.flatMap { info ->
            LessonSession.start(info.id, 1).lesson.activities.filterIsInstance<Exercise>()
                .map { Skill(it.concept, it.modality) }
        }.distinct()
        for (skill in skills) for (seed in 0L..60L) {
            val lesson = ReviewLessons.create(listOf(skill), seed)
            assertEquals(4, lesson.activities.size)
            lesson.activities.forEach {
                it as Exercise
                assertEquals(skill, Skill(it.concept, it.modality))
                assertTrue(AnswerEvaluator.evaluate(it, rightAnswer(it)).correct)
                if (it is ChoiceExercise) assertTrue(it.key, it.options.toSet().size >= 2)
            }
        }
    }

    @Test
    fun anInterruptedReviewContinuesWithTheSameQuestions() {
        val skills = listOf(
            Skill(Concept.SUSPENDED, Modality.THEORY), Skill(Concept.TRIADS, Modality.EAR),
        )
        val fresh = LessonSession.review(skills, 7)
        val (answered, _) = fresh.submit(rightAnswer(fresh.current as Exercise))
        val next = answered.next(PracticeMode.SOUND)
        assertEquals(next, LessonSession.restore(next.save()))
        assertNull(LessonSession.restore(next.save().copy(skills = listOf("JAZZ:THEORY"))))
    }
}
