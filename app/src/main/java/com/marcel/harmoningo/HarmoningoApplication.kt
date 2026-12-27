package com.marcel.harmoningo

import android.app.Application
import com.marcel.harmoningo.audio.ChordPlayer
import com.marcel.harmoningo.audio.SoundPlayer
import com.marcel.harmoningo.data.LearningProgressRepository
import com.marcel.harmoningo.data.LearningProgressStore
import java.io.File
import java.util.concurrent.Executors

/** Holds the objects that must exist only once in the process. */
class HarmoningoApplication : Application() {
    val soundPlayer: SoundPlayer by lazy { ChordPlayer(this) }

    val progressRepository: LearningProgressRepository by lazy {
        LearningProgressRepository(
            LearningProgressStore(File(filesDir, "learning_progress.json")),
            Executors.newSingleThreadExecutor(),
        )
    }
}
