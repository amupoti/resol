package com.marcel.harmoningo.ui

import androidx.lifecycle.ViewModel
import com.marcel.harmoningo.audio.SoundPlayer
import com.marcel.harmoningo.audio.SoundStep
import com.marcel.harmoningo.data.LearningProgressRepository
import com.marcel.harmoningo.learning.Answer
import com.marcel.harmoningo.learning.Exercise
import com.marcel.harmoningo.learning.Feedback
import com.marcel.harmoningo.learning.KeysExercise
import com.marcel.harmoningo.learning.LessonId
import com.marcel.harmoningo.learning.LessonSession
import com.marcel.harmoningo.learning.Modality
import java.time.LocalDate
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class LessonUiState(
    val session: LessonSession,
    val selectedOption: Int? = null,
    val selectedKeys: Set<Int> = emptySet(),
    val feedback: Feedback? = null,
    val hintShown: Boolean = false,
) {
    val answer: Answer?
        get() = when (session.current) {
            is KeysExercise -> selectedKeys.takeIf { it.isNotEmpty() }?.let(Answer::Keys)
            else -> selectedOption?.let(Answer::Choice)
        }
}

class LessonViewModel(
    private val player: SoundPlayer,
    private val repository: LearningProgressRepository,
    private val today: () -> LocalDate = LocalDate::now,
) : ViewModel() {
    private val _state = MutableStateFlow<LessonUiState?>(null)

    /** Null while no lesson is open. */
    val state: StateFlow<LessonUiState?> = _state

    /** Resumes the interrupted session of this lesson, or starts a new one. */
    fun open(id: LessonId, seed: Long = Random.nextLong()) {
        val session = repository.progress.value.session
            ?.takeIf { it.lessonId == id.name }
            ?.let(LessonSession::restore)
            ?: LessonSession.start(id, seed)
        _state.value = LessonUiState(session)
        repository.update { it.copy(session = session.save()) }
    }

    fun close() {
        player.stop()
        _state.value = null
    }

    fun play(steps: List<SoundStep>) = player.play(steps)

    fun selectOption(index: Int) = update { ui ->
        if (ui.session.currentResult.solved) ui else ui.copy(selectedOption = index, feedback = null)
    }

    fun toggleKey(midi: Int) = update { ui ->
        if (ui.session.currentResult.solved) return@update ui
        val keys = ui.selectedKeys
        ui.copy(selectedKeys = if (midi in keys) keys - midi else keys + midi, feedback = null)
    }

    fun check() = update { ui ->
        val answer = ui.answer ?: return@update ui
        val (session, feedback) = ui.session.submit(answer)
        if (feedback == null) return@update ui
        val exercise = session.current as Exercise
        repository.update { progress ->
            val saved = progress.copy(session = session.save())
            if (session.currentResult.attempts > 1) return@update saved
            saved.recordAnswer(exercise.concept, Modality.THEORY, session.firstOutcome, today())
        }
        ui.copy(session = session, feedback = feedback)
    }

    fun showHint() = update { ui ->
        val session = ui.session.useHint()
        repository.update { it.copy(session = session.save()) }
        ui.copy(session = session, hintShown = true)
    }

    fun next() = update { ui ->
        if (!ui.session.canContinue) return@update ui
        player.stop()
        val session = ui.session.next()
        repository.update {
            if (session.finished) {
                it.recordCompletion(session).copy(session = null)
            } else {
                it.copy(session = session.save())
            }
        }
        LessonUiState(session)
    }

    private inline fun update(change: (LessonUiState) -> LessonUiState) {
        _state.value = _state.value?.let(change)
    }
}
