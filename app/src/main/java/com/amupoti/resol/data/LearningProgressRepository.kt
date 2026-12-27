package com.amupoti.resol.data

import com.amupoti.resol.learning.LearningProgress
import com.amupoti.resol.learning.SkillProgress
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

    /** The old file could be neither read nor moved, and saving would destroy it. */
    private var stuck = false

    /** A file that cannot be understood is set aside, never overwritten. */
    fun load(): Loaded {
        if (!file.exists()) return Loaded(LearningProgress(), null)
        try {
            decode(file.readText())?.let { return Loaded(it, null) }
        } catch (_: IOException) {
            // The disk would not give it back; it is set aside like a damaged one.
        }
        val copy = freeName()
        try {
            Files.move(file.toPath(), copy.toPath())
        } catch (_: IOException) {
            stuck = true
            return Loaded(LearningProgress(), file)
        }
        return Loaded(LearningProgress(), copy)
    }

    fun encode(progress: LearningProgress): String = json.encodeToString(progress)

    /** Null when it is damaged or comes from a newer version. */
    fun decode(text: String): LearningProgress? = try {
        json.decodeFromString<LearningProgress>(text).takeIf { it.format <= LearningProgress.FORMAT }
    } catch (_: SerializationException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }

    fun save(progress: LearningProgress) {
        if (stuck) throw IOException("The previous progress could not be set aside")
        val temporary = File(file.parentFile, file.name + ".tmp")
        FileOutputStream(temporary).use {
            it.write(encode(progress).toByteArray())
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

    fun export(): String = store.encode(_progress.value)

    /**
     * Reads an exported file without using it yet. Any JSON object would pass for an empty
     * progress, so it must look like one of ours. Null when it does not.
     */
    fun read(exported: String): LearningProgress? = store.decode(exported)?.takeIf { progress ->
        exported.contains("\"format\"") && exported.contains("\"skills\"") &&
            progress.skills.values.all { it.level in 0..SkillProgress.MAX_LEVEL }
    }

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
