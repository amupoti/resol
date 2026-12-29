package com.amupoti.resol.learning

import com.amupoti.resol.music.Chord
import com.amupoti.resol.music.ChordQuality
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeedRoundTest {
    private fun completed(vararg ids: LessonId) =
        LearningProgress(lessons = ids.associate { it.name to LessonProgress(timesCompleted = 1) })

    private fun kind(chord: Chord) = ChordKind(chord.quality, chord.bass != null)

    @Test
    fun onlyChordsThatTheLessonAsksAboutAreTaught() {
        val extra = SpeedRounds.TAUGHT.mapValues { (id, kinds) ->
            val asked = (1L..40L).flatMap { Lessons.create(id, it, SessionKind.LESSON).activities }
                .flatMap {
                    when (it) {
                        is KeysExercise -> listOf(it.chord)
                        is ChoiceExercise -> listOfNotNull(it.shownChord) + it.progression?.chords.orEmpty()
                        else -> emptyList()
                    }
                }.map(::kind).toSet()
            kinds.filter { it !in asked }
        }.filterValues { it.isNotEmpty() }.keys
        // These two ask about chords that are only written in the text of the question.
        assertEquals(setOf(LessonId.F01, LessonId.J08), extra)
    }

    @Test
    fun withoutCompletedLessonsThereIsNoRound() {
        assertTrue(SpeedRounds.kinds(LearningProgress()).isEmpty())
        assertTrue(SpeedRounds.kinds(completed(LessonId.C01)).isEmpty())
    }

    @Test
    fun onlyChordsOfCompletedLessonsComeOut() {
        val progress = completed(LessonId.A01, LessonId.A03)
        val kinds = SpeedRounds.kinds(progress)
        assertEquals(
            listOf(ChordQuality.MAJOR, ChordQuality.MINOR, ChordQuality.MINOR_SEVENTH).map { ChordKind(it) },
            kinds,
        )
        val questions = SpeedQuestions(kinds, Random(1))
        repeat(400) { assertTrue(kind(questions.next(1 + it % SpeedRounds.LEVELS).chord) in kinds) }
    }

    @Test
    fun everyQuestionHasFourDifferentAnswersAndOneIsRight() {
        val pools = SpeedRounds.TAUGHT.values + listOf(SpeedRounds.ORDER) + SpeedRounds.ORDER.map { listOf(it) }
        for ((seed, kinds) in pools.withIndex()) {
            val questions = SpeedQuestions(kinds, Random(seed))
            repeat(200) {
                val question = questions.next(1 + it / 50)
                assertEquals("$question", 4, question.options.toSet().size)
                assertEquals(SpeedQuestions.spell(question.chord), question.options[question.correct])
                assertTrue("$question", question.options.none { "##" in it || "bb" in it })
            }
        }
    }

    @Test
    fun eachLevelAddsChordsAndRoots() {
        assertEquals(listOf(1, 1, 2, 3, 4, 4), listOf(0, 3, 4, 8, 12, 40).map(SpeedRounds::level))
        val questions = SpeedQuestions(SpeedRounds.ORDER, Random(5))
        val levels = (1..SpeedRounds.LEVELS).map { level -> List(500) { questions.next(level).chord } }
        val kinds = levels.map { chords -> chords.map(::kind).toSet().size }
        assertEquals(kinds.sorted().distinct(), kinds)
        assertEquals(SpeedRounds.ORDER.size, kinds.last())
        assertTrue(levels.first().all { it.root.accidental == 0 })
        assertTrue(levels.last().any { it.root.accidental != 0 })
    }

    @Test
    fun theSameChordDoesNotComeTwiceInARow() {
        val questions = SpeedQuestions(SpeedRounds.kinds(completed(LessonId.A01)), Random(2))
        List(300) { questions.next(1).chord }.zipWithNext().forEach { (a, b) -> assertTrue(a != b) }
    }

    @Test
    fun theRecordIsKeptForEachSetOfChords() {
        val progress = LearningProgress().withRound(2, 9).withRound(2, 7).withRound(4, 5)
        assertEquals(9, progress.bestRound(2))
        assertEquals(5, progress.bestRound(4))
        assertEquals(0, progress.bestRound(5))
        assertEquals(LearningProgress(), LearningProgress().withRound(2, 0))
    }
}
