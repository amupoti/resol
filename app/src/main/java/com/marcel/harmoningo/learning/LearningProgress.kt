package com.marcel.harmoningo.learning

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
    val due: Long? = null,
    val lastHelped: Boolean = false,
    /** A mistake that no later review has made up for yet. */
    val pendingMistake: Boolean = false,
    val attempts: Int = 0,
    val correct: Int = 0,
) {
    val consolidated: Boolean get() = level == MAX_LEVEL

    /** A date too far ahead can only come from a clock that was wrong: due as well. */
    fun isDue(today: LocalDate): Boolean {
        val wait = (due ?: return false) - today.toEpochDay()
        return wait <= 0 || wait > DAYS.last()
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
                level = (level - 1).coerceAtLeast(0), due = day + 1, pendingMistake = true,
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
        const val MAX_LEVEL = 3
        private val DAYS = longArrayOf(1, 1, 3, 7)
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
)

/** The whole stored document. New fields need a default value. */
@Serializable
data class LearningProgress(
    val format: Int = FORMAT,
    val lessons: Map<String, LessonProgress> = emptyMap(),
    val skills: Map<String, SkillProgress> = emptyMap(),
    val session: SavedSession? = null,
) {
    fun lesson(id: LessonId): LessonProgress? = lessons[id.name]

    fun isCompleted(id: LessonId): Boolean = (lesson(id)?.timesCompleted ?: 0) > 0

    fun skill(concept: Concept, modality: Modality): SkillProgress? =
        skills[skillKey(concept, modality)]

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
