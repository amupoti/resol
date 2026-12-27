package com.marcel.harmoningo.learning

import androidx.annotation.StringRes
import com.marcel.harmoningo.R

enum class Route(@param:StringRes val title: Int) {
    SYMBOLS(R.string.route_symbols),
    HARMONY(R.string.route_harmony),
}

data class LessonInfo(
    val id: LessonId,
    val route: Route,
    @param:StringRes val name: Int,
    @param:StringRes val goal: Int,
)

/** The suggested order; every lesson is always open. Progress refers to ids, never to positions in this list. */
object Curriculum {
    val lessons: List<LessonInfo> = listOf(
        symbols(LessonId.A01, R.string.a01_name, R.string.a01_goal),
        symbols(LessonId.A02, R.string.a02_name, R.string.a02_goal),
        symbols(LessonId.A03, R.string.a03_name, R.string.a03_goal),
        symbols(LessonId.A04, R.string.a04_name, R.string.a04_goal),
        symbols(LessonId.A05, R.string.a05_name, R.string.a05_goal),
        symbols(LessonId.A06, R.string.a06_name, R.string.a06_goal),
        symbols(LessonId.A07, R.string.a07_name, R.string.a07_goal),
        symbols(LessonId.A08, R.string.a08_name, R.string.a08_goal),
        symbols(LessonId.A09, R.string.a09_name, R.string.a09_goal),
        symbols(LessonId.A10, R.string.a10_name, R.string.a10_goal),
        harmony(LessonId.B01, R.string.b01_name, R.string.b01_goal),
        harmony(LessonId.B02, R.string.b02_name, R.string.b02_goal),
        harmony(LessonId.B03, R.string.b03_name, R.string.b03_goal),
        harmony(LessonId.B04, R.string.b04_name, R.string.b04_goal),
        harmony(LessonId.B05, R.string.b05_name, R.string.b05_goal),
        harmony(LessonId.B06, R.string.b06_name, R.string.b06_goal),
    )

    private fun symbols(id: LessonId, name: Int, goal: Int) =
        LessonInfo(id, Route.SYMBOLS, name, goal)

    private fun harmony(id: LessonId, name: Int, goal: Int) =
        LessonInfo(id, Route.HARMONY, name, goal)

    fun info(id: LessonId): LessonInfo = lessons.first { it.id == id }

    /**
     * The interrupted lesson or, if there is none, the one after the furthest completed.
     * Whoever starts further on is not sent back to what they skipped until the end.
     */
    fun recommended(progress: LearningProgress): LessonInfo? {
        val interrupted = progress.session?.takeIf { it.kind == SessionKind.LESSON.name }
        lessons.find { it.id.name == interrupted?.lessonId }?.let { return it }
        val furthest = lessons.indexOfLast { progress.isCompleted(it.id) }
        return lessons.getOrNull(furthest + 1) ?: lessons.find { !progress.isCompleted(it.id) }
    }
}
