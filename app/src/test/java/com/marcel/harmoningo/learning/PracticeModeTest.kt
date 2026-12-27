package com.marcel.harmoningo.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PracticeModeTest {
    private fun run(
        mode: PracticeMode,
        kind: SessionKind = SessionKind.LESSON,
        visit: (Activity) -> Unit = {},
    ): LessonSession {
        var session = LessonSession.start(LessonId.A02, 1, kind).adapt(mode)
        while (!session.finished) {
            val activity = session.current!!
            visit(activity)
            if (activity is Exercise) session = session.submit(rightAnswer(activity)).first
            session = session.next(mode)
        }
        return session
    }

    @Test
    fun silentModeFinishesWithoutAnySoundAndLeavesTheEarPending() {
        val session = run(PracticeMode.SILENT) {
            assertFalse(it is Exercise && it.modality == Modality.EAR)
            assertFalse(it is RealPianoPractice)
        }
        assertTrue(session.earSkipped)
        assertEquals(7, session.exerciseCount)
        val progress = LearningProgress().recordCompletion(session)
        assertTrue(progress.isCompleted(LessonId.A02))
        assertTrue(progress.lesson(LessonId.A02)!!.earPending)
        assertNull(progress.skill(Concept.SEVENTHS, Modality.EAR))

        val ear = run(PracticeMode.SOUND, SessionKind.EAR) {
            assertEquals(Modality.EAR, (it as Exercise).modality)
        }
        val done = progress.recordCompletion(ear).lesson(LessonId.A02)!!
        assertFalse(done.earPending)
        assertEquals(1, done.timesCompleted)
        assertEquals(7, done.lastExercises)
    }

    @Test
    fun pianoModeAddsSelfAssessmentThatNeverCounts() {
        var seen = 0
        val session = run(PracticeMode.PIANO) { if (it is RealPianoPractice) seen++ }
        assertEquals(1, seen)
        val index = session.lesson.activities.indexOfFirst { it is RealPianoPractice }
        val assessed = session.copy(index = index).selfAssess(true)
        assertEquals(true, assessed.currentResult.selfAssessed)
        assertEquals(session.exerciseCount, assessed.exerciseCount)
        assertEquals(session.firstTryCount, assessed.firstTryCount)
    }

    @Test
    fun changingToSilentInTheMiddleMovesPastTheListening() {
        val start = LessonSession.start(LessonId.A02, 1)
        val earIndex = start.lesson.activities
            .indexOfFirst { it is Exercise && it.modality == Modality.EAR }
        val restored = LessonSession.restore(start.copy(index = earIndex).save())!!
        val silent = restored.adapt(PracticeMode.SILENT)
        assertTrue(silent.finished)
        assertTrue(silent.earSkipped)
        assertEquals(restored, restored.adapt(PracticeMode.SOUND))
    }

    @Test
    fun onlyEarExercisesCanBeSkipped() {
        val theory = LessonSession.start(LessonId.A02, 1).next(PracticeMode.SOUND)
        assertEquals(theory, theory.skipEar(PracticeMode.SOUND))
        val ear = LessonSession.start(LessonId.A02, 1, SessionKind.EAR)
        assertEquals(1, ear.skipEar(PracticeMode.SOUND).index)
    }

    @Test
    fun soundIsTheDefaultMode() {
        assertEquals(PracticeMode.SOUND, PracticeMode.fromStoredValue(null))
        assertEquals(PracticeMode.PIANO, PracticeMode.fromStoredValue("PIANO"))
    }
}
