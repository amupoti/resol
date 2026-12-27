package com.amupoti.resol.learning

import androidx.annotation.StringRes
import com.amupoti.resol.R

enum class Route(@param:StringRes val title: Int) {
    SYMBOLS(R.string.route_symbols),
    HARMONY(R.string.route_harmony),
    CIRCLE(R.string.route_circle),
    PROGRESSIONS(R.string.route_progressions),
    MINOR(R.string.route_minor),
    VOICES(R.string.route_voices),
    DOMINANTS(R.string.route_dominants),
    COLOURS(R.string.route_colours),
    MODULATION(R.string.route_modulation),
    JAZZ(R.string.route_jazz),
    CHROMATIC(R.string.route_chromatic),
    SONGS(R.string.route_songs),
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
        LessonInfo(LessonId.C01, Route.CIRCLE, R.string.c01_name, R.string.c01_goal),
        LessonInfo(LessonId.C02, Route.CIRCLE, R.string.c02_name, R.string.c02_goal),
        LessonInfo(LessonId.C03, Route.CIRCLE, R.string.c03_name, R.string.c03_goal),
        LessonInfo(LessonId.C04, Route.CIRCLE, R.string.c04_name, R.string.c04_goal),
        LessonInfo(LessonId.C05, Route.CIRCLE, R.string.c05_name, R.string.c05_goal),
        LessonInfo(LessonId.C06, Route.CIRCLE, R.string.c06_name, R.string.c06_goal),
        LessonInfo(LessonId.C07, Route.CIRCLE, R.string.c07_name, R.string.c07_goal),
        LessonInfo(LessonId.D01, Route.PROGRESSIONS, R.string.d01_name, R.string.d01_goal),
        LessonInfo(LessonId.D02, Route.PROGRESSIONS, R.string.d02_name, R.string.d02_goal),
        LessonInfo(LessonId.D03, Route.PROGRESSIONS, R.string.d03_name, R.string.d03_goal),
        LessonInfo(LessonId.D04, Route.PROGRESSIONS, R.string.d04_name, R.string.d04_goal),
        LessonInfo(LessonId.D05, Route.PROGRESSIONS, R.string.d05_name, R.string.d05_goal),
        LessonInfo(LessonId.E01, Route.MINOR, R.string.e01_name, R.string.e01_goal),
        LessonInfo(LessonId.E02, Route.MINOR, R.string.e02_name, R.string.e02_goal),
        LessonInfo(LessonId.E03, Route.MINOR, R.string.e03_name, R.string.e03_goal),
        LessonInfo(LessonId.E04, Route.MINOR, R.string.e04_name, R.string.e04_goal),
        LessonInfo(LessonId.F01, Route.VOICES, R.string.f01_name, R.string.f01_goal),
        LessonInfo(LessonId.F02, Route.VOICES, R.string.f02_name, R.string.f02_goal),
        LessonInfo(LessonId.F03, Route.VOICES, R.string.f03_name, R.string.f03_goal),
        LessonInfo(LessonId.F04, Route.VOICES, R.string.f04_name, R.string.f04_goal),
        LessonInfo(LessonId.F05, Route.VOICES, R.string.f05_name, R.string.f05_goal),
        LessonInfo(LessonId.G01, Route.DOMINANTS, R.string.g01_name, R.string.g01_goal),
        LessonInfo(LessonId.G02, Route.DOMINANTS, R.string.g02_name, R.string.g02_goal),
        LessonInfo(LessonId.G03, Route.DOMINANTS, R.string.g03_name, R.string.g03_goal),
        LessonInfo(LessonId.G04, Route.DOMINANTS, R.string.g04_name, R.string.g04_goal),
        LessonInfo(LessonId.G05, Route.DOMINANTS, R.string.g05_name, R.string.g05_goal),
        LessonInfo(LessonId.H01, Route.COLOURS, R.string.h01_name, R.string.h01_goal),
        LessonInfo(LessonId.H02, Route.COLOURS, R.string.h02_name, R.string.h02_goal),
        LessonInfo(LessonId.H03, Route.COLOURS, R.string.h03_name, R.string.h03_goal),
        LessonInfo(LessonId.H04, Route.COLOURS, R.string.h04_name, R.string.h04_goal),
        LessonInfo(LessonId.H05, Route.COLOURS, R.string.h05_name, R.string.h05_goal),
        LessonInfo(LessonId.I01, Route.MODULATION, R.string.i01_name, R.string.i01_goal),
        LessonInfo(LessonId.I02, Route.MODULATION, R.string.i02_name, R.string.i02_goal),
        LessonInfo(LessonId.I03, Route.MODULATION, R.string.i03_name, R.string.i03_goal),
        LessonInfo(LessonId.I04, Route.MODULATION, R.string.i04_name, R.string.i04_goal),
        LessonInfo(LessonId.J01, Route.JAZZ, R.string.j01_name, R.string.j01_goal),
        LessonInfo(LessonId.J02, Route.JAZZ, R.string.j02_name, R.string.j02_goal),
        LessonInfo(LessonId.J03, Route.JAZZ, R.string.j03_name, R.string.j03_goal),
        LessonInfo(LessonId.J04, Route.JAZZ, R.string.j04_name, R.string.j04_goal),
        LessonInfo(LessonId.J05, Route.JAZZ, R.string.j05_name, R.string.j05_goal),
        LessonInfo(LessonId.J07, Route.JAZZ, R.string.j07_name, R.string.j07_goal),
        LessonInfo(LessonId.J08, Route.JAZZ, R.string.j08_name, R.string.j08_goal),
        LessonInfo(LessonId.J06, Route.JAZZ, R.string.j06_name, R.string.j06_goal),
        LessonInfo(LessonId.J09, Route.JAZZ, R.string.j09_name, R.string.j09_goal),
        LessonInfo(LessonId.K01, Route.CHROMATIC, R.string.k01_name, R.string.k01_goal),
        LessonInfo(LessonId.K02, Route.CHROMATIC, R.string.k02_name, R.string.k02_goal),
        LessonInfo(LessonId.K06, Route.CHROMATIC, R.string.k06_name, R.string.k06_goal),
        LessonInfo(LessonId.K03, Route.CHROMATIC, R.string.k03_name, R.string.k03_goal),
        LessonInfo(LessonId.K04, Route.CHROMATIC, R.string.k04_name, R.string.k04_goal),
        LessonInfo(LessonId.K05, Route.CHROMATIC, R.string.k05_name, R.string.k05_goal),
        LessonInfo(LessonId.K07, Route.CHROMATIC, R.string.k07_name, R.string.k07_goal),
        LessonInfo(LessonId.L01, Route.SONGS, R.string.l01_name, R.string.l01_goal),
        LessonInfo(LessonId.L02, Route.SONGS, R.string.l02_name, R.string.l02_goal),
        LessonInfo(LessonId.L03, Route.SONGS, R.string.l03_name, R.string.l03_goal),
        LessonInfo(LessonId.L04, Route.SONGS, R.string.l04_name, R.string.l04_goal),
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
