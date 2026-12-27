package com.marcel.harmoningo.learning

import androidx.annotation.StringRes
import com.marcel.harmoningo.R
import com.marcel.harmoningo.music.Chord
import com.marcel.harmoningo.music.ChordQuality
import com.marcel.harmoningo.music.ChordQuality.ADDED_NINTH
import com.marcel.harmoningo.music.ChordQuality.AUGMENTED
import com.marcel.harmoningo.music.ChordQuality.DIMINISHED
import com.marcel.harmoningo.music.ChordQuality.DIMINISHED_SEVENTH
import com.marcel.harmoningo.music.ChordQuality.DOMINANT_SEVENTH
import com.marcel.harmoningo.music.ChordQuality.HALF_DIMINISHED
import com.marcel.harmoningo.music.ChordQuality.MAJOR
import com.marcel.harmoningo.music.ChordQuality.MAJOR_SEVENTH
import com.marcel.harmoningo.music.ChordQuality.MINOR
import com.marcel.harmoningo.music.ChordQuality.MINOR_SEVENTH
import com.marcel.harmoningo.music.ChordQuality.SUSPENDED_FOURTH
import com.marcel.harmoningo.music.ChordQuality.SUSPENDED_SECOND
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
            LessonId.A03 -> focused(
                make, Concept.MINOR_SEVENTH, listOf(MINOR_SEVENTH, MINOR_SEVENTH),
                known = listOf(MAJOR, MINOR, DOMINANT_SEVENTH, MAJOR_SEVENTH, MINOR_SEVENTH),
                title = R.string.a03_intro_title, body = R.string.a03_intro_body,
                examples = listOf(MINOR_SEVENTH, DOMINANT_SEVENTH), number = 7,
                ear = listOf(MINOR_SEVENTH, DOMINANT_SEVENTH, MAJOR_SEVENTH),
            )
            LessonId.A04 -> focused(
                make, Concept.DIMINISHED, listOf(DIMINISHED, DIMINISHED),
                known = listOf(MAJOR, MINOR, MINOR_SEVENTH, DIMINISHED),
                title = R.string.a04_intro_title, body = R.string.a04_intro_body,
                examples = listOf(MINOR, DIMINISHED), number = 5,
                ear = listOf(DIMINISHED, MINOR, MAJOR),
            )
            LessonId.A05 -> focused(
                make, Concept.AUGMENTED, listOf(AUGMENTED, AUGMENTED),
                known = listOf(MAJOR, MINOR, DIMINISHED, AUGMENTED),
                title = R.string.a05_intro_title, body = R.string.a05_intro_body,
                examples = listOf(MAJOR, AUGMENTED), number = 5,
                ear = listOf(AUGMENTED, MAJOR, DIMINISHED),
            )
            LessonId.A06 -> focused(
                make, Concept.HALF_AND_FULL_DIMINISHED,
                listOf(HALF_DIMINISHED, DIMINISHED_SEVENTH),
                known = listOf(MINOR_SEVENTH, DIMINISHED, HALF_DIMINISHED, DIMINISHED_SEVENTH),
                title = R.string.a06_intro_title, body = R.string.a06_intro_body,
                examples = listOf(HALF_DIMINISHED, DIMINISHED_SEVENTH), number = 7,
                ear = listOf(HALF_DIMINISHED, DIMINISHED_SEVENTH),
                examplesRoot = Letter.B,
            )
            LessonId.A07 -> focused(
                make, Concept.SUSPENDED, listOf(SUSPENDED_FOURTH, SUSPENDED_SECOND),
                known = listOf(MAJOR, MINOR, SUSPENDED_SECOND, SUSPENDED_FOURTH),
                title = R.string.a07_intro_title, body = R.string.a07_intro_body,
                examples = listOf(MAJOR, SUSPENDED_FOURTH, SUSPENDED_SECOND), number = 4,
                ear = listOf(SUSPENDED_FOURTH, SUSPENDED_SECOND, MAJOR),
            )
            LessonId.A08 -> focused(
                make, Concept.ADDED_NOTE, listOf(ADDED_NINTH, ADDED_NINTH),
                known = listOf(MAJOR, SUSPENDED_SECOND, MAJOR_SEVENTH, ADDED_NINTH),
                title = R.string.a08_intro_title, body = R.string.a08_intro_body,
                examples = listOf(ADDED_NINTH, SUSPENDED_SECOND), number = 9,
                ear = listOf(ADDED_NINTH, MAJOR, MAJOR_SEVENTH),
            )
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

    /** The common shape: explain, find the key note, read, build and listen. */
    private fun focused(
        make: ExerciseFactory,
        concept: Concept,
        focus: List<ChordQuality>,
        known: List<ChordQuality>,
        @StringRes title: Int,
        @StringRes body: Int,
        examples: List<ChordQuality>,
        number: Int,
        ear: List<ChordQuality>,
        examplesRoot: Letter = Letter.C,
    ): List<Activity> {
        val (first, second) = focus
        return listOf(
            Explanation(
                "intro", res(title), res(body), examples.map { Chord(NoteName(examplesRoot), it) },
            ),
            make.tone("tone", concept, first, number),
            make.formula("formula", concept, second, known),
            make.symbol("symbol", concept, first, known),
            make.keys("keys1", concept, first),
            make.keys("keys2", concept, second),
            make.symbol("symbol2", concept, second, known),
            make.ear("ear1", concept, first, ear),
            make.ear("ear2", concept, if (first == second) make.pick(ear) else second, ear),
            RealPianoPractice("piano", examples.map { Chord(NoteName(examplesRoot), it) }),
        )
    }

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
