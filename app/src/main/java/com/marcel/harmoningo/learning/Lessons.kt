package com.marcel.harmoningo.learning

import kotlin.random.Random

/** Builds any lesson. The same id, seed and kind always give the same questions. */
object Lessons {
    fun create(id: LessonId, seed: Long, kind: SessionKind = SessionKind.LESSON): Lesson {
        val random = Random(seed)
        val (version, activities) = when (Curriculum.info(id).route) {
            Route.SYMBOLS -> SymbolLessons.CONTENT_VERSION to
                SymbolLessons.activities(id, ExerciseFactory(random))
            Route.HARMONY -> HarmonyLessons.CONTENT_VERSION to
                HarmonyLessons.activities(id, HarmonyExercises(random))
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
                SessionKind.REVIEW -> error("A review does not belong to a lesson")
            },
        )
    }
}
