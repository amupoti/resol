package com.marcel.harmoningo.ui

import androidx.lifecycle.ViewModel
import com.marcel.harmoningo.audio.SoundPlayer
import com.marcel.harmoningo.audio.SoundStep
import com.marcel.harmoningo.learning.Answer
import com.marcel.harmoningo.learning.Feedback
import com.marcel.harmoningo.learning.LessonId
import com.marcel.harmoningo.learning.LessonSession
import com.marcel.harmoningo.learning.SymbolLessons
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class LessonUiState(
    val session: LessonSession,
    val selectedOption: Int? = null,
    val feedback: Feedback? = null,
    val hintShown: Boolean = false,
)

class LessonViewModel(private val player: SoundPlayer) : ViewModel() {
    private val _state = MutableStateFlow<LessonUiState?>(null)

    /** Null while no lesson is open. */
    val state: StateFlow<LessonUiState?> = _state

    fun open(id: LessonId, seed: Long = Random.nextLong()) {
        _state.value = LessonUiState(LessonSession(SymbolLessons.create(id, seed)))
    }

    fun close() {
        player.stop()
        _state.value = null
    }

    fun play(steps: List<SoundStep>) = player.play(steps)

    fun selectOption(index: Int) = update { ui ->
        if (ui.session.currentResult.solved) ui else ui.copy(selectedOption = index, feedback = null)
    }

    fun check() = update { ui ->
        val answer = ui.selectedOption?.let { Answer.Choice(it) } ?: return@update ui
        val (session, feedback) = ui.session.submit(answer)
        if (feedback == null) ui else ui.copy(session = session, feedback = feedback)
    }

    fun showHint() = update { it.copy(session = it.session.useHint(), hintShown = true) }

    fun next() = update { ui ->
        if (!ui.session.canContinue) return@update ui
        player.stop()
        LessonUiState(ui.session.next())
    }

    private inline fun update(change: (LessonUiState) -> LessonUiState) {
        _state.value = _state.value?.let(change)
    }
}
