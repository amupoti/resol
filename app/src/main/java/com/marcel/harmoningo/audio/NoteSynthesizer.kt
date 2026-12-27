package com.marcel.harmoningo.audio

import com.marcel.harmoningo.music.Note
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/** Notes that start together, and how long until the next step starts. */
data class SoundStep(val notes: List<Note>, val durationMs: Int)

/** Deterministic, offline synthesis. A soft plucked tone, not a sampled piano. */
object NoteSynthesizer {
    const val SAMPLE_RATE = 44_100
    private const val ATTACK_SECONDS = 0.008
    private const val RELEASE_SECONDS = 0.06

    /** Leaves headroom for four or five simultaneous voices. */
    private const val VOICE_GAIN = 0.17
    private val HARMONICS = doubleArrayOf(1.0, 0.45, 0.22, 0.10, 0.05)

    fun chord(notes: List<Note>, durationMs: Int = 2200): List<SoundStep> =
        listOf(SoundStep(notes, durationMs))

    /** The notes one by one and then together. */
    fun arpeggio(notes: List<Note>): List<SoundStep> =
        notes.map { SoundStep(listOf(it), 480) } + SoundStep(notes, 2000)

    fun frames(durationMs: Int): Int = (durationMs.toLong() * SAMPLE_RATE / 1000).toInt()

    fun render(steps: List<SoundStep>): ShortArray {
        val output = ShortArray(steps.sumOf { frames(it.durationMs) })
        var start = 0
        for (step in steps) {
            val length = frames(step.durationMs)
            val mix = DoubleArray(length)
            step.notes.forEach { addVoice(mix, it.frequency) }
            for (i in 0 until length) {
                output[start + i] = (mix[i].coerceIn(-1.0, 1.0) * Short.MAX_VALUE).roundToInt().toShort()
            }
            start += length
        }
        return output
    }

    private fun addVoice(mix: DoubleArray, frequency: Double) {
        val total = HARMONICS.sum()
        HARMONICS.forEachIndexed { index, amplitude ->
            val harmonicFrequency = frequency * (index + 1)
            if (harmonicFrequency >= SAMPLE_RATE / 2.0) return@forEachIndexed
            // Recursive oscillator: one multiplication per sample instead of a sine.
            val step = 2 * PI * harmonicFrequency / SAMPLE_RATE
            val factor = 2 * cos(step)
            var previous = -sin(step)
            var current = 0.0
            // Higher harmonics fade faster, as in a struck string.
            val decay = exp(-(1.1 + 0.9 * index) / SAMPLE_RATE)
            var level = VOICE_GAIN * amplitude / total
            for (i in mix.indices) {
                mix[i] += current * level * edges(i, mix.size)
                val next = factor * current - previous
                previous = current
                current = next
                level *= decay
            }
        }
    }

    /** Short fades at both ends so that steps never click. */
    private fun edges(index: Int, size: Int): Double {
        val attack = index / (ATTACK_SECONDS * SAMPLE_RATE)
        val release = (size - 1 - index) / (RELEASE_SECONDS * SAMPLE_RATE)
        return min(1.0, min(attack, release))
    }
}
