package com.marcel.harmoningo.audio

import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.SystemClock
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.marcel.harmoningo.HarmoningoApplication
import com.marcel.harmoningo.MainActivity
import com.marcel.harmoningo.music.Note
import com.marcel.harmoningo.music.NoteName
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioLifecycleTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val app = instrumentation.targetContext.applicationContext as HarmoningoApplication
    private val long = NoteSynthesizer.chord(listOf(Note(NoteName.parse("A"), 4)), 8_000)

    private fun waitFor(condition: () -> Boolean): Boolean {
        val end = SystemClock.uptimeMillis() + 4_000
        while (SystemClock.uptimeMillis() < end) {
            if (condition()) return true
            SystemClock.sleep(10)
        }
        return false
    }

    private fun playLong() {
        instrumentation.runOnMainSync { app.soundPlayer.play(long) }
        assertTrue(waitFor { app.soundPlayer.playingStep.value == 0 })
    }

    @Test
    fun leavingTheAppStopsTheSound() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            playLong()
            scenario.moveToState(Lifecycle.State.CREATED)
            assertNull(app.soundPlayer.playingStep.value)
            scenario.moveToState(Lifecycle.State.RESUMED)
            assertNull("it does not start again by itself", app.soundPlayer.playingStep.value)
        }
    }

    /** A call or another player asks for the audio. */
    @Test
    fun anotherSoundStopsOursAndWeCanPlayAgain() {
        val audio = app.getSystemService(AudioManager::class.java)
        ActivityScenario.launch(MainActivity::class.java).use {
            playLong()
            val other = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setOnAudioFocusChangeListener { }.build()
            audio.requestAudioFocus(other)
            assertTrue(waitFor { app.soundPlayer.playingStep.value == null })
            audio.abandonAudioFocusRequest(other)
            playLong()
            instrumentation.runOnMainSync { app.soundPlayer.stop() }
        }
    }
}
