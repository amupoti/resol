package com.amupoti.resol.learning

import java.time.LocalDate
import kotlinx.serialization.Serializable

/** Theory and ear are mastered separately. */
enum class Modality { THEORY, EAR }

enum class Outcome { CORRECT, HELPED, WRONG }

/** Mastery of one concept in one modality. Dates are epoch days in local time. */
@Serializable
data class SkillProgress(
    val level: Int = 0,
    val lastAttempt: Long? = null,
    val lastLevelUp: Long? = null,
    /** Several mistakes in one lesson take away a single level. */
    val lastLevelDown: Long? = null,
    val due: Long? = null,
    val lastHelped: Boolean = false,
    /** A mistake that no later review has made up for yet. */
    val pendingMistake: Boolean = false,
    val attempts: Int = 0,
    val correct: Int = 0,
) {
    val consolidated: Boolean get() = level >= CONSOLIDATED

    /** A date too far ahead can only come from a clock that was wrong: due as well. */
    fun isDue(today: LocalDate): Boolean {
        val wait = (due ?: return false) - today.toEpochDay()
        return wait <= 0 || wait > maxOf(7, DAYS[level.coerceIn(0, MAX_LEVEL)])
    }

    /** Only the first answer to each question counts; see the level table in the plan. */
    fun after(outcome: Outcome, today: LocalDate): SkillProgress {
        val day = today.toEpochDay()
        val base = copy(
            lastAttempt = day,
            attempts = attempts + 1,
            correct = correct + if (outcome == Outcome.CORRECT) 1 else 0,
            lastHelped = outcome == Outcome.HELPED,
        )
        return when (outcome) {
            Outcome.WRONG -> base.copy(
                level = if (lastLevelDown == day) level else (level - 1).coerceAtLeast(0),
                lastLevelDown = day,
                due = day + 1,
                pendingMistake = true,
            )
            Outcome.HELPED -> base.copy(due = day + 1)
            Outcome.CORRECT -> {
                if (due != null && !isDue(today)) return base
                val newDay = lastLevelUp == null || day > lastLevelUp
                // The clock went back: no level, but it must not stay due for ever either.
                if (!newDay) return base.copy(due = day + 1)
                val newLevel = (level + 1).coerceAtMost(MAX_LEVEL)
                base.copy(
                    level = newLevel,
                    lastLevelUp = day,
                    due = day + DAYS[newLevel],
                    pendingMistake = false,
                )
            }
        }
    }

    companion object {
        private const val CONSOLIDATED = 3

        /** With the whole course done, short intervals alone would never let the queue empty. */
        private val DAYS = longArrayOf(1, 1, 3, 7, 14, 30, 60)
        val MAX_LEVEL = DAYS.lastIndex
    }
}

@Serializable
data class LessonProgress(
    val timesCompleted: Int = 0,
    val contentVersion: Int = 0,
    val lastExercises: Int = 0,
    val lastFirstTry: Int = 0,
    /** Listening skipped the last time; it does not block the theory. */
    val earPending: Boolean = false,
)

/** Enough to rebuild the same questions, and to notice when that is impossible. */
@Serializable
data class SavedSession(
    /** Empty in a review, which is rebuilt from [skills]. */
    val lessonId: String,
    val contentVersion: Int,
    val seed: Long,
    val index: Int,
    val results: Map<String, ActivityResult>,
    val questions: List<String>,
    val kind: String = SessionKind.LESSON.name,
    val skills: List<String> = emptyList(),
) {
    /** There is at most one unfinished session of each lesson, and one review. */
    val slot: String get() = slot(kind, lessonId)
    val started: Boolean get() = index > 0 || results.isNotEmpty()

    companion object {
        fun slot(kind: String, lessonId: String) = "$kind:$lessonId"
    }
}

/** The [step] of a lesson left halfway that comes next, counted from 1. */
data class Halfway(val step: Int, val total: Int) {
    val fraction: Float get() = (step - 1).toFloat() / total
}

