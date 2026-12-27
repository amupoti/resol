package com.marcel.harmoningo.learning

import kotlinx.serialization.Serializable

sealed interface Answer {
    data class Choice(val option: Int) : Answer

    /** Midi numbers of the pressed keys. */
    data class Keys(val midis: Set<Int>) : Answer
}

data class Feedback(
    val correct: Boolean,
    val detail: Label?,
    /** Pressed keys that do not belong to the chord. */
    val extraKeys: Set<Int> = emptySet(),
)

/** The first answer is kept apart: finishing an activity is not mastering it. */
@Serializable
data class ActivityResult(
    val attempts: Int = 0,
    val firstTryCorrect: Boolean = false,
    val helped: Boolean = false,
    val solved: Boolean = false,
)

/** Immutable state of one run through a lesson. */
data class LessonSession(
    val lesson: Lesson,
    val seed: Long,
    val index: Int = 0,
    val results: Map<String, ActivityResult> = emptyMap(),
) {
    val finished: Boolean get() = index >= lesson.activities.size
    val current: Activity? get() = lesson.activities.getOrNull(index)
    val currentResult: ActivityResult get() = current?.let { results[it.id] } ?: ActivityResult()
    val canContinue: Boolean get() = current is Explanation || currentResult.solved

    private val exercises get() = lesson.activities.filterIsInstance<Exercise>()
    val exerciseCount: Int get() = exercises.count { results[it.id]?.solved == true }
    val firstTryCount: Int
        get() = exercises.count { results[it.id]?.let { r -> r.firstTryCorrect && !r.helped } == true }

    /** A solved activity ignores further answers, so a double tap never counts twice. */
    fun submit(answer: Answer): Pair<LessonSession, Feedback?> {
        val exercise = current as? Exercise ?: return this to null
        val before = currentResult
        if (before.solved) return this to null
        val feedback = AnswerEvaluator.evaluate(exercise, answer)
        val after = before.copy(
            attempts = before.attempts + 1,
            firstTryCorrect = if (before.attempts == 0) feedback.correct else before.firstTryCorrect,
            solved = feedback.correct,
        )
        return copy(results = results + (exercise.id to after)) to feedback
    }

    fun useHint(): LessonSession {
        val exercise = current as? Exercise ?: return this
        // After the first answer the hint can no longer change what is recorded.
        if (currentResult.attempts > 0) return this
        return copy(results = results + (exercise.id to currentResult.copy(helped = true)))
    }

    /** How the first answer counts for the mastery of its concept. */
    val firstOutcome: Outcome
        get() = when {
            !currentResult.firstTryCorrect -> Outcome.WRONG
            currentResult.helped -> Outcome.HELPED
            else -> Outcome.CORRECT
        }

    fun save() = SavedSession(
        lesson.id.name, lesson.contentVersion, seed, index, results, questions(lesson),
    )

    fun next(): LessonSession = if (canContinue) copy(index = index + 1) else this

    companion object {
        fun start(id: LessonId, seed: Long) = LessonSession(SymbolLessons.create(id, seed), seed)

        /** Null when the content has changed and the same questions no longer exist. */
        fun restore(saved: SavedSession): LessonSession? {
            val id = LessonId.entries.find { it.name == saved.lessonId } ?: return null
            val lesson = SymbolLessons.create(id, saved.seed)
            val same = lesson.contentVersion == saved.contentVersion &&
                questions(lesson) == saved.questions && saved.index in lesson.activities.indices
            return if (same) LessonSession(lesson, saved.seed, saved.index, saved.results) else null
        }

        private fun questions(lesson: Lesson) =
            lesson.activities.map { if (it is Exercise) "${it.id}=${it.key}" else it.id }
    }
}
