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
    val attempts: Int = 0,
    val correct: Int = 0,
) {
    val consolidated: Boolean get() = level == MAX_LEVEL

    fun isDue(today: LocalDate): Boolean = due != null && today.toEpochDay() >= due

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
            Outcome.WRONG -> base.copy(level = (level - 1).coerceAtLeast(0), due = day + 1)
            Outcome.HELPED -> base.copy(due = day + 1)
            Outcome.CORRECT -> {
                val dueNow = due == null || day >= due
                val newDay = lastLevelUp == null || day > lastLevelUp
                if (!dueNow || !newDay) return base
                val newLevel = (level + 1).coerceAtMost(MAX_LEVEL)
                base.copy(level = newLevel, lastLevelUp = day, due = day + DAYS[newLevel])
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
    val lessonId: String,
    val contentVersion: Int,
    val seed: Long,
    val index: Int,
    val results: Map<String, ActivityResult>,
    val questions: List<String>,
    val kind: String = SessionKind.LESSON.name,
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
        val id = session.lesson.id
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