/** The whole stored document. New fields need a default value. */
@Serializable
data class LearningProgress(
    val format: Int = FORMAT,
    val lessons: Map<String, LessonProgress> = emptyMap(),
    val skills: Map<String, SkillProgress> = emptyMap(),
    /** The one used last. */
    val session: SavedSession? = null,
    /** Others left halfway, by [SavedSession.slot]. */
    val paused: Map<String, SavedSession> = emptyMap(),
    /**
     * Best one-minute round by how many types of chord could come out: learning a new one
     * makes the round harder, so it starts a record of its own.
     */
    val bestRounds: Map<Int, Int> = emptyMap(),
    /** Dictations right at the first try, by the name of their step. */
    val dictations: Map<String, Int> = emptyMap(),
) {
    fun unfinished(kind: SessionKind, id: LessonId? = null): SavedSession? {
        val slot = SavedSession.slot(kind.name, id?.name.orEmpty())
        return session?.takeIf { it.slot == slot } ?: paused[slot]
    }

    /** Extra practice is not kept to resume: its answers count, but there is nothing to finish. */
    fun withSession(session: LessonSession): LearningProgress =
        if (session.lesson.kind == SessionKind.PRACTICE) this else withSession(session.save())

    /** Opening another lesson keeps the one that was halfway. */
    fun withSession(current: SavedSession): LearningProgress {
        val before = session?.takeIf { it.slot != current.slot && it.started }
        val others = if (before == null) paused else paused + (before.slot to before)
        return copy(session = current, paused = others - current.slot)
    }

    /** Null as well when the lesson has changed since: opening it starts again. */
    fun halfway(id: LessonId): Halfway? {
        val session = unfinished(SessionKind.LESSON, id)?.takeIf { it.started }
            ?.let(LessonSession::restore) ?: return null
        val done = session.index + if (session.currentResult.solved) 1 else 0
        val total = session.lesson.activities.size
        return Halfway((done + 1).coerceAtMost(total), total)
    }

    fun lesson(id: LessonId): LessonProgress? = lessons[id.name]

    fun isCompleted(id: LessonId): Boolean = (lesson(id)?.timesCompleted ?: 0) > 0

    fun skill(concept: Concept, modality: Modality): SkillProgress? =
        skills[skillKey(concept, modality)]

    fun bestRound(kinds: Int): Int = bestRounds[kinds] ?: 0

    fun withRound(kinds: Int, right: Int): LearningProgress =
        if (right <= bestRound(kinds)) this else copy(bestRounds = bestRounds + (kinds to right))

    fun dictationsRight(step: DictationStep): Int = dictations[step.name] ?: 0

    fun withDictation(step: DictationStep): LearningProgress =
        copy(dictations = dictations + (step.name to dictationsRight(step) + 1))

    fun recordAnswer(
        concept: Concept,
        modality: Modality,
        outcome: Outcome,
        today: LocalDate,
    ): LearningProgress {
        val skill = (skill(concept, modality) ?: SkillProgress()).after(outcome, today)
        return copy(skills = skills + (skillKey(concept, modality) to skill))
    }

    fun recordCompletion(session: LessonSession): LearningProgress {
        val id = session.lesson.id ?: return this
        if (session.lesson.kind == SessionKind.PRACTICE) return this
        if (session.lesson.kind == SessionKind.EAR) {
            val before = lesson(id) ?: return this
            val after = before.copy(earPending = session.earSkipped)
            return copy(lessons = lessons + (id.name to after))
        }
        return copy(
            lessons = lessons + (
                id.name to LessonProgress(
                    timesCompleted = (lesson(id)?.timesCompleted ?: 0) + 1,
                    contentVersion = session.lesson.contentVersion,
                    lastExercises = session.exerciseCount,
                    lastFirstTry = session.firstTryCount,
                    earPending = session.earSkipped,
                )
            ),
        )
    }

    companion object {
        const val FORMAT = 1

        fun skillKey(concept: Concept, modality: Modality) = "${concept.name}:${modality.name}"
    }
}
