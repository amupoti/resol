package com.amupoti.resol.audio

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** What the screens need from audio; tests replace it with a silent one. */
interface SoundPlayer {
    /** Index of the step that is sounding, or null when silent. */
    val playingStep: StateFlow<Int?>

    /** True when the last request got no sound because another app keeps the audio. */
    val blocked: StateFlow<Boolean>

    fun play(steps: List<SoundStep>)

    fun stop()
}

/**
 * One track at a time: a new request replaces the previous one. Stops when audio
 * focus is lost and when headphones are unplugged. Call from the main thread.
 */
class ChordPlayer(context: Context) : SoundPlayer {
    private val context = context.applicationContext
    private val audioManager = this.context.getSystemService(AudioManager::class.java)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _playingStep = MutableStateFlow<Int?>(null)
    override val playingStep: StateFlow<Int?> = _playingStep
    private val _blocked = MutableStateFlow(false)
    override val blocked: StateFlow<Boolean> = _blocked
    private var job: Job? = null

    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
        .build()

    override fun play(steps: List<SoundStep>) {
        stop()
        if (steps.isEmpty()) return
        job = scope.launch {
            val samples = withContext(Dispatchers.Default) { NoteSynthesizer.render(steps) }
            playSamples(samples, steps)
        }
    }

    override fun stop() {
        job?.cancel()
        job = null
        _playingStep.value = null
        _blocked.value = false
    }

    private suspend fun playSamples(samples: ShortArray, steps: List<SoundStep>) {
        val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(attributes)
            .setOnAudioFocusChangeListener { change -> if (change < 0) stop() }
            .build()
        if (audioManager.requestAudioFocus(focus) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            _blocked.value = true
            return
        }
        val unplugged = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) = stop()
        }
        ContextCompat.registerReceiver(
            context,
            unplugged,
            IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        var track: AudioTrack? = null
        try {
            track = createTrack(samples)
            track.play()
            val ends = steps.runningFold(0) { frame, step ->
                frame + NoteSynthesizer.frames(step.durationMs)
            }.drop(1)
            // The head position may stay a little short of the end on some devices.
            var stalled = 0
            var last = -1
            while (last < samples.size - 1 && stalled < STALL_LIMIT) {
                val head = track.playbackHeadPosition
                stalled = if (head == last) stalled + 1 else 0
                last = head
                _playingStep.value = ends.indexOfFirst { head < it }.takeIf { it >= 0 }
                delay(POLL_MS)
            }
        } finally {
            track?.release()
            context.unregisterReceiver(unplugged)
            audioManager.abandonAudioFocusRequest(focus)
            _playingStep.value = null
        }
    }

    private fun createTrack(samples: ShortArray): AudioTrack {
        val track = AudioTrack.Builder()
            .setAudioAttributes(attributes)
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(NoteSynthesizer.SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(samples.size * Short.SIZE_BYTES)
            .build()
        track.write(samples, 0, samples.size)
        return track
    }

    private companion object {
        const val POLL_MS = 30L
        const val STALL_LIMIT = 40
    }
}
