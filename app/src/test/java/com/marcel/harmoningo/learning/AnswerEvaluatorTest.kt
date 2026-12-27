package com.marcel.harmoningo.learning

import com.marcel.harmoningo.music.Chord
import com.marcel.harmoningo.music.ChordQuality
import com.marcel.harmoningo.music.NoteName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AnswerEvaluatorTest {
    private fun exercise(root: String, quality: ChordQuality) = KeysExercise(
        "k", Concept.SEVENTHS, raw(""), Chord(NoteName.parse(root), quality), raw(""), raw(""), "k",
    )

    private val c7 = exercise("C", ChordQuality.DOMINANT_SEVENTH)
    private fun check(exercise: KeysExercise, vararg midis: Int) =
        AnswerEvaluator.evaluate(exercise, Answer.Keys(midis.toSet()))

    @Test
    fun acceptsTheChordInAnyOctaveAndWithDoublings() {
        assertTrue(check(c7, 60, 64, 67, 70).correct)
        assertTrue(check(c7, 72, 64, 67, 82).correct)
        assertTrue(check(c7, 60, 64, 67, 70, 72).correct)
        assertNull(check(c7, 60, 64, 67, 70).detail)
    }

    @Test
    fun reportsMissingAndForeignKeys() {
        val feedback = check(c7, 60, 64, 67, 71)
        assertFalse(feedback.correct)
        assertEquals(setOf(71), feedback.extraKeys)
        assertEquals(2, (feedback.detail as Label.Joined).parts.size)
        assertFalse(check(c7, 60).correct)
        assertFalse(check(c7).correct)
    }

    @Test
    fun aSlashChordNeedsItsBassAndAPlainOneDoesNot() {
        val chord = Chord(NoteName.parse("C"), ChordQuality.MAJOR, NoteName.parse("E"))
        val cOverE = c7.copy(chord = chord)
        assertTrue(check(cOverE, 64, 67, 72).correct)
        assertTrue(check(cOverE, 64, 72, 79).correct)
        val rootPosition = check(cOverE, 60, 64, 67)
        assertFalse(rootPosition.correct)
        assertTrue(rootPosition.extraKeys.isEmpty())
        assertFalse(check(cOverE, 64, 67).correct)
        assertTrue(check(exercise("C", ChordQuality.MAJOR), 64, 67, 72).correct)
    }

    @Test
    fun pressingEverythingIsWrong() {
        assertFalse(check(c7, *(60..83).toList().toIntArray()).correct)
    }

    @Test
    fun theSameKeyIsRightWhateverItsName() {
        // Bb7 = Bb D F Ab: A#/Bb is key 70 and G#/Ab is key 68.
        assertTrue(check(exercise("Bb", ChordQuality.DOMINANT_SEVENTH), 70, 74, 77, 68).correct)
    }
}
