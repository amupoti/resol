package com.amupoti.resol.learning

import com.amupoti.resol.R
import com.amupoti.resol.music.Letter
import com.amupoti.resol.music.NoteName
import com.amupoti.resol.music.TonalContext

/** Itinerary B: chords inside a major key. */
object HarmonyLessons {
    /** Raise it when activities change: interrupted sessions of older versions restart. */
    const val CONTENT_VERSION = 1

    private fun inC(vararg degrees: Int) = TonalContext(NoteName(Letter.C)).let { key ->
        Progression(key, degrees.map { HarmonyExercises.chord(key, it) }, showNumerals = true)
    }

    /** Every degree without sevenths, as the text explains them. */
    private fun triadsOfC() = TonalContext(NoteName(Letter.C)).let { key ->
        Progression(key, key.triads, showNumerals = true)
    }

    private fun secondaryInC() = TonalContext(NoteName(Letter.C)).let { key ->
        val chords = listOf(key.triad(1), key.secondaryDominant, key.seventh(5), key.triad(1))
        Progression(key, chords, focus = 1, showNumerals = true)
    }

    fun activities(id: LessonId, make: HarmonyExercises): List<Activity> = when (id) {
        LessonId.B01 -> listOf(
            Explanation("intro", res(R.string.b01_intro_title), res(R.string.b01_intro_body)),
            make.degreeNote("note1"),
            make.noteDegree("degree1"),
            // Roman numerals come in the next lesson.
            Explanation(
                "center", res(R.string.b01_center_title), res(R.string.b01_center_body),
                progression = inC(1, 6, 4, 5, 1).copy(showNumerals = false),
            ),
            make.tonicOrRoot("tonic", askTonic = true),
            make.tonicOrRoot("root", askTonic = false),
            make.degreeNote("note2"),
            make.noteDegree("degree2"),
        )
        LessonId.B02 -> listOf(
            Explanation("intro", res(R.string.b02_intro_title), res(R.string.b02_intro_body), progression = triadsOfC()),
            make.romanToChord("chord1"),
            make.chordToRoman("roman1"),
            make.outsider("outsider"),
            make.romanKeys("keys1", dominantSeventh = false),
            Explanation("seventh", res(R.string.b02_seventh_title), res(R.string.b02_seventh_body)),
            make.romanKeys("keys2", dominantSeventh = true),
            make.chordToRoman("roman2"),
            make.romanToChord("chord2"),
        )
        LessonId.B03 -> listOf(
            Explanation(
                "intro", res(R.string.b03_intro_title), res(R.string.b03_intro_body),
                progression = inC(1, 4, 5, 1),
            ),
            make.functionOf("function1"),
            make.functionOf("function2"),
            Explanation("context", res(R.string.b03_context_title), res(R.string.b03_context_body)),
            make.sameChord("same"),
            make.functionSentence("sentence"),
            make.functionOf("function3"),
            make.earFunction("ear1"),
            make.earFunction("ear2"),
        )
        LessonId.B04 -> listOf(
            Explanation(
                "intro", res(R.string.b04_intro_title), res(R.string.b04_intro_body),
                progression = inC(2, 5, 1),
            ),
            make.leadingNote("leading"),
            make.completeCadence("complete"),
            make.cadenceToRomans("romans1"),
            make.romansToCadence("chords1"),
            make.cadenceToRomans("romans2"),
            make.earEnding("ear1"),
            make.earCadence("ear2"),
            RealPianoPractice("piano", inC(2, 5, 1).chords),
        )
        LessonId.B05 -> listOf(
            Explanation(
                "intro", res(R.string.b05_intro_title), res(R.string.b05_intro_body),
                progression = secondaryInC(),
            ),
            make.secondaryDominant("chord"),
            make.secondaryTarget("target"),
            Explanation(
                "note", res(R.string.b05_note_title), res(R.string.b05_note_body),
                chords = TonalContext(NoteName(Letter.C)).let { listOf(it.seventh(2), it.secondaryDominant) },
            ),
            make.chromaticNote("chromatic"),
            make.secondaryKeys("keys"),
            make.secondaryRole("role"),
            make.secondaryElsewhere("elsewhere"),
            make.earSecondary("ear1"),
            make.earSecondary("ear2"),
            RealPianoPractice("piano", secondaryInC().chords.drop(1)),
        )
        LessonId.B06 -> listOf(
            Explanation("intro", res(R.string.b06_intro_title), res(R.string.b06_intro_body)),
            make.tonicOrRoot("tonic", askTonic = true),
            make.chordToRoman("roman"),
            make.outsider("outsider"),
            make.functionOf("function"),
            make.sameChord("same"),
            make.romansToCadence("cadence"),
            make.romanKeys("keys", dominantSeventh = true),
            make.secondaryDominant("secondary"),
            make.secondaryRole("role"),
            make.earFunction("ear1"),
            make.earSecondary("ear2"),
        )
        else -> error("$id is not a harmony lesson")
    }

    /** One review question, or null when the concept is not taught here. */
    fun question(id: String, skill: Skill, make: HarmonyExercises, variant: Int): Exercise? =
        when (skill.concept) {
            Concept.SCALE_DEGREES -> when (variant % 3) {
                0 -> make.degreeNote(id)
                1 -> make.noteDegree(id)
                else -> make.tonicOrRoot(id, askTonic = variant % 2 == 0)
            }
            Concept.DIATONIC_CHORDS -> when (variant % 4) {
                0 -> make.romanToChord(id)
                1 -> make.chordToRoman(id)
                2 -> make.outsider(id)
                else -> make.romanKeys(id, dominantSeventh = variant > 5)
            }
            Concept.FUNCTIONS -> when {
                skill.modality == Modality.EAR -> make.earFunction(id)
                variant % 3 == 0 -> make.sameChord(id)
                variant % 3 == 1 -> make.functionSentence(id)
                else -> make.functionOf(id)
            }
            Concept.CADENCES -> when {
                skill.modality == Modality.EAR ->
                    if (variant % 2 == 0) make.earEnding(id) else make.earCadence(id)
                variant % 4 == 0 -> make.leadingNote(id)
                variant % 4 == 1 -> make.completeCadence(id)
                variant % 4 == 2 -> make.cadenceToRomans(id)
                else -> make.romansToCadence(id)
            }
            Concept.SECONDARY_DOMINANT -> when {
                skill.modality == Modality.EAR -> make.earSecondary(id)
                variant % 6 == 0 -> make.secondaryDominant(id)
                variant % 6 == 1 -> make.chromaticNote(id)
                variant % 6 == 2 -> make.secondaryTarget(id)
                variant % 6 == 3 -> make.secondaryKeys(id)
                variant % 6 == 4 -> make.secondaryRole(id)
                else -> make.secondaryElsewhere(id)
            }
            else -> null
        }
}
