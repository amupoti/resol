package com.amupoti.resol.learning

import com.amupoti.resol.audio.NoteSynthesizer
import com.amupoti.resol.audio.ProgressionTimeline
import com.amupoti.resol.audio.SoundStep
import com.amupoti.resol.music.Chord
import com.amupoti.resol.music.Note
import com.amupoti.resol.music.NoteName
import com.amupoti.resol.music.RomanNumerals
import com.amupoti.resol.music.TonalContext
import kotlin.random.Random

/**
 * What can sound in a dictation, from easier to harder. A step is there once its [lessons],
 * the ones that explain its chords, are done. The names are stored: only add new ones.
 */
enum class DictationStep(
    val lessons: Set<LessonId>,
    val minor: Boolean,
    offers: String,
    val patterns: List<String>,
) {
    PRIMARY(
        setOf(LessonId.B02), minor = false, "I IV V",
        listOf("I IV V", "I V I", "I IV I", "I V IV", "IV V I", "V IV I"),
    ),
    WITH_SIXTH(
        setOf(LessonId.B02), minor = false, "I IV V vi",
        listOf("I V vi IV", "vi IV I V", "I vi IV V", "I IV vi V", "I IV V vi", "IV V vi I", "I V IV vi"),
    ),
    WITH_SECOND(
        setOf(LessonId.B02), minor = false, "I ii IV V vi",
        listOf("I vi ii V", "I ii V I", "ii V I vi", "I IV ii V", "vi ii V I", "I ii IV V", "I V ii IV"),
    ),
    WITH_THIRD(
        setOf(LessonId.B02), minor = false, "I ii iii IV V vi",
        listOf("I iii IV V", "iii vi ii V", "I iii vi IV", "I V vi iii", "vi iii IV I", "I iii ii V", "IV iii ii I"),
    ),
    MINOR(
        setOf(LessonId.E02), minor = true, "i III iv v VI VII",
        listOf("i VII VI VII", "i VI III VII", "i iv v i", "i iv VII III", "i VI iv v", "i III VII VI"),
    ),
    MINOR_DOMINANT(
        setOf(LessonId.E02, LessonId.E03), minor = true, "i iv v V VI VII",
        listOf("i iv V i", "i iv v i", "i VI V i", "i VI v i", "i VII VI V", "i VI iv V"),
    ),
    SEVENTHS(
        setOf(LessonId.F04), minor = false, "Imaj7 ii7 iii7 IVmaj7 V7 vi7",
        listOf(
            "ii7 V7 Imaj7", "Imaj7 vi7 ii7 V7", "iii7 vi7 ii7 V7", "Imaj7 IVmaj7 ii7 V7",
            "ii7 V7 Imaj7 vi7", "IVmaj7 iii7 ii7 Imaj7",
        ),
    ),
    APPLIED(
        setOf(LessonId.G01), minor = false, "I ii IV V7 vi V7/ii V7/V V7/vi",
        listOf("I V7/ii ii V7", "I V7/vi vi IV", "I V7/V V7 I", "I vi ii V7", "vi V7/V V7 I", "IV V7/vi vi V7"),
    ),
    APPLIED_ALL(
        setOf(LessonId.G01, LessonId.G02), minor = false, "I ii iii IV V7 vi V7/ii V7/iii V7/IV V7/vi",
        listOf("I V7/IV IV V7", "I V7/iii iii IV", "I V7/vi IV V7", "I V7/ii ii V7", "vi V7/IV IV I"),
    ),
    BORROWED(
        setOf(LessonId.H01, LessonId.H02), minor = false, "I IV iv V vi bVI bVII",
        listOf("I bVII IV I", "I IV iv I", "bVI bVII I", "I V IV iv", "I vi iv V", "I bVI bVII I", "vi iv bVII I"),
    ),
    ;

    val offers: List<String> = RomanNumerals.split(offers)
}

/** A progression to recognise by ear, knowing its key. [chords] are numerals. */
data class Dictation(val step: DictationStep, val key: TonalContext, val chords: List<String>) {
    val offers: List<Chord> = step.offers.map { RomanNumerals.chord(key, it) }

    /** For each chord, its position in [offers]. */
    val solution: List<Int> = chords.map(step.offers::indexOf)

    /** The tonic, which is the reference. */
    val reference: List<SoundStep> = NoteSynthesizer.chord(listOf(Note(key.tonic, 4)))

    val sound: List<SoundStep> = ProgressionTimeline.steps(solution.map(offers::get))

    /** The answer as it sounds; everything has to be chosen. */
    fun sound(answer: Map<Int, Int>): List<SoundStep> =
        ProgressionTimeline.steps(solution.indices.map { offers[answer.getValue(it)] })

    fun wrong(answer: Map<Int, Int>): Set<Int> = solution.indices.filter { answer[it] != solution[it] }.toSet()
}

object Dictations {
    /** Right at the first try, to go on to the next step. */
    const val TO_MASTER = 3

    fun steps(progress: LearningProgress): List<DictationStep> =
        DictationStep.entries.filter { step -> step.lessons.all(progress::isCompleted) }

    /** The first one still to be mastered or, with all of them mastered, the hardest. */
    fun suggested(progress: LearningProgress): DictationStep? {
        val steps = steps(progress)
        return steps.find { progress.dictationsRight(it) < TO_MASTER } ?: steps.lastOrNull()
    }

    /** Another key and another progression than those of [previous]. */
    fun next(step: DictationStep, random: Random, previous: Dictation? = null): Dictation {
        val keys = (if (step.minor) MINOR_KEYS else MAJOR_KEYS).map { TonalContext(NoteName.parse(it), step.minor) }
        return Dictation(
            step,
            keys.filter { it != previous?.key }.random(random),
            step.patterns.map(RomanNumerals::split).filter { it != previous?.chords }.random(random),
        )
    }

    private val MAJOR_KEYS = listOf("C", "G", "F", "D", "A", "Bb", "Eb")
    private val MINOR_KEYS = listOf("A", "E", "D", "B", "G", "C")
}
