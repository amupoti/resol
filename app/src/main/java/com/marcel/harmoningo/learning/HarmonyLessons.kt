package com.marcel.harmoningo.learning

import com.marcel.harmoningo.R
import com.marcel.harmoningo.music.Letter
import com.marcel.harmoningo.music.NoteName
import com.marcel.harmoningo.music.TonalContext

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

    fun activities(id: LessonId, make: HarmonyExercises): List<Activity> = when (id) {
        LessonId.B01 -> listOf(
            Explanation("intro", res(R.string.b01_intro_title), res(R.string.b01_intro_body)),
            make.degreeNote("note1"),
            make.noteDegree("degree1"),
            Explanation("center", res(R.string.b01_center_title), res(R.string.b01_center_body), progression = inC(1, 6, 4, 5, 1)),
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
            else -> null
        }
}
