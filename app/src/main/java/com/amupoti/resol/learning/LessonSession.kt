package com.amupoti.resol.learning

import kotlinx.serialization.Serializable

sealed interface Answer {
    data class Choice(val option: Int) : Answer

    /** Midi numbers of the pressed keys. */
    data class Keys(val midis: Set<Int>) : Answer

    /** For each note of the melody, the position of its chord among the ones on offer. */
    data class Harmony(val offers: List<Int>) : Answer
}

data class Feedback(
    val correct: Boolean,
    val detail: Label?,
    /** Pressed keys that do not belong to the chord. */
    val extraKeys: Set<Int> = emptySet(),
    /** Notes of a melody whose chord has to change. */
    val wrongSlots: Set<Int> = emptySet(),
)

/** The first answer is kept apart: finishing an activity is not mastering it. */
@Serializable
data class ActivityResult(
    val attempts: Int = 0,
    val firstTryCorrect: Boolean = false,
    val helped: Boolean = false,
    val solved: Boolean = false,
    /** Left for later, neither right nor wrong. */
    val skipped: Boolean = false,
    /** What the person said about playing it on a real piano; never checked. */
    val selfAssessed: Boolean? = null,
)

/** Immutable state of one run through a lesson. */
data class LessonSession(
    val lesson: Lesson,
    val seed: Long,
    val index: Int = 0,
    val results: Map<String, ActivityResult> = emptyMap(),
    /** Only in a review: what it was built from. */
    val skills: List<Skill> = emptyList(),
) {
    val finished: Boolean get() = index >= lesson.activities.size
    val current: Activity? get() = lesson.activities.getOrNull(index)
    val currentResult: ActivityResult get() = current?.let { results[it.id] } ?: ActivityResult()
    val canContinue: Boolean
        get() = current is Explanation || current is RealPianoPractice ||
            currentResult.solved || currentResult.skipped
    val earSkipped: Boolean
        get() = exercises.any { it.modality == Modality.EAR && results[it.id]?.solved != true }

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
        lesson.id?.name.orEmpty(), lesson.contentVersion, seed, index, results, questions(lesson),
        lesson.kind.name, skills.map { it.key },
    )

    fun next(mode: PracticeMode): LessonSession =
        if (canContinue) copy(index = index + 1).adapt(mode) else this

    /** The chosen answer is not stored, so a question already solved gives way to the next. */
    fun resume(mode: PracticeMode): LessonSession =
        if (currentResult.solved) next(mode) else adapt(mode)

    /** Moves past the activities that this mode leaves out, marking them as skipped. */
    fun adapt(mode: PracticeMode): LessonSession {
        var session = this
        while (true) {
            val activity = session.current ?: return session
            val started = session.currentResult.attempts > 0
            if (mode.includes(activity) || started) return session
            session = session.markSkipped().copy(index = session.index + 1)
        }
    }

    /** "I can't listen now": only for ear exercises. */
    fun skipEar(mode: PracticeMode): LessonSession {
        val exercise = current as? Exercise ?: return this
        if (exercise.modality != Modality.EAR || currentResult.solved) return this
        return markSkipped().next(mode)
    }

    fun selfAssess(played: Boolean): LessonSession {
        val activity = current as? RealPianoPractice ?: return this
        return copy(results = results + (activity.id to currentResult.copy(selfAssessed = played)))
    }

    private fun markSkipped(): LessonSession {
        val exercise = current as? Exercise ?: return this
        return copy(results = results + (exercise.id to currentResult.copy(skipped = true)))
    }

    /**
     * Another round about the same as this finished lesson. Of the given seeds it takes the
     * one that repeats the fewest questions. Null in a review, or if this mode leaves out
     * everything there is to ask.
     */
    fun practice(mode: PracticeMode, seeds: List<Long>): LessonSession? {
        val id = lesson.id?.takeIf { finished && offersPractice(mode) } ?: return null
        val asked = exercises.map { it.key }.toSet()
        return seeds.map { start(id, it, SessionKind.PRACTICE) }
            .minBy { round -> round.exercises.count { it.key in asked } }
            .adapt(mode)
    }

    /** Listening left pending goes on asking only about listening, so it offers no practice. */
    fun offersPractice(mode: PracticeMode): Boolean =
        lesson.kind in setOf(SessionKind.LESSON, SessionKind.PRACTICE) && exercises.any(mode::includes)

    companion object {
        fun start(id: LessonId, seed: Long, kind: SessionKind = SessionKind.LESSON) =
            LessonSession(Lessons.create(id, seed, kind), seed)

        fun review(skills: List<Skill>, seed: Long) =
            LessonSession(ReviewLessons.create(skills, seed), seed, skills = skills)

        /** Null when the content has changed and the same questions no longer exist. */
        fun restore(saved: SavedSession): LessonSession? {
            val kind = SessionKind.entries.find { it.name == saved.kind } ?: return null
            val fresh = if (kind == SessionKind.REVIEW) {
                review(saved.skills.map { Skill.parse(it) ?: return null }, saved.seed)
            } else {
                val id = LessonId.entries.find { it.name == saved.lessonId } ?: return null
                start(id, saved.seed, kind)
            }
            val lesson = fresh.lesson
            val same = lesson.contentVersion == saved.contentVersion &&
                questions(lesson) == saved.questions && saved.index in lesson.activities.indices
            return if (same) fresh.copy(index = saved.index, results = saved.results) else null
        }

        private fun questions(lesson: Lesson) =
            lesson.activities.map { if (it is Exercise) "${it.id}=${it.key}" else it.id }
    }
}
