package com.marcel.harmoningo

import android.app.Application
import com.marcel.harmoningo.audio.ChordPlayer
import com.marcel.harmoningo.audio.SoundPlayer

/** Holds the objects that must exist only once in the process. */
class HarmoningoApplication : Application() {
    val soundPlayer: SoundPlayer by lazy { ChordPlayer(this) }
}
