package com.marcel.harmoningo.learning

import androidx.annotation.StringRes
import com.marcel.harmoningo.music.Chord
import com.marcel.harmoningo.music.Note

/** Stable identifiers: they are stored with the progress, so never rename them. */
enum class LessonId { A01, A02, A03, A04, A05, A06, A07, A08, A09, A10, B01, B02 }

/** What is being mastered, independently of the lesson that practises it. */
enum class Concept {
    TRIADS, SEVENTHS, MINOR_SEVENTH, DIMINISHED, AUGMENTED, HALF_AND_FULL_DIMINISHED,
    SUSPENDED, ADDED_NOTE, INVERSION, SCALE_DEGREES, DIATONIC_CHORDS,
}

/** Text that the screen translates; symbols and note names stay raw. */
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
    override val key: String,
) : Exercise {
    override val modality: Modality
        get() = if (sound == null) Modality.THEORY else Modality.EAR
}

/** The chords to hear, in order, each one as concrete notes. */
data class SoundPrompt(val chords: List<List<Note>>)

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
