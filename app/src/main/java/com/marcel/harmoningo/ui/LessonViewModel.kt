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
import com.marcel.harmoningo.learning.PracticeMode
import com.marcel.harmoningo.learning.ReviewScheduler
import com.marcel.harmoningo.learning.SessionKind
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
    /** Buttons with note names instead of piano keys; kept for the whole lesson. */
    val notesAsButtons: Boolean = false,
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
    private var mode = PracticeMode.SOUND
    private val _state = MutableStateFlow<LessonUiState?>(null)

    /** Null while no lesson is open. */
    val state: StateFlow<LessonUiState?> = _state

    /** Resumes the interrupted session of this lesson, or starts a new one. */
    fun open(
        id: LessonId,
        mode: PracticeMode = PracticeMode.SOUND,
        kind: SessionKind = SessionKind.LESSON,
        seed: Long = Random.nextLong(),
    ) {
        val session = repository.progress.value.session
            ?.takeIf { it.lessonId == id.name && it.kind == kind.name }
            ?.let(LessonSession::restore)
            ?: LessonSession.start(id, seed, kind)
        this.mode = mode
        moveTo(session.adapt(mode))
    }

    /** What is due, or the review that was interrupted. Does nothing if both are empty. */
    fun openReview(mode: PracticeMode, seed: Long = Random.nextLong()) {
        val progress = repository.progress.value
        val session = progress.session
            ?.takeIf { it.kind == SessionKind.REVIEW.name }
            ?.let(LessonSession::restore)
            ?: ReviewScheduler.queue(progress, today(), mode)
                .takeIf { it.isNotEmpty() }
                ?.let { LessonSession.review(it, seed) }
            ?: return
        this.mode = mode
        moveTo(session.adapt(mode))
    }

    fun skipEar() = _state.value?.let { moveTo(it.session.skipEar(mode)) }

    fun selfAssess(played: Boolean) =
        _state.value?.let { moveTo(it.session.selfAssess(played).next(mode)) }

    fun close() {
        player.stop()
        _state.value = null
    }

    fun play(steps: List<SoundStep>) = player.play(steps)

    fun stopSound() = player.stop()

    /** Which step is sounding, so that the screen can follow a progression. */
    val playingStep: StateFlow<Int?> get() = player.playingStep

    fun selectOption(index: Int) = update { ui ->
        if (ui.session.currentResult.solved) ui else ui.copy(selectedOption = index, feedback = null)
    }

    fun toggleKey(midi: Int) = update { ui ->
        if (ui.session.currentResult.solved) return@update ui
        val keys = ui.selectedKeys
        ui.copy(selectedKeys = if (midi in keys) keys - midi else keys + midi, feedback = null)
    }

    fun switchKeyboard() = update { it.copy(notesAsButtons = !it.notesAsButtons) }

    fun check() = update { ui ->
        val answer = ui.answer ?: return@update ui
        val (session, feedback) = ui.session.submit(answer)
        if (feedback == null) return@update ui
        val exercise = session.current as Exercise
        repository.update { progress ->
            val saved = progress.copy(session = session.save())
            if (session.currentResult.attempts > 1) return@update saved
            saved.recordAnswer(exercise.concept, exercise.modality, session.firstOutcome, today())
        }
        ui.copy(session = session, feedback = feedback)
    }

    /** Clears what was wrong and keeps the keys that do belong to the chord. */
    fun retry() = update { ui ->
        val wrong = ui.feedback?.takeIf { !it.correct } ?: return@update ui
        ui.copy(
            selectedOption = null,
            selectedKeys = ui.selectedKeys - wrong.extraKeys,
            feedback = null,
        )
    }

    fun showHint() = update { ui ->
        val session = ui.session.useHint()
        repository.update { it.copy(session = session.save()) }
        ui.copy(session = session, hintShown = true)
    }

    fun next() {
        val session = _state.value?.session ?: return
        if (session.canContinue) moveTo(session.next(mode))
    }

    /** Shows another activity and stores the position, or the completion. */
    private fun moveTo(session: LessonSession) {
        player.stop()
        repository.update {
            if (session.finished) {
                it.recordCompletion(session).copy(session = null)
            } else {
                it.copy(session = session.save())
            }
        }
        _state.value =
            LessonUiState(session, notesAsButtons = _state.value?.notesAsButtons ?: false)
    }

    private inline fun update(change: (LessonUiState) -> LessonUiState) {
        _state.value = _state.value?.let(change)
    }
}
