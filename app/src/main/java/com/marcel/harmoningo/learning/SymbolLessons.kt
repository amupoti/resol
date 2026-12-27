package com.marcel.harmoningo.learning

import com.marcel.harmoningo.R
import com.marcel.harmoningo.music.Chord
import com.marcel.harmoningo.music.ChordQuality
import com.marcel.harmoningo.music.ChordQuality.DOMINANT_SEVENTH
import com.marcel.harmoningo.music.ChordQuality.MAJOR
import com.marcel.harmoningo.music.ChordQuality.MAJOR_SEVENTH
import com.marcel.harmoningo.music.ChordQuality.MINOR
import com.marcel.harmoningo.music.Letter
import com.marcel.harmoningo.music.NoteName
import kotlin.random.Random

/** Itinerary A: reading and building chords. */
object SymbolLessons {
    /** Raise it when activities change: interrupted sessions of older versions restart. */
    const val CONTENT_VERSION = 4

    fun create(id: LessonId, seed: Long, kind: SessionKind = SessionKind.LESSON): Lesson {
        val make = ExerciseFactory(Random(seed))
        val activities = when (id) {
            LessonId.A01 -> triads(make)
            LessonId.A02 -> sevenths(make)
        }
        return Lesson(
            id = id,
            kind = kind,
            contentVersion = CONTENT_VERSION,
            activities = when (kind) {
                SessionKind.LESSON -> activities
                SessionKind.EAR ->
                    activities.filter { it is Exercise && it.modality == Modality.EAR }
            },
        )
    }

    private fun onC(vararg qualities: ChordQuality) = qualities.map { Chord(NoteName(Letter.C), it) }

    private fun triads(make: ExerciseFactory): List<Activity> {
        val known = listOf(MAJOR, MINOR)
        val concept = Concept.TRIADS
        return listOf(
            Explanation(
                "intro", res(R.string.a01_intro_title), res(R.string.a01_intro_body),
                onC(MAJOR, MINOR),
            ),
            make.tone("third", concept, MINOR, 3),
            make.symbol("symbol", concept, MINOR, known),
            make.keys("keysmajor", concept, MAJOR),
            make.keys("keysminor", concept, MINOR),
            make.ear("ear", concept, if (make.flip()) MAJOR else MINOR, known),
            RealPianoPractice("piano", onC(MAJOR, MINOR)),
        )
    }

    private fun sevenths(make: ExerciseFactory): List<Activity> {
        val known = listOf(MAJOR, MINOR, DOMINANT_SEVENTH, MAJOR_SEVENTH)
        val concept = Concept.SEVENTHS
        return listOf(
            Explanation(
                "intro", res(R.string.a02_intro_title), res(R.string.a02_intro_body),
                onC(DOMINANT_SEVENTH, MAJOR_SEVENTH),
            ),
            make.tone("tone7", concept, DOMINANT_SEVENTH, 7),
            make.tone("tonemaj7", concept, MAJOR_SEVENTH, 7),
            Explanation("rule", res(R.string.a02_rule_title), res(R.string.a02_rule_body)),
            make.formula("formula", concept, MAJOR_SEVENTH, known),
            make.symbol("symbol", concept, DOMINANT_SEVENTH, known),
            make.symbol("symbolmaj7", concept, MAJOR_SEVENTH, known),
            make.keys("keys7", concept, DOMINANT_SEVENTH),
            make.keys("keysmaj7", concept, MAJOR_SEVENTH),
            make.ear("ear7", concept, DOMINANT_SEVENTH, listOf(DOMINANT_SEVENTH, MAJOR_SEVENTH)),
            make.ear("earmaj7", concept, MAJOR_SEVENTH, listOf(MAJOR, DOMINANT_SEVENTH, MAJOR_SEVENTH)),
            RealPianoPractice("piano", onC(DOMINANT_SEVENTH, MAJOR_SEVENTH)),
        )
    }
}
