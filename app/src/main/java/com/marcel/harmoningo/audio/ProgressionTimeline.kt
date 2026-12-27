package com.marcel.harmoningo.audio

import com.marcel.harmoningo.music.Chord
import com.marcel.harmoningo.music.Voicing

/** When each chord of a progression sounds. Step N is chord N, so the screen can follow. */
object ProgressionTimeline {
    private const val CHORD_MS = 1100
    private const val LAST_MS = 2200
    private const val SILENCE_MS = 700

    fun steps(chords: List<Chord>): List<SoundStep> =
        Voicing.progression(chords).mapIndexed { index, notes ->
            SoundStep(notes, if (index == chords.lastIndex) LAST_MS else CHORD_MS)
        }

    /** First what sets the key, then a silence and then what is being asked about. */
    fun question(context: List<Chord>, asked: List<Chord>): List<SoundStep> {
        val all = steps(context + asked)
        return all.take(context.size) + SoundStep(emptyList(), SILENCE_MS) + all.drop(context.size)
    }
}
