package com.amupoti.resol.audio

import com.amupoti.resol.music.Chord
import com.amupoti.resol.music.Note
import com.amupoti.resol.music.Voicing

/** When each chord of a progression sounds. Step N is chord N, so the screen can follow. */
object ProgressionTimeline {
    private const val CHORD_MS = 1100
    private const val LAST_MS = 2200
    private const val SILENCE_MS = 700

    fun steps(chords: List<Chord>): List<SoundStep> =
        Voicing.progression(chords).mapIndexed { index, notes ->
            SoundStep(notes, if (index == chords.lastIndex) LAST_MS else CHORD_MS)
        }

    /** A melody with the chords chosen so far below it; notes still without one sound alone. */
    fun harmonized(melody: List<Note>, chords: List<Chord?>): List<SoundStep> {
        val voices = Voicing.progression(chords.filterNotNull()).iterator()
        return melody.mapIndexed { index, note ->
            val below = if (chords[index] != null) voices.next() else emptyList()
            SoundStep(below + note, if (index == melody.lastIndex) LAST_MS else CHORD_MS)
        }
    }

    /** First what sets the key, then a silence and then what is being asked about. */
    fun question(context: List<Chord>, asked: List<Chord>): List<SoundStep> {
        val all = steps(context + asked)
        return all.take(context.size) + SoundStep(emptyList(), SILENCE_MS) + all.drop(context.size)
    }
}
