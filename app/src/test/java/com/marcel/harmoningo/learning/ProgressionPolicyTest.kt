package com.marcel.harmoningo.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionPolicyTest {
    private val policy = ProgressionPolicy()
    private fun completed(vararg ids: LessonId, earPending: Boolean = false) = LearningProgress(
        lessons = ids.associate { it.name to LessonProgress(1, earPending = earPending) },
    )

    @Test
    fun requirementsExistAppearBeforeAndHaveNoCycles() {
        val seen = mutableSetOf<LessonId>()
        Curriculum.lessons.forEach { info ->
            assertTrue("${info.id} requires a later lesson", seen.containsAll(info.requires))
            assertTrue("${info.id} is repeated", seen.add(info.id))
        }
        assertEquals(LessonId.entries.toSet(), seen)
    }

    @Test
    fun everythingCanBeCompletedFollowingTheRecommendation() {
        var progress = LearningProgress()
        val order = generateSequence { policy.recommended(progress) }
            .onEach { progress = completed(*(progress.lessons.keys.map(LessonId::valueOf) + it.id).toTypedArray()) }
            .map { it.id }.toList()
        assertEquals(Curriculum.lessons.map { it.id }, order)
    }

    @Test
    fun pendingListeningDoesNotLockTheNextLesson() {
        val a02 = Curriculum.info(LessonId.A02)
        assertEquals(LessonStatus.LOCKED, policy.status(a02, LearningProgress()))
        assertEquals(LessonStatus.AVAILABLE, policy.status(a02, completed(LessonId.A01, earPending = true)))
    }

    @Test
    fun progressFollowsIdsWhenTheListChanges() {
        val reordered = ProgressionPolicy(Curriculum.lessons.reversed())
        val a01 = Curriculum.info(LessonId.A01)
        assertEquals(LessonStatus.COMPLETED, reordered.status(a01, completed(LessonId.A01)))
        // Progress of a lesson that no longer exists is ignored, not fatal.
        val unknown = LearningProgress(lessons = mapOf("Z01" to LessonProgress(1)))
        assertEquals(LessonId.A01, policy.recommended(unknown)!!.id)
    }

    @Test
    fun anInterruptedLessonIsRecommendedFirst() {
        val session = LessonSession.start(LessonId.A01, 1).save()
        val progress = completed(LessonId.A01).copy(session = session)
        assertEquals(LessonId.A01, policy.recommended(progress)!!.id)
    }
}
