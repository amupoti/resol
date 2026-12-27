package com.marcel.harmoningo.data

import com.marcel.harmoningo.learning.LearningProgress
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.concurrent.Executor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** Reads and atomically replaces one JSON file. */
class LearningProgressStore(private val file: File) {
    data class Loaded(val progress: LearningProgress, val unreadableCopy: File?)

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    /** A file that cannot be understood is set aside, never overwritten. */
    fun load(): Loaded {
        if (!file.exists()) return Loaded(LearningProgress(), null)
        val progress = try {
            json.decodeFromString<LearningProgress>(file.readText())
        } catch (_: SerializationException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
        if (progress != null && progress.format <= LearningProgress.FORMAT) {
            return Loaded(progress, null)
        }
        val copy = freeName()
        Files.move(file.toPath(), copy.toPath())
        return Loaded(LearningProgress(), copy)
    }

    fun save(progress: LearningProgress) {
        val temporary = File(file.parentFile, file.name + ".tmp")
        FileOutputStream(temporary).use {
            it.write(json.encodeToString(progress).toByteArray())
            it.fd.sync()
        }
        Files.move(
            temporary.toPath(),
            file.toPath(),
            StandardCopyOption.ATOMIC_MOVE,
            StandardCopyOption.REPLACE_EXISTING,
        )
    }

    private fun freeName(): File = generateSequence(1) { it + 1 }
        .map { File(file.parentFile, "${file.nameWithoutExtension}.unreadable-$it.json") }
        .first { !it.exists() }
}

/**
 * The only writer of the progress file: there is one instance per process, and
 * [writer] must run its tasks one after another.
 */
class LearningProgressRepository(
    private val store: LearningProgressStore,
    private val writer: Executor,
) {
    private val loaded = store.load()
    private val _progress = MutableStateFlow(loaded.progress)
    val progress: StateFlow<LearningProgress> = _progress

    /** True when this start had to set aside a damaged or newer file. */
    val startedFromUnreadableFile: Boolean = loaded.unreadableCopy != null

    private val _saveFailed = MutableStateFlow(false)
    val saveFailed: StateFlow<Boolean> = _saveFailed

    @Synchronized
    fun update(change: (LearningProgress) -> LearningProgress) {
        val next = change(_progress.value)
        if (next == _progress.value) return
        _progress.value = next
        writer.execute {
            _saveFailed.value = try {
                store.save(next)
                false
            } catch (_: IOException) {
                true
            }
        }
    }
}
