package com.amupoti.resol.learning

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningProgressTest {
    private val monday = LocalDate.of(2026, 12, 28)
    private fun SkillProgress.on(day: Long, outcome: Outcome) = after(outcome, monday.plusDays(day))
    private fun SkillProgress.dueIn() = due!! - monday.toEpochDay()

    @Test
    fun threeDueSuccessesConsolidateAfterOneThreeAndSevenDays() {
        val one = SkillProgress().on(0, Outcome.CORRECT)
        assertEquals(1 to 1L, one.level to one.dueIn())
        val two = one.on(1, Outcome.CORRECT)
        assertEquals(2 to 4L, two.level to two.dueIn())
        val three = two.on(4, Outcome.CORRECT)
        assertEquals(3 to 11L, three.level to three.dueIn())
        assertTrue(three.consolidated)
        val kept = three.on(11, Outcome.CORRECT)
        assertEquals(4 to 25L, kept.level to kept.dueIn())
        val sure = kept.on(25, Outcome.CORRECT).on(55, Outcome.CORRECT)
        assertEquals(6 to 115L, sure.level to sure.dueIn())
        assertEquals(6 to 175L, sure.on(115, Outcome.CORRECT).let { it.level to it.dueIn() })
    }

    @Test
    fun severalMistakesOnOneDayTakeAwayOneLevel() {
        val three = SkillProgress().on(0, Outcome.CORRECT).on(1, Outcome.CORRECT).on(4, Outcome.CORRECT)
        val bad = three.on(11, Outcome.WRONG).on(11, Outcome.WRONG).on(11, Outcome.WRONG)
        assertEquals(2 to 12L, bad.level to bad.dueIn())
        assertEquals(1, bad.on(12, Outcome.WRONG).level)
    }

    @Test
    fun eachUnfinishedLessonIsKept() {
        fun half(id: LessonId, index: Int = 2) = LessonSession.start(id, 1).copy(index = index).save()
        val first = LearningProgress().withSession(half(LessonId.A02))
        val both = first.withSession(half(LessonId.C01))
        assertEquals(half(LessonId.A02), both.unfinished(SessionKind.LESSON, LessonId.A02))
        assertEquals(half(LessonId.C01), both.unfinished(SessionKind.LESSON, LessonId.C01))
        assertEquals(null, both.unfinished(SessionKind.REVIEW))
        val back = both.withSession(half(LessonId.A02, 3))
        assertEquals(3, back.unfinished(SessionKind.LESSON, LessonId.A02)!!.index)
        assertEquals(setOf("LESSON:C01"), back.paused.keys)
        // One that was only opened is not worth keeping.
        assertTrue(LearningProgress().withSession(half(LessonId.A02, 0)).withSession(half(LessonId.C01)).paused.isEmpty())
    }

    @Test
    fun aLessonLeftHalfwayTellsItsNextStep() {
        val session = LessonSession.start(LessonId.A01, 1)
        val total = session.lesson.activities.size
        fun after(saved: SavedSession) = LearningProgress().withSession(saved).halfway(LessonId.A01)

        assertEquals(null, LearningProgress().halfway(LessonId.A01))
        assertEquals("only opened", null, after(session.save()))
        val third = session.copy(index = 2)
        assertEquals(Halfway(3, total), after(third.save()))
        val solved = third.copy(results = mapOf(third.current!!.id to ActivityResult(1, solved = true)))
        assertEquals("it opens at the next one", Halfway(4, total), after(solved.save()))
        assertEquals("the lesson has changed", null, after(third.save().copy(contentVersion = -1)))
    }

    @Test
    fun repeatingTheSameDayOrTooEarlyDoesNotRaiseTheLevel() {
        var skill = SkillProgress()
        repeat(3) { skill = skill.on(0, Outcome.CORRECT) }
        assertEquals(1, skill.level)
        val two = skill.on(1, Outcome.CORRECT)
        val early = two.on(2, Outcome.CORRECT)
        assertEquals(2 to 4L, early.level to early.dueIn())
    }

    @Test
    fun mistakesLowerOneLevelAndComeBackTomorrow() {
        val two = SkillProgress().on(0, Outcome.CORRECT).on(1, Outcome.CORRECT)
        val failed = two.on(4, Outcome.WRONG)
        assertEquals(1 to 5L, failed.level to failed.dueIn())
        assertEquals(1, failed.on(4, Outcome.CORRECT).level)
        assertEquals(0, SkillProgress().on(0, Outcome.WRONG).level)
    }

    @Test
    fun helpKeepsTheLevelAndIsReviewedTomorrow() {
        val helped = SkillProgress().on(0, Outcome.CORRECT).on(1, Outcome.HELPED)
        assertEquals(1 to 2L, helped.level to helped.dueIn())
        assertTrue(helped.lastHelped)
        assertEquals(1, helped.correct)
    }

    @Test
    fun movingTheClockBackNeverRaisesTheLevel() {
        val skill = SkillProgress().on(5, Outcome.CORRECT)
        assertEquals(1, skill.on(3, Outcome.CORRECT).level)
        assertFalse(skill.isDue(monday.plusDays(3)))
        assertTrue(skill.isDue(monday.plusDays(40)))
    }
}
