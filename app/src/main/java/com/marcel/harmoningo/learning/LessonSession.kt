package com.marcel.harmoningo.learning

sealed interface Answer {
    data class Choice(val option: Int) : Answer
}

data class Feedback(val correct: Boolean, val detail: Label?)

/** The first answer is kept apart: finishing an activity is not mastering it. */
data class ActivityResult(
    val attempts: Int = 0,
    val firstTryCorrect: Boolean = false,
    val helped: Boolean = false,
    val solved: Boolean = false,
)

/** Immutable state of one run through a lesson. */
data class LessonSession(
    val lesson: Lesson,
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

    fun next(): LessonSession = if (canContinue) copy(index = index + 1) else this
}
