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
        Progression(key, degrees.map(key::triad), showNumerals = true)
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
            Explanation("intro", res(R.string.b02_intro_title), res(R.string.b02_intro_body), progression = inC(1, 2, 3, 4, 5, 6, 7)),
            make.romanToChord("chord1"),
            make.chordToRoman("roman1"),
            make.outsider("outsider"),
            make.romanKeys("keys1", dominantSeventh = false),
            Explanation("seventh", res(R.string.b02_seventh_title), res(R.string.b02_seventh_body)),
            make.romanKeys("keys2", dominantSeventh = true),
            make.chordToRoman("roman2"),
            make.romanToChord("chord2"),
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
            else -> null
        }
}
