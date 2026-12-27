package com.marcel.harmoningo.learning

enum class LessonStatus { LOCKED, AVAILABLE, COMPLETED }

class ProgressionPolicy(private val lessons: List<LessonInfo> = Curriculum.lessons) {
    fun status(info: LessonInfo, progress: LearningProgress): LessonStatus = when {
        progress.isCompleted(info.id) -> LessonStatus.COMPLETED
        missing(info, progress).isEmpty() -> LessonStatus.AVAILABLE
        else -> LessonStatus.LOCKED
    }

    fun missing(info: LessonInfo, progress: LearningProgress): List<LessonId> =
        info.requires.filterNot(progress::isCompleted)

    /** The interrupted lesson, or the first one that can be started. */
    fun recommended(progress: LearningProgress): LessonInfo? {
        val interrupted = progress.session?.takeIf { it.kind == SessionKind.LESSON.name }
        return lessons.find { it.id.name == interrupted?.lessonId }
            ?: lessons.find { status(it, progress) == LessonStatus.AVAILABLE }
    }
}
