package com.marcel.harmoningo.learning

import org.junit.Assert.assertEquals
import org.junit.Test

class CurriculumTest {
    private fun completed(vararg ids: LessonId) =
        LearningProgress(lessons = ids.associate { it.name to LessonProgress(1) })

    private fun recommendedAfter(vararg ids: LessonId) = Curriculum.recommended(completed(*ids))?.id

    @Test
    fun everyLessonAppearsOnce() {
        assertEquals(LessonId.entries.sorted(), Curriculum.lessons.map { it.id }.sorted())
    }

    @Test
    fun everythingCanBeCompletedFollowingTheRecommendation() {
        val done = mutableListOf<LessonId>()
        while (true) done += recommendedAfter(*done.toTypedArray()) ?: break
        assertEquals(Curriculum.lessons.map { it.id }, done)
    }

    @Test
    fun skippedLessonsAreNotSuggestedUntilTheEnd() {
        assertEquals(LessonId.C01, recommendedAfter(LessonId.B06))
        assertEquals(LessonId.A06, recommendedAfter(LessonId.A05))
        assertEquals(LessonId.B02, recommendedAfter(LessonId.B01, LessonId.A02))
        assertEquals(LessonId.A01, recommendedAfter(LessonId.K05))
    }

    @Test
    fun progressOfAnUnknownLessonIsIgnored() {
        val unknown = LearningProgress(lessons = mapOf("Z01" to LessonProgress(1)))
        assertEquals(LessonId.A01, Curriculum.recommended(unknown)!!.id)
    }

    @Test
    fun anInterruptedLessonIsRecommendedFirst() {
        val session = LessonSession.start(LessonId.A01, 1).save()
        val progress = completed(LessonId.A01, LessonId.A02).copy(session = session)
        assertEquals(LessonId.A01, Curriculum.recommended(progress)!!.id)
    }
}
