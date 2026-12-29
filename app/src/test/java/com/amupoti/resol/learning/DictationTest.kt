package com.amupoti.resol.learning

import com.amupoti.resol.music.ChordBuilder
import com.amupoti.resol.music.RomanNumerals
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DictationTest {
    private fun completed(vararg ids: LessonId) =
        LearningProgress(lessons = ids.associate { it.name to LessonProgress(timesCompleted = 1) })

    private fun every(step: DictationStep) = (0..60).map { Dictations.next(step, Random(it)) }

    @Test
    fun everyPatternIsMadeOfTheOffersAndUsesAllOfThem() {
        DictationStep.entries.forEach { step ->
            val used = step.patterns.flatMap(RomanNumerals::split)
            assertEquals("$step", step.offers.toSet(), used.toSet())
            assertEquals("$step", step.patterns.size, step.patterns.toSet().size)
            step.patterns.forEach { assertTrue(it, RomanNumerals.split(it).size in 3..5) }
        }
    }

    /** Two offers with the same notes could not be told apart by ear. */
    @Test
    fun theOffersSoundDifferent() {
        DictationStep.entries.forEach { step ->
            every(step).forEach { dictation ->
                val sounds = dictation.offers.map { chord -> ChordBuilder.build(chord).map { it.note.pitchClass }.toSet() }
                assertEquals("$step ${dictation.key}", sounds.size, sounds.toSet().size)
                assertEquals(dictation.sound, dictation.sound(dictation.solution.withIndex().associate { it.index to it.value }))
                assertEquals(dictation.key.tonic, dictation.reference.single().notes.single().name)
            }
        }
    }

    @Test
    fun onlyTheChordsOfCompletedLessonsComeOut() {
        assertNull(Dictations.suggested(completed(LessonId.A01, LessonId.B01)))
        val afterB02 = Dictations.steps(completed(LessonId.B02))
        assertTrue(afterB02.all { it.offers.none { chord -> '7' in chord || 'b' in chord } && !it.minor })
        assertTrue(DictationStep.MINOR_DOMINANT !in Dictations.steps(completed(LessonId.E03)))
        assertTrue(DictationStep.MINOR_DOMINANT in Dictations.steps(completed(LessonId.E02, LessonId.E03)))
        assertEquals(DictationStep.entries, Dictations.steps(completed(*LessonId.entries.toTypedArray())))
    }

    @Test
    fun threeRightLeadToTheNextStepAndTheLastOneStays() {
        var progress = completed(LessonId.B02)
        assertEquals(DictationStep.PRIMARY, Dictations.suggested(progress))
        repeat(2) { progress = progress.withDictation(DictationStep.PRIMARY) }
        assertEquals(DictationStep.PRIMARY, Dictations.suggested(progress))
        progress = progress.withDictation(DictationStep.PRIMARY)
        assertEquals(DictationStep.WITH_SIXTH, Dictations.suggested(progress))
        Dictations.steps(progress).forEach { step -> repeat(3) { progress = progress.withDictation(step) } }
        assertEquals(DictationStep.WITH_THIRD, Dictations.suggested(progress))
    }

    @Test
    fun theNextOneChangesKeyAndChords() {
        val random = Random(4)
        var previous = Dictations.next(DictationStep.PRIMARY, random)
        repeat(50) {
            val next = Dictations.next(DictationStep.PRIMARY, random, previous)
            assertNotEquals(previous.key, next.key)
            assertNotEquals(previous.chords, next.chords)
            previous = next
        }
    }

    @Test
    fun eachPlaceIsCorrected() {
        val dictation = Dictations.next(DictationStep.WITH_SIXTH, Random(1))
        val right = dictation.solution.withIndex().associate { it.index to it.value }
        assertEquals(emptySet<Int>(), dictation.wrong(right))
        assertEquals(setOf(2), dictation.wrong(right + (2 to (right.getValue(2) + 1) % 4)))
    }
}
