package com.marcel.harmoningo.learning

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
        assertEquals(3 to 18L, kept.level to kept.dueIn())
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
