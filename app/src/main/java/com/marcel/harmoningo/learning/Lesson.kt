package com.marcel.harmoningo.learning

import androidx.annotation.StringRes
import com.marcel.harmoningo.audio.SoundStep
import com.marcel.harmoningo.music.Chord
import com.marcel.harmoningo.music.TonalContext

/** Stable identifiers: they are stored with the progress, so never rename them. */
enum class LessonId { A01, A02, A03, A04, A05, A06, A07, A08, A09, A10, B01, B02, B03, B04, B05, B06 }

/** What is being mastered, independently of the lesson that practises it. */
enum class Concept {
    TRIADS, SEVENTHS, MINOR_SEVENTH, DIMINISHED, AUGMENTED, HALF_AND_FULL_DIMINISHED,
    SUSPENDED, ADDED_NOTE, INVERSION, SCALE_DEGREES, DIATONIC_CHORDS,
    FUNCTIONS, CADENCES, SECONDARY_DOMINANT,
}

/**
 * Text that the screen translates. Raw is only for symbols, note names, numerals and
 * formulas: always in letters here, and written on screen with the chosen naming.
 */
sealed interface Label {
    data class Raw(val text: String) : Label
    data class Res(@param:StringRes val id: Int, val args: List<Label> = emptyList()) : Label
    data class Joined(val parts: List<Label>, val separator: String) : Label
}

fun raw(text: String): Label = Label.Raw(text)

fun res(@StringRes id: Int, vararg args: Label): Label = Label.Res(id, args.toList())

sealed interface Activity {
    /** Unique and stable inside its lesson. */
    val id: String
}

/** Something to read and explore; it is never scored. */
data class Explanation(
    override val id: String,
    val title: Label,
    val body: Label,
    val chords: List<Chord> = emptyList(),
    val progression: Progression? = null,
) : Activity

/** Played on a real piano. The app cannot check it, so it never affects mastery. */
data class RealPianoPractice(override val id: String, val chords: List<Chord>) : Activity

/** Anything with a right answer that the app can check. */
sealed interface Exercise : Activity {
    val concept: Concept
    val modality: Modality get() = Modality.THEORY
    val prompt: Label
    val hint: Label
    val explanation: Label

    /** Identifies the concrete generated question when a session is restored. */
    val key: String
}

/** Chords of a key in order, to see and to hear. */
data class Progression(
    val key: TonalContext,
    val chords: List<Chord>,
    /** The chord that a question asks about. */
    val focus: Int? = null,
    /** Leaves out the last chord until the question is solved. */
    val hideLast: Boolean = false,
    /** Show the numerals from the start: only when they are not the answer. */
    val showNumerals: Boolean = false,
) {
    val visibleChords: List<Chord> get() = if (hideLast) chords.dropLast(1) else chords
}

data class Option(val label: Label, val whyWrong: Label? = null)

data class ChoiceExercise(
    override val id: String,
    override val concept: Concept,
    override val prompt: Label,
    val options: List<Option>,
    val correct: Int,
    override val hint: Label,
    override val explanation: Label,
    /** Chord drawn with the question, when seeing it does not give the answer away. */
    val shownChord: Chord? = null,
    /** With sound this is an ear exercise: nothing on screen may reveal the answer. */
    val sound: SoundPrompt? = null,
    /** In an ear exercise it appears only once solved. */
    val progression: Progression? = null,
    override val key: String,
) : Exercise {
    override val modality: Modality
        get() = if (sound == null) Modality.THEORY else Modality.EAR
}

/** What an ear exercise plays; the notes of a single chord can also be heard one by one. */
data class SoundPrompt(val steps: List<SoundStep>)

/** Build the chord on screen, in any octave. A slash chord also asks for its bass. */
data class KeysExercise(
    override val id: String,
    override val concept: Concept,
    override val prompt: Label,
    val chord: Chord,
    override val hint: Label,
    override val explanation: Label,
    override val key: String,
) : Exercise

enum class SessionKind {
    LESSON,

    /** Only the listening that was left pending. */
    EAR,

    /** Questions about what is due today, from any lesson. */
    REVIEW,
}

data class Lesson(
    /** Null in a review. */
    val id: LessonId?,
    val kind: SessionKind,
    val contentVersion: Int,
    val activities: List<Activity>,
)
