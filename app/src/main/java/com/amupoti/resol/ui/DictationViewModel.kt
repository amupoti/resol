package com.amupoti.resol.ui

import androidx.lifecycle.ViewModel
import com.amupoti.resol.audio.SoundPlayer
import com.amupoti.resol.audio.SoundStep
import com.amupoti.resol.data.LearningProgressRepository
import com.amupoti.resol.learning.Dictation
import com.amupoti.resol.learning.DictationStep
import com.amupoti.resol.learning.Dictations
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class DictationSound { REFERENCE, DICTATION, ANSWER }

data class DictationUiState(
    val steps: List<DictationStep>,
    val step: DictationStep,
    /** Null before starting. */
    val dictation: Dictation? = null,
    /** The offer chosen for each chord, and the chord that gets the next one. */
    val answer: Map<Int, Int> = emptyMap(),
    val slot: Int = 0,
    /** The chords corrected as wrong and not changed yet. */
    val wrong: Set<Int> = emptySet(),
    val attempts: Int = 0,
    val solved: Boolean = false,
    /** Solved by looking at the solution. */
    val shown: Boolean = false,
    /** The step that comes next, when this answer has just mastered the current one. */
    val promotedTo: DictationStep? = null,
    val right: Int = 0,
    val total: Int = 0,
    /** What was played last, and how many steps go before its first chord. */
    val sound: DictationSound = DictationSound.DICTATION,
    val lead: Int = 0,
) {
    val complete: Boolean get() = answer.size == dictation?.solution?.size
}

/** Dictations one after another until the person leaves; only what is mastered is stored. */
class DictationViewModel(
    private val player: SoundPlayer,
    private val repository: LearningProgressRepository,
    private val random: Random = Random.Default,
) : ViewModel() {
    private val _state = MutableStateFlow<DictationUiState?>(null)

    /** Null while no dictation is open. */
    val state: StateFlow<DictationUiState?> = _state
    val playingStep: StateFlow<Int?> get() = player.playingStep
    val soundBlocked: StateFlow<Boolean> get() = player.blocked

    fun open() {
        val progress = repository.progress.value
        val suggested = Dictations.suggested(progress) ?: return
        _state.value = DictationUiState(Dictations.steps(progress), suggested)
    }

    fun choose(step: DictationStep) = update { if (it.dictation == null) it.copy(step = step) else it }

    /** The first dictation or the following one: the reference sounds, and then the chords. */
    fun next() {
        val ui = _state.value ?: return
        if (ui.dictation != null && !ui.solved) return
        val step = ui.promotedTo ?: ui.step
        val dictation = Dictations.next(step, random, ui.dictation)
        val before = dictation.reference + SoundStep(emptyList(), PAUSE_MS)
        _state.value = DictationUiState(
            ui.steps, step, dictation, right = ui.right, total = ui.total, lead = before.size,
        )
        player.play(before + dictation.sound)
    }

    /** A second touch stops it. */
    fun play(sound: DictationSound) {
        val ui = _state.value ?: return
        val dictation = ui.dictation ?: return
        val again = player.playingStep.value != null && ui.sound == sound
        player.stop()
        if (again || (sound == DictationSound.ANSWER && !ui.complete)) return
        _state.value = ui.copy(sound = sound, lead = 0)
        player.play(
            when (sound) {
                DictationSound.REFERENCE -> dictation.reference
                DictationSound.DICTATION -> dictation.sound
                DictationSound.ANSWER -> dictation.sound(ui.answer)
            },
        )
    }

    fun selectSlot(slot: Int) = update { if (it.solved) it else it.copy(slot = slot) }

    /** Gives the chord to the selected place and goes on to the next one that needs it. */
    fun place(offer: Int) = update { ui ->
        val places = ui.dictation?.solution?.indices ?: return@update ui
        if (ui.solved) return@update ui
        val answer = ui.answer + (ui.slot to offer)
        val wrong = ui.wrong - ui.slot
        val next = places.map { (ui.slot + it) % places.count() }.firstOrNull { it !in answer || it in wrong }
        ui.copy(answer = answer, wrong = wrong, slot = next ?: ui.slot)
    }

    fun check() = update { ui ->
        val dictation = ui.dictation ?: return@update ui
        if (ui.solved || !ui.complete) return@update ui
        val wrong = dictation.wrong(ui.answer)
        if (wrong.isNotEmpty()) {
            return@update ui.copy(wrong = wrong, slot = wrong.min(), attempts = ui.attempts + 1)
        }
        val firstTry = ui.attempts == 0
        if (firstTry) repository.update { it.withDictation(ui.step) }
        val mastered = firstTry && repository.progress.value.dictationsRight(ui.step) == Dictations.TO_MASTER
        ui.copy(
            wrong = emptySet(),
            attempts = ui.attempts + 1,
            solved = true,
            promotedTo = if (mastered) ui.steps.getOrNull(ui.steps.indexOf(ui.step) + 1) else null,
            right = ui.right + if (firstTry) 1 else 0,
            total = ui.total + 1,
        )
    }

    fun showSolution() = update { ui ->
        val dictation = ui.dictation ?: return@update ui
        if (ui.solved || ui.attempts == 0) return@update ui
        ui.copy(
            answer = dictation.solution.withIndex().associate { it.index to it.value },
            wrong = emptySet(), solved = true, shown = true, total = ui.total + 1,
        )
    }

    fun close() {
        player.stop()
        _state.value = null
    }

    private inline fun update(change: (DictationUiState) -> DictationUiState) {
        _state.value = _state.value?.let(change)
    }

    private companion object {
        const val PAUSE_MS = 700
    }
}
