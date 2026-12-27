package com.marcel.harmoningo.learning

import com.marcel.harmoningo.R
import com.marcel.harmoningo.music.Chord
import com.marcel.harmoningo.music.NoteName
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
    fun aFunctionIsAlwaysAskedInsideAProgression() {
        for (seed in 0L..100L) {
            val make = HarmonyExercises(Random(seed))
            val questions = listOf(make.functionOf("a"), make.sameChord("b"), make.earFunction("c"))
            for (exercise in questions) {
                val progression = exercise.progression!!
                val chord = progression.chords[progression.focus!!]
                val degree = progression.key.degreeOf(chord.root)
                val expected = when (degree) {
                    1 -> R.string.function_tonic
                    2, 4 -> R.string.function_predominant
                    5, 7 -> R.string.function_dominant
                    else -> error("ambiguous degree $degree")
                }
                assertEquals(expected, (exercise.options[exercise.correct].label as Label.Res).id)
                assertTrue(progression.chords.size >= 4)
                assertTrue("the numeral would be the answer", !progression.showNumerals)
            }
        }
    }

    @Test
    fun theSameChordNeverKeepsItsFunction() {
        val answers = (0L..60L).map {
            val exercise = HarmonyExercises(Random(it)).sameChord("x")
            (exercise.options[exercise.correct].label as Label.Res).id
        }.toSet()
        assertEquals(setOf(R.string.function_tonic, R.string.function_predominant), answers)
    }

    @Test
    fun listeningStartsByEstablishingTheTonic() {
        for (seed in 0L..60L) {
            val make = HarmonyExercises(Random(seed))
            for (exercise in listOf(make.earFunction("a"), make.earCadence("b"), make.earEnding("c"))) {
                val tonic = exercise.progression!!.key.tonic
                assertEquals(tonic, exercise.sound!!.steps.first().notes.first().name)
                assertEquals(Modality.EAR, exercise.modality)
            }
        }
    }

    @Test
    fun cadencesInKeysWithAccidentals() {
        fun cadence(tonic: String, vararg degrees: Int) =
            TonalContext(NoteName.parse(tonic)).let { key ->
                degrees.joinToString(" ") { HarmonyExercises.chord(key, it).symbol }
            }
        assertEquals("Gm C7 F", cadence("F", 2, 5, 1))
        assertEquals("Em A7 D", cadence("D", 2, 5, 1))
        assertEquals("Ab Bb7 Eb", cadence("Eb", 4, 5, 1))
    }

    @Test
    fun theSecondaryDominantResolvesToVAndThenToI() {
        val intro = Lessons.create(LessonId.B05, 1).activities.first() as Explanation
        assertEquals("C D7 G7 C", intro.progression!!.chords.joinToString(" ") { it.symbol })
        for (seed in 0L..60L) {
            val make = HarmonyExercises(Random(seed))
            val ear = make.earSecondary("x").progression!!
            assertEquals(listOf("V7", "I"), ear.chords.drop(1).map { ear.key.roman(it) })
            val elsewhere = make.secondaryElsewhere("y")
            val here = elsewhere.progression!!
            assertEquals("V7", here.key.roman(here.chords[here.focus!!]))
        }
    }

    @Test
    fun allKeysAreUsed() {
        val used = (0L..80L).map { HarmonyExercises(Random(it)).degreeNote("x").key.substringAfterLast(':') }
        assertEquals(HarmonyExercises.KEYS.map(TonalContext::tonic).map { "$it" }.toSet(), used.toSet())
    }
}
