package com.amupoti.resol.learning

import kotlin.random.Random

/** Builds any lesson. The same id, seed and kind always give the same questions. */
object Lessons {
    /** Tries again, with the next random numbers, while a question appears twice. */
    private fun distinct(make: () -> List<Activity>): List<Activity> {
        var activities = make()
        repeat(MAX_TRIES) {
            val keys = activities.filterIsInstance<Exercise>().map { it.key }
            if (keys.size == keys.toSet().size) return activities
            activities = make()
        }
        return activities
    }

    private const val MAX_TRIES = 50

    fun create(id: LessonId, seed: Long, kind: SessionKind = SessionKind.LESSON): Lesson {
        val random = Random(seed)
        val (version, activities) = when (Curriculum.info(id).route) {
            Route.SYMBOLS -> SymbolLessons.CONTENT_VERSION to
                ExerciseFactory(random).let { make -> distinct { SymbolLessons.activities(id, make) } }
            Route.HARMONY -> HarmonyLessons.CONTENT_VERSION to
                HarmonyExercises(random).let { make -> distinct { HarmonyLessons.activities(id, make) } }
            else -> AdvancedLessons.CONTENT_VERSION to AdvancedLessons.activities(id, random)
        }
        return Lesson(
            id = id,
            kind = kind,
            contentVersion = version,
            activities = when (kind) {
                SessionKind.LESSON -> activities
                SessionKind.EAR ->
                    activities.filter { it is Exercise && it.modality == Modality.EAR }
                SessionKind.PRACTICE -> activities.filterIsInstance<Exercise>()
                SessionKind.REVIEW -> error("A review does not belong to a lesson")
            },
        )
    }
}
