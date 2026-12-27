package com.amupoti.resol.learning

import com.amupoti.resol.music.ChordBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LessonSessionTest {
    private val start = LessonSession.start(LessonId.A02, seed = 7).next(PracticeMode.SOUND)
    private val exercise = start.current as ChoiceExercise
    private val right = Answer.Choice(exercise.correct)
    private val wrong = Answer.Choice((exercise.correct + 1) % exercise.options.size)

    @Test
    fun explanationsAreReadAndExercisesMustBeSolved() {
        assertFalse(start.canContinue)
        assertEquals(start, start.next(PracticeMode.SOUND))
        val (solved, feedback) = start.submit(right)
        assertTrue(feedback!!.correct)
        assertEquals(start.index + 1, solved.next(PracticeMode.SOUND).index)
    }

    @Test
    fun aCorrectedMistakeIsNotAFirstTry() {
        val (failed, feedback) = start.submit(wrong)
        assertFalse(feedback!!.correct)
        assertFalse(failed.canContinue)
        val (solved, _) = failed.submit(right)
        assertEquals(ActivityResult(2, firstTryCorrect = false, solved = true), solved.currentResult)
        assertEquals(1, solved.exerciseCount)
        assertEquals(0, solved.firstTryCount)
    }

    @Test
    fun checkingTwiceCountsOnce() {
        val (solved, _) = start.submit(right)
        val (again, feedback) = solved.submit(right)
        assertNull(feedback)
        assertEquals(solved, again)
        assertEquals(1, again.currentResult.attempts)
    }

    @Test
    fun aHintIsRecordedOnlyBeforeAnswering() {
        val (helped, _) = start.useHint().submit(right)
        assertTrue(helped.currentResult.helped)
        assertEquals(0, helped.firstTryCount)
        val (failed, _) = start.submit(wrong)
        assertFalse(failed.useHint().currentResult.helped)
    }

    @Test
    fun wholeLessonCanBeFinished() {
        var session = LessonSession.start(LessonId.A02, seed = 3)
        while (!session.finished) {
            (session.current as? Exercise)?.let {
                session = session.submit(rightAnswer(it)).first
            }
            session = session.next(PracticeMode.SOUND)
        }
        assertEquals(9, session.exerciseCount)
        assertEquals(9, session.firstTryCount)
    }

    @Test
    fun everySeedGivesDistinctOptionsAndOneRightAnswer() {
        for (seed in 0L..300L) {
            val lesson = Lessons.create(LessonId.A02, seed)
            assertEquals(lesson, Lessons.create(LessonId.A02, seed))
            assertEquals(lesson.activities.size, lesson.activities.map { it.id }.distinct().size)
            lesson.activities.filterIsInstance<ChoiceExercise>().forEach {
                assertTrue("${it.key} $seed", it.correct in it.options.indices)
                assertTrue(it.options.size >= 2)
                assertEquals(it.options.size, it.options.map { o -> o.label }.distinct().size)
            }
        }
    }

    @Test
    fun aSavedSessionContinuesWithTheSameQuestions() {
        val failed = start.submit(wrong).first
        assertEquals(failed, LessonSession.restore(failed.save()))
    }

    @Test
    fun aSessionFromOtherContentIsNotResumed() {
        val saved = start.save()
        assertNull(LessonSession.restore(saved.copy(contentVersion = saved.contentVersion + 1)))
        assertNull(LessonSession.restore(saved.copy(questions = saved.questions.drop(1))))
        assertNull(LessonSession.restore(saved.copy(lessonId = "Z99")))
        assertNull(LessonSession.restore(saved.copy(index = 99)))
    }
}

fun rightAnswer(exercise: Exercise): Answer = when (exercise) {
    is ChoiceExercise -> Answer.Choice(exercise.correct)
    is KeysExercise -> Answer.Keys(ChordBuilder.build(exercise.chord).map { it.note.midi }.toSet())
    is HarmonizeExercise -> Answer.Harmony(Harmonization.solutions(exercise).first())
}
