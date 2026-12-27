package com.marcel.harmoningo.learning

import com.marcel.harmoningo.R
import com.marcel.harmoningo.music.ChordQuality
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EarExerciseFactoryTest {
    private val among = listOf(ChordQuality.DOMINANT_SEVENTH, ChordQuality.MAJOR_SEVENTH)
    private fun make(seed: Int) = ExerciseFactory(Random(seed))
        .ear("ear", Concept.SEVENTHS, ChordQuality.MAJOR_SEVENTH, among)

    @Test
    fun sameSeedSameSound() = assertEquals(make(5), make(5))

    @Test
    fun soundsTheRightQualityInAComfortableRange() {
        val exercises = (0..200).map(::make)
        exercises.forEach { exercise ->
            val midis = exercise.sound!!.steps.single().notes.map { it.midi }
            // A major seventh chord written by hand: 4, 7 and 11 semitones above the root.
            assertEquals(listOf(0, 4, 7, 11), midis.map { it - midis.first() })
            assertTrue("$midis", midis.first() >= 53 && midis.last() <= 84)
            assertEquals(Modality.EAR, exercise.modality)
        }
        val roots = exercises.map { it.sound!!.steps.single().notes.first().midi }.distinct()
        assertTrue("roots vary", roots.size >= 12)
    }

    @Test
    fun nothingBeforeAnsweringNamesTheChord() {
        repeat(50) { seed ->
            val exercise = make(seed)
            val symbol = exercise.shownChord!!.symbol
            assertEquals(res(R.string.hint_ear), exercise.hint)
            (exercise.options.map { it.label } + exercise.prompt).forEach {
                assertTrue(it is Label.Res && it.args.isEmpty())
            }
            assertTrue(exercise.options.all { it.whyWrong == null })
            assertTrue(exercise.key.contains(symbol))
        }
    }
}
