package com.amupoti.resol.learning

import com.amupoti.resol.music.ChordQuality
import java.time.LocalDate
import kotlin.random.Random

/** One thing to review: a concept, by reading or by ear. */
data class Skill(val concept: Concept, val modality: Modality) {
    val key: String get() = LearningProgress.skillKey(concept, modality)

    companion object {
        /** Null for keys written by a version that knew other concepts. */
        fun parse(key: String): Skill? {
            val concept = Concept.entries.find { it.name == key.substringBefore(':') }
            val modality = Modality.entries.find { it.name == key.substringAfter(':') }
            return if (concept == null || modality == null) null else Skill(concept, modality)
        }
    }
}

object ReviewScheduler {
    const val MAX_SKILLS = 8

    /** What is due today: mistakes first, then what needed help, then the weakest. */
    fun queue(progress: LearningProgress, today: LocalDate, mode: PracticeMode): List<Skill> =
        progress.skills.entries
            .filter { it.value.isDue(today) }
            .mapNotNull { (key, state) -> Skill.parse(key)?.let { it to state } }
            .filter { (skill, _) -> mode != PracticeMode.SILENT || skill.modality != Modality.EAR }
            .sortedWith(
                compareBy(
                    { (_, state) -> !state.pendingMistake },
                    { (_, state) -> !state.lastHelped },
                    { (_, state) -> state.level },
                    { (_, state) -> state.due },
                ),
            )
            .map { it.first }
            .take(MAX_SKILLS)
}

/** A short session made only of questions about the given skills. */
object ReviewLessons {
    private const val CONTENT_VERSION = 1
    private const val MIN_QUESTIONS = 4
    private const val VARIANTS = 12
    private const val MAX_TRIES = 12

    fun create(skills: List<Skill>, seed: Long): Lesson {
        val random = Random(seed)
        val make = ExerciseFactory(random)
        val harmony = HarmonyExercises(random)
        val count = if (skills.isEmpty()) 0 else maxOf(skills.size, MIN_QUESTIONS)
        val asked = mutableSetOf<String>()
        return Lesson(
            id = null,
            kind = SessionKind.REVIEW,
            contentVersion = CONTENT_VERSION,
            activities = List(count) {
                val skill = skills[it % skills.size]
                fun ask() = HarmonyLessons.question("r$it", skill, harmony, random.nextInt(VARIANTS))
                    ?: AdvancedLessons.question("r$it", skill, random)
                    ?: question("r$it", skill, make)
                var exercise = ask()
                repeat(MAX_TRIES) { if (exercise.key in asked) exercise = ask() }
                exercise.also { asked += it.key }
            },
        )
    }

    private fun question(id: String, skill: Skill, make: ExerciseFactory): Exercise {
        val concept = skill.concept
        if (concept == Concept.INVERSION) {
            return when (make.pick(listOf(0, 1, 2))) {
                0 -> make.slashNote(id, concept, askBass = make.flip())
                1 -> make.slashSymbol(id, concept)
                else -> make.slashKeys(id, concept)
            }
        }
        if (skill.modality == Modality.EAR) {
            val among = SymbolLessons.EAR_CONTRAST.getValue(concept)
            return make.ear(id, concept, make.pick(among), among)
        }
        val quality = make.pick(SymbolLessons.CONCEPT_QUALITIES.getValue(concept))
        val known = knownQualities(concept)
        return when (make.pick(listOf(0, 1, 2))) {
            0 -> make.keys(id, concept, quality)
            1 -> make.symbol(id, concept, quality, known)
            else -> make.formula(id, concept, quality, known)
        }
    }

    /** Never offers a chord type that is taught later than the reviewed one. */
    private fun knownQualities(concept: Concept): List<ChordQuality> =
        SymbolLessons.CONCEPT_QUALITIES.filterKeys { it <= concept }.values.flatten()
}
