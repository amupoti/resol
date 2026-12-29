package com.amupoti.resol.ui

import androidx.lifecycle.ViewModel
import com.amupoti.resol.audio.SoundPlayer
import com.amupoti.resol.audio.SoundStep
import com.amupoti.resol.data.LearningProgressRepository
import com.amupoti.resol.learning.Answer
import com.amupoti.resol.learning.Exercise
import com.amupoti.resol.learning.Feedback
import com.amupoti.resol.learning.HarmonizeExercise
import com.amupoti.resol.learning.KeysExercise
import com.amupoti.resol.learning.LessonId
import com.amupoti.resol.learning.LessonSession
import com.amupoti.resol.learning.PracticeMode
import com.amupoti.resol.learning.ReviewScheduler
import com.amupoti.resol.learning.SessionKind
import java.time.LocalDate
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class LessonUiState(
    val session: LessonSession,
    val selectedOption: Int? = null,
    val selectedKeys: Set<Int> = emptySet(),
    /** The chord chosen for each note of a melody, and the note that gets the next one. */
    val harmony: Map<Int, Int> = emptyMap(),
    val slot: Int = 0,
    val feedback: Feedback? = null,
    val hintShown: Boolean = false,
    /** Buttons with note names instead of piano keys; kept for the whole lesson. */
    val notesAsButtons: Boolean = false,
    /** At the end of a lesson: whether there is more to practise in this mode. */
    val canPractice: Boolean = false,
) {
    val answer: Answer?
        get() = when (val activity = session.current) {
            is HarmonizeExercise -> activity.melody.indices.mapNotNull(harmony::get)
                .takeIf { it.size == activity.melody.size }?.let(Answer::Harmony)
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
        val session = repository.progress.value.unfinished(kind, id)
            ?.let(LessonSession::restore)
            ?: LessonSession.start(id, seed, kind)
        this.mode = mode
        moveTo(session.resume(mode))
    }

    /** What is due, or the review that was interrupted. Does nothing if both are empty. */
    fun openReview(mode: PracticeMode, seed: Long = Random.nextLong()) {
        val progress = repository.progress.value
        val session = progress.unfinished(SessionKind.REVIEW)
            ?.let(LessonSession::restore)
            ?: ReviewScheduler.queue(progress, today(), mode)
                .takeIf { it.isNotEmpty() }
                ?.let { LessonSession.review(it, seed) }
            ?: return
        this.mode = mode
        moveTo(session.resume(mode))
    }

    /** After a lesson, a round of new questions like its own; as many times as wanted. */
    fun practice(seeds: List<Long> = List(PRACTICE_SEEDS) { Random.nextLong() }) {
        _state.value?.session?.practice(mode, seeds)?.let(::moveTo)
    }

    fun skipEar() = _state.value?.let { moveTo(it.session.skipEar(mode)) }

    fun selfAssess(played: Boolean) =
        _state.value?.let { moveTo(it.session.selfAssess(played).next(mode)) }

    fun close() {
        player.stop()
        _state.value = null
    }

    fun play(steps: List<SoundStep>) = player.play(steps)

    /** Whether Android refused the last sound, for example during a call. */
    val soundBlocked: StateFlow<Boolean> get() = player.blocked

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

    fun selectSlot(slot: Int) = update { it.copy(slot = slot) }

    /** Gives the chord to the selected note and goes on to the next one without any. */
    fun placeChord(offer: Int) = update { ui ->
        val exercise = ui.session.current as? HarmonizeExercise ?: return@update ui
        if (ui.session.currentResult.solved) return@update ui
        val harmony = ui.harmony + (ui.slot to offer)
        val slots = exercise.melody.indices
        val next = slots.map { (ui.slot + it) % slots.count() }.firstOrNull { it !in harmony }
        ui.copy(harmony = harmony, slot = next ?: ui.slot, feedback = null)
    }

    fun switchKeyboard() = update { it.copy(notesAsButtons = !it.notesAsButtons) }

    fun check() = update { ui ->
        val answer = ui.answer ?: return@update ui
        val (session, feedback) = ui.session.submit(answer)
        if (feedback == null) return@update ui
        val exercise = session.current as Exercise
        repository.update { progress ->
            val saved = progress.withSession(session)
            if (session.currentResult.attempts > 1) return@update saved
            saved.recordAnswer(exercise.concept, exercise.modality, session.firstOutcome, today())
        }
        ui.copy(session = session, feedback = feedback)
    }

    /** Clears what was wrong and keeps the keys and the chords that were right. */
    fun retry() = update { ui ->
        val wrong = ui.feedback?.takeIf { !it.correct } ?: return@update ui
        ui.copy(
            selectedOption = null,
            selectedKeys = ui.selectedKeys - wrong.extraKeys,
            harmony = ui.harmony - wrong.wrongSlots,
            slot = wrong.wrongSlots.minOrNull() ?: ui.slot,
            feedback = null,
        )
    }

    fun showHint() = update { ui ->
        val session = ui.session.useHint()
        repository.update { it.withSession(session) }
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
                it.withSession(session)
            }
        }
        _state.value = LessonUiState(
            session,
            notesAsButtons = _state.value?.notesAsButtons ?: false,
            canPractice = session.finished && session.offersPractice(mode),
        )
    }

    private inline fun update(change: (LessonUiState) -> LessonUiState) {
        _state.value = _state.value?.let(change)
    }

    private companion object {
        const val PRACTICE_SEEDS = 8
    }
}
