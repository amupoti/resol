package com.marcel.harmoningo.learning

import com.marcel.harmoningo.R
import com.marcel.harmoningo.music.Chord
import com.marcel.harmoningo.music.TonalContext
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HarmonyLessonsTest {
    private val ids = Curriculum.lessons.filter { it.route == Route.HARMONY }.map { it.id }
    private fun ChoiceExercise.texts() = options.map { (it.label as Label.Raw).text }
    private fun ChoiceExercise.right() = texts()[correct]

    private fun mentionsKey(label: Label): Boolean = when (label) {
        is Label.Raw -> false
        is Label.Res -> label.id == R.string.key_major || label.args.any(::mentionsKey)
        is Label.Joined -> label.parts.any(::mentionsKey)
    }

    @Test
    fun everyQuestionNamesItsKey() {
        for (id in ids) for (seed in 0L..40L) {
            Lessons.create(id, seed).activities.filterIsInstance<Exercise>().forEach {
                assertTrue("$id ${it.key}", mentionsKey(it.prompt))
            }
        }
    }

    @Test
    fun exactlyOneOptionIsForeignToTheKey() {
        for (seed in 0L..200L) {
            val exercise = HarmonyExercises(Random(seed)).outsider("x")
            val key = HarmonyExercises.KEYS.first { exercise.key.endsWith(":${it.tonic}") }
            val diatonic = key.triads.map(Chord::symbol)
            assertEquals(listOf(exercise.right()), exercise.texts() - diatonic.toSet())
        }
    }

    @Test
    fun tonicAndRootAreDifferentNotesOfTheSameQuestion() {
        for (seed in 0L..50L) {
            val tonic = HarmonyExercises(Random(seed)).tonicOrRoot("x", askTonic = true)
            val root = HarmonyExercises(Random(seed)).tonicOrRoot("x", askTonic = false)
            assertTrue(tonic.key.endsWith(":${tonic.right()}"))
            assertTrue(root.right() != tonic.right())
            assertTrue(tonic.right() in root.texts() && root.right() in tonic.texts())
        }
    }

    @Test
    fun allKeysAreUsed() {
        val used = (0L..80L).map { HarmonyExercises(Random(it)).degreeNote("x").key.substringAfterLast(':') }
        assertEquals(HarmonyExercises.KEYS.map(TonalContext::tonic).map { "$it" }.toSet(), used.toSet())
    }
}
