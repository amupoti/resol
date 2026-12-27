package com.amupoti.resol.learning

import com.amupoti.resol.R
import com.amupoti.resol.music.Chord
import com.amupoti.resol.music.NoteName
import com.amupoti.resol.music.Voicing
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Mistakes found by reviewing many versions of each lesson; they must not come back. */
class ReviewFindingsTest {
    private val seeds = 0L until 150L
    private fun exercises(id: LessonId, seed: Long) =
        Lessons.create(id, seed).activities.filterIsInstance<Exercise>()

    private fun Option.text() = (label as Label.Raw).text

    @Test
    fun noOtherGoodResolutionIsOfferedAsAMistake() {
        for (id in LessonId.entries) for (seed in seeds) {
            exercises(id, seed).filter { it.key.startsWith("resolve:") }.forEach { exercise ->
                val question = exercise as ChoiceExercise
                val (_, tense, _) = question.key.split(":")
                val progression = question.progression!!
                val right = progression.chords.last()
                val offered = question.options.map { option ->
                    val root = Regex("^[A-G][b#]?").find(option.text())!!.value
                    NoteName.parse(root).pitchClass
                }
                assertTrue("$id ${question.key}", offered.size >= 3)
                assertEquals("$id ${question.key}", 1, offered.count { it == right.root.pitchClass })
                val also = LessonMaker.alsoResolves(progression.key, tense) - right.root.pitchClass
                assertTrue("$id ${question.key} ${question.options}", offered.none(also::contains))
            }
        }
    }

    @Test
    fun theReportedCasesAreCovered() {
        val g = LessonMaker.MEDIUM.first { "${it.tonic}" == "G" }
        // V7/vi in C may go to F, V7/ii in G to Am and bVII7 has no other way out.
        assertEquals(setOf(9, 5), LessonMaker.alsoResolves(LessonMaker.C, "V7/vi"))
        assertEquals(setOf(9, 5), LessonMaker.alsoResolves(g, "V7/ii"))
        assertEquals(setOf(0), LessonMaker.alsoResolves(LessonMaker.C, "iv7"))
        assertEquals(emptySet<Int>(), LessonMaker.alsoResolves(LessonMaker.C, "bVII7"))
    }

    @Test
    fun theReviewOfSymbolsOffersOnlyWhatHasBeenTaught() {
        val taught = SymbolLessons.CONCEPT_QUALITIES.values.flatten()
        val formulas = taught.map { it.formula }
        for (seed in seeds) exercises(LessonId.A10, seed).filterIsInstance<ChoiceExercise>().forEach { question ->
            when (question.key.substringBefore(':')) {
                "formula" -> assertTrue(question.options.all { it.text() in formulas })
                "symbol" -> {
                    val known = taught.map { Chord(question.shownChord!!.root, it).symbol }
                    assertTrue("${question.options}", question.options.all { it.text() in known })
                }
            }
        }
    }

    @Test
    fun aBassWrittenInStepsSoundsInSteps() {
        for (id in LessonId.entries) for (seed in 0L until 40L) {
            Lessons.create(id, seed).activities.mapNotNull {
                when (it) {
                    is Explanation -> it.progression
                    is ChoiceExercise -> it.progression
                    else -> null
                }
            }.distinct().forEach { progression ->
                val bass = Voicing.progression(progression.chords).map { it.first().midi }
                bass.zipWithNext { a, b ->
                    val up = (b - a).mod(12)
                    if (minOf(up, 12 - up) <= 2) assertTrue("$id ${progression.chords.map { it.symbol }} $bass", abs(b - a) <= 2)
                }
            }
        }
    }

    @Test
    fun aLessonNeverAsksTheSameTwice() {
        for (info in Curriculum.lessons.filter { it.route == Route.SYMBOLS || it.route == Route.HARMONY }) {
            for (seed in 0L until 1000L) {
                val keys = exercises(info.id, seed).map { it.key }
                assertEquals("${info.id} $seed", keys.size, keys.toSet().size)
            }
        }
    }

    @Test
    fun alteredTensionsWaitForTheirLesson() {
        for (seed in seeds) exercises(LessonId.J01, seed).filter { it.key.startsWith("tensiontrue") }.forEach {
            val question = it as ChoiceExercise
            assertEquals(4, question.options.size)
            assertTrue(question.options.none { o -> o.text() in listOf("b9", "#9", "#11", "b13") })
        }
    }

    @Test
    fun chainsSayThatTheyAreChains() {
        exercises(LessonId.G04, 1).filter { it.key.startsWith("resolve:") }.forEach {
            assertEquals(R.string.ask_chain_next, (it.prompt as Label.Res).id)
        }
    }

    @Test
    fun aSolvedQuestionIsNotShownAgainWithoutItsAnswer() {
        val start = LessonSession.start(LessonId.A02, 3).next(PracticeMode.SOUND)
        val solved = start.submit(rightAnswer(start.current as Exercise)).first
        val back = LessonSession.restore(solved.save())!!.resume(PracticeMode.SOUND)
        assertEquals(solved.index + 1, back.index)
        assertEquals(1, back.exerciseCount)
    }
}
