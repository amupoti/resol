package com.amupoti.resol

import android.app.Application
import com.amupoti.resol.audio.ChordPlayer
import com.amupoti.resol.audio.SoundPlayer
import com.amupoti.resol.data.LearningProgressRepository
import com.amupoti.resol.data.LearningProgressStore
import java.io.File
import java.util.concurrent.Executors

/** Holds the objects that must exist only once in the process. */
class ReSolApplication : Application() {
    val soundPlayer: SoundPlayer by lazy { ChordPlayer(this) }

    val progressRepository: LearningProgressRepository by lazy {
        LearningProgressRepository(
            LearningProgressStore(File(filesDir, "learning_progress.json")),
            Executors.newSingleThreadExecutor(),
        )
    }
}
