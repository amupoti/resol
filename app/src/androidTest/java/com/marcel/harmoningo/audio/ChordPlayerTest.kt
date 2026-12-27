package com.marcel.harmoningo.audio

import android.os.SystemClock
import androidx.test.platform.app.InstrumentationRegistry
import com.marcel.harmoningo.music.Note
import com.marcel.harmoningo.music.NoteName
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChordPlayerTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val player = ChordPlayer(instrumentation.targetContext)
    private val a4 = Note(NoteName.parse("A"), 4)

    private fun onMain(block: () -> Unit) = instrumentation.runOnMainSync(block)

    private fun waitFor(timeoutMs: Long = 4_000, condition: () -> Boolean): Boolean {
        val end = SystemClock.uptimeMillis() + timeoutMs
        while (SystemClock.uptimeMillis() < end) {
            if (condition()) return true
            SystemClock.sleep(10)
        }
        return false
    }

    @After
    fun tearDown() = onMain { player.stop() }

    @Test
    fun reportsEachStepAndThenSilence() {
        onMain { player.play(listOf(SoundStep(listOf(a4), 400), SoundStep(listOf(a4), 400))) }
        assertTrue(waitFor { player.playingStep.value == 0 })
        assertTrue(waitFor { player.playingStep.value == 1 })
        assertTrue(waitFor { player.playingStep.value == null })
    }

    @Test
    fun stopsAtOnceAndSurvivesFastRepeatedTaps() {
        onMain { repeat(30) { player.play(NoteSynthesizer.chord(listOf(a4), 1500)) } }
        assertTrue(waitFor { player.playingStep.value == 0 })
        onMain { player.stop() }
        assertNull(player.playingStep.value)
        SystemClock.sleep(200)
        assertEquals(null, player.playingStep.value)
    }
}
