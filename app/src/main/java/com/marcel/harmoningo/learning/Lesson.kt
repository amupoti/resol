package com.marcel.harmoningo.learning

import androidx.annotation.StringRes
import com.marcel.harmoningo.music.Chord

/** Stable identifiers: they are stored with the progress, so never rename them. */
enum class LessonId { A02 }

/** What is being mastered, independently of the lesson that practises it. */
enum class Concept { SEVENTHS }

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

/** Anything with a right answer that the app can check. */
sealed interface Exercise : Activity {
    val concept: Concept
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
    override val key: String,
) : Exercise

/** Build the chord on the on-screen keyboard; any octave is accepted. */
data class KeysExercise(
    override val id: String,
    override val concept: Concept,
    override val prompt: Label,
    val chord: Chord,
    override val hint: Label,
    override val explanation: Label,
    override val key: String,
) : Exercise

data class Lesson(
    val id: LessonId,
    val contentVersion: Int,
    val activities: List<Activity>,
)
