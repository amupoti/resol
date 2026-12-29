package com.amupoti.resol.ui

import androidx.lifecycle.ViewModel
import com.amupoti.resol.data.LearningProgressRepository
import com.amupoti.resol.learning.ChordKind
import com.amupoti.resol.learning.SpeedQuestion
import com.amupoti.resol.learning.SpeedQuestions
import com.amupoti.resol.learning.SpeedRounds
import com.amupoti.resol.music.Chord
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class SpeedRoundUiState(
    val kinds: List<ChordKind>,
    /** The record before this round, with these same types of chord. */
    val best: Int,
    /** Null before starting and once finished. */
    val question: SpeedQuestion? = null,
    val remainingMs: Long = SpeedRounds.DURATION_MS,
    val right: Int = 0,
    val missed: List<Chord> = emptyList(),
    /** The option just touched, while its correction is on screen. */
    val picked: Int? = null,
    val correctionMs: Long = 0,
) {
    val finished: Boolean get() = remainingMs <= 0
    val level: Int get() = SpeedRounds.level(right)
    val newRecord: Boolean get() = finished && right > best
}

/** The screen tells how much time goes by, so the clock stops when nobody is looking. */
class SpeedRoundViewModel(private val repository: LearningProgressRepository) : ViewModel() {
    private val _state = MutableStateFlow<SpeedRoundUiState?>(null)

    /** Null while no round is open. */
    val state: StateFlow<SpeedRoundUiState?> = _state
    private var questions: SpeedQuestions? = null

    fun open() {
        val progress = repository.progress.value
        val kinds = SpeedRounds.kinds(progress)
        if (kinds.isNotEmpty()) _state.value = SpeedRoundUiState(kinds, progress.bestRound(kinds.size))
    }

    fun start(seed: Long = Random.nextLong()) {
        open()
        val ready = _state.value ?: return
        val questions = SpeedQuestions(ready.kinds, Random(seed)).also { questions = it }
        _state.value = ready.copy(question = questions.next(ready.level))
    }

    /** One answer for each question; a second touch during the correction does nothing. */
    fun answer(option: Int) {
        val ui = _state.value ?: return
        val question = ui.question ?: return
        if (ui.picked != null) return
        val correct = option == question.correct
        _state.value = ui.copy(
            picked = option,
            right = ui.right + if (correct) 1 else 0,
            missed = if (correct) ui.missed else ui.missed + question.chord,
            correctionMs = if (correct) RIGHT_MS else WRONG_MS,
        )
    }

    fun tick(elapsedMs: Long) {
        val ui = _state.value ?: return
        if (ui.question == null) return
        val remaining = ui.remainingMs - elapsedMs
        val correction = ui.correctionMs - elapsedMs
        _state.value = when {
            remaining <= 0 -> {
                repository.update { it.withRound(ui.kinds.size, ui.right) }
                ui.copy(remainingMs = 0, question = null, picked = null)
            }
            ui.picked != null && correction <= 0 ->
                ui.copy(remainingMs = remaining, picked = null, question = questions!!.next(ui.level))
            else -> ui.copy(remainingMs = remaining, correctionMs = correction)
        }
    }

    fun close() {
        _state.value = null
    }

    private companion object {
        const val RIGHT_MS = 250L

        /** Enough to see the right answer, and what a mistake costs. */
        const val WRONG_MS = 1500L
    }
}
