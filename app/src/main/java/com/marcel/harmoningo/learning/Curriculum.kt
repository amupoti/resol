package com.marcel.harmoningo.learning

import androidx.annotation.StringRes
import com.marcel.harmoningo.R

enum class Route(@param:StringRes val title: Int) {
    SYMBOLS(R.string.route_symbols),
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
        LessonInfo(LessonId.A01, Route.SYMBOLS, R.string.a01_name, R.string.a01_goal, emptyList()),
        LessonInfo(
            LessonId.A02, Route.SYMBOLS, R.string.a02_name, R.string.a02_goal, listOf(LessonId.A01),
        ),
    )

    fun info(id: LessonId): LessonInfo = lessons.first { it.id == id }
}
