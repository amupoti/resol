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
    /** Lessons whose theory must be completed first; pending listening never blocks. */
    val requires: List<LessonId>,
)

/** The guided order. Progress refers to ids, never to positions in this list. */
object Curriculum {
    val lessons: List<LessonInfo> = listOf(
        symbols(LessonId.A01, R.string.a01_name, R.string.a01_goal),
        symbols(LessonId.A02, R.string.a02_name, R.string.a02_goal, LessonId.A01),
        symbols(LessonId.A03, R.string.a03_name, R.string.a03_goal, LessonId.A02),
        symbols(LessonId.A04, R.string.a04_name, R.string.a04_goal, LessonId.A03),
        symbols(LessonId.A05, R.string.a05_name, R.string.a05_goal, LessonId.A04),
        symbols(LessonId.A06, R.string.a06_name, R.string.a06_goal, LessonId.A05),
        symbols(LessonId.A07, R.string.a07_name, R.string.a07_goal, LessonId.A06),
        symbols(LessonId.A08, R.string.a08_name, R.string.a08_goal, LessonId.A07),
        symbols(LessonId.A09, R.string.a09_name, R.string.a09_goal, LessonId.A08),
        symbols(LessonId.A10, R.string.a10_name, R.string.a10_goal, LessonId.A09),
        harmony(LessonId.B01, R.string.b01_name, R.string.b01_goal, LessonId.A06),
        harmony(LessonId.B02, R.string.b02_name, R.string.b02_goal, LessonId.B01),
        harmony(LessonId.B03, R.string.b03_name, R.string.b03_goal, LessonId.B02),
        harmony(LessonId.B04, R.string.b04_name, R.string.b04_goal, LessonId.B03),
        harmony(LessonId.B05, R.string.b05_name, R.string.b05_goal, LessonId.B04),
        harmony(LessonId.B06, R.string.b06_name, R.string.b06_goal, LessonId.B05),
    )

    private fun symbols(id: LessonId, name: Int, goal: Int, vararg requires: LessonId) =
        LessonInfo(id, Route.SYMBOLS, name, goal, requires.toList())

    private fun harmony(id: LessonId, name: Int, goal: Int, vararg requires: LessonId) =
        LessonInfo(id, Route.HARMONY, name, goal, requires.toList())

    fun info(id: LessonId): LessonInfo = lessons.first { it.id == id }
}
