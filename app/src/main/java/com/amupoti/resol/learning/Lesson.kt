package com.amupoti.resol.learning

import androidx.annotation.StringRes
import com.amupoti.resol.audio.SoundStep
import com.amupoti.resol.music.Chord
import com.amupoti.resol.music.Note
import com.amupoti.resol.music.RomanNumerals
import com.amupoti.resol.music.TonalContext

/** Stable identifiers: they are stored with the progress, so never rename them. */
enum class LessonId {
    A01, A02, A03, A04, A05, A06, A07, A08, A09, A10,
    B01, B02, B03, B04, B05, B06,
    C01, C02, C03, C04, C05, C06, C07,
    D01, D02, D03, D04, D05,
    E01, E02, E03, E04,
    F01, F02, F03, F04, F05,
    G01, G02, G03, G04, G05,
    H01, H02, H03, H04, H05,
    I01, I02, I03, I04,
    J01, J02, J03, J04, J05, J06, J07, J08, J09,
    K01, K02, K03, K04, K05, K06, K07,
    L01, L02, L03, L04,
}

/** What is being mastered, independently of the lesson that practises it. */
enum class Concept {
    TRIADS, SEVENTHS, MINOR_SEVENTH, DIMINISHED, AUGMENTED, HALF_AND_FULL_DIMINISHED,
    SUSPENDED, ADDED_NOTE, INVERSION, SCALE_DEGREES, DIATONIC_CHORDS,
    FUNCTIONS, CADENCES, SECONDARY_DOMINANT,
    FIFTHS, KEY_SIGNATURES, RELATIVE_KEYS, RELATED_KEYS, DIATONIC_FIFTHS, TRANSPOSITION,
    LOOPS, TURNAROUNDS, ENDINGS, SUBSTITUTION,
    MINOR_SCALES, MINOR_CHORDS, MINOR_CADENCES,
    VOICE_LEADING, MOTION, GUIDE_TONES, BASS_LINES,
    APPLIED_DOMINANTS, RELATED_TWO_FIVE, DOMINANT_CHAINS, APPLIED_DIMINISHED,
    MINOR_PLAGAL, BORROWED_CHORDS, MODES,
    TONICIZATION, PIVOT_CHORDS, DISTANT_KEYS, ENHARMONIC,
    TENSIONS, ALTERED_DOMINANTS, TRITONE_SUBSTITUTION, BACKDOOR, ROOTLESS, BLUES,
    NEAPOLITAN, AUGMENTED_SIXTH, CHROMATIC_MEDIANTS, PEDAL_AND_QUARTAL, HARMONIZATION,
    ALT_DOMINANTS, CHORD_SCALES, BLUES_VARIANTS, SIXTH_TYPES, FREE_HARMONIZATION,
    MAJOR_SONGS, MINOR_SONGS, APPLIED_SONGS, BORROWED_SONGS,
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
    /** Shows the circle of fifths to explore. */
    val circle: Boolean = false,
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
    /** Written numerals, for chords that the key alone cannot name (V7/ii, bVI, vi = ii). */
    val numerals: List<String>? = null,
    /** The key is what is being asked, so it is not written until solved. */
    val hideKey: Boolean = false,
) {
    fun numeral(index: Int): String? = numerals?.get(index) ?: key.roman(chords[index])

    val visibleChords: List<Chord> get() = if (hideLast) chords.dropLast(1) else chords
}

/** The circle of fifths in a question: the lit keys and the one left out until solved. */
data class CirclePrompt(val lit: Set<Int> = emptySet(), val hidden: Int? = null)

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
    val circle: CirclePrompt? = null,
    /** Where the chords come from, with a link to listen to it. */
    val song: Song? = null,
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

/** Choose a chord for every note of a melody. Any choice that follows the rules is right. */
data class HarmonizeExercise(
    override val id: String,
    override val concept: Concept,
    override val prompt: Label,
    val tonality: TonalContext,
    val melody: List<Note>,
    /** Numerals of the chords on offer. */
    val offers: List<String>,
    /** Whether at least one chord must come from the parallel minor key. */
    val needsBorrowed: Boolean,
    override val hint: Label,
    override val explanation: Label,
    override val key: String,
) : Exercise {
    val chords: List<Chord> get() = offers.map { RomanNumerals.chord(tonality, it) }
}

enum class SessionKind {
    LESSON,

    /** Only the listening that was left pending. */
    EAR,

    /** Questions about what is due today, from any lesson. */
    REVIEW,

    /** More questions like those of a lesson just finished, without its explanations. */
    PRACTICE,
}

data class Lesson(
    /** Null in a review. */
    val id: LessonId?,
    val kind: SessionKind,
    val contentVersion: Int,
    val activities: List<Activity>,
)
