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
            )
            LessonId.A04 -> focused(
                make, Concept.DIMINISHED, listOf(DIMINISHED, DIMINISHED),
                known = listOf(MAJOR, MINOR, MINOR_SEVENTH, DIMINISHED),
                title = R.string.a04_intro_title, body = R.string.a04_intro_body,
                examples = listOf(MINOR, DIMINISHED), number = 5,
            )
            LessonId.A05 -> focused(
                make, Concept.AUGMENTED, listOf(AUGMENTED, AUGMENTED),
                known = listOf(MAJOR, MINOR, DIMINISHED, AUGMENTED),
                title = R.string.a05_intro_title, body = R.string.a05_intro_body,
                examples = listOf(MAJOR, AUGMENTED), number = 5,
            )
            LessonId.A06 -> focused(
                make, Concept.HALF_AND_FULL_DIMINISHED,
                listOf(HALF_DIMINISHED, DIMINISHED_SEVENTH),
                known = listOf(MINOR_SEVENTH, DIMINISHED, HALF_DIMINISHED, DIMINISHED_SEVENTH),
                title = R.string.a06_intro_title, body = R.string.a06_intro_body,
                examples = listOf(HALF_DIMINISHED, DIMINISHED_SEVENTH), number = 7,
                examplesRoot = Letter.B,
            )
            LessonId.A07 -> focused(
                make, Concept.SUSPENDED, listOf(SUSPENDED_FOURTH, SUSPENDED_SECOND),
                known = listOf(MAJOR, MINOR, SUSPENDED_SECOND, SUSPENDED_FOURTH),
                title = R.string.a07_intro_title, body = R.string.a07_intro_body,
                examples = listOf(MAJOR, SUSPENDED_FOURTH, SUSPENDED_SECOND), number = 4,
            )
            LessonId.A08 -> focused(
                make, Concept.ADDED_NOTE, listOf(ADDED_NINTH, ADDED_NINTH),
                known = listOf(MAJOR, SUSPENDED_SECOND, MAJOR_SEVENTH, ADDED_NINTH),
                title = R.string.a08_intro_title, body = R.string.a08_intro_body,
                examples = listOf(ADDED_NINTH, SUSPENDED_SECOND), number = 9,
            )
            LessonId.A09 -> inversions(make)
            LessonId.A10 -> review(make)
        }
        return Lesson(
            id = id,
            kind = kind,
            contentVersion = CONTENT_VERSION,
            activities = when (kind) {
                SessionKind.LESSON -> activities
                SessionKind.EAR ->
                    activities.filter { it is Exercise && it.modality == Modality.EAR }
                SessionKind.REVIEW -> error("A review does not belong to a lesson")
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
        examplesRoot: Letter = Letter.C,
    ): List<Activity> {
        val (first, second) = focus
        val ear = EAR_CONTRAST.getValue(concept)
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

    private fun inversions(make: ExerciseFactory): List<Activity> {
        val concept = Concept.INVERSION
        val c = NoteName(Letter.C)
        val examples = listOf(Chord(c, MAJOR), Chord(c, MAJOR, bass = NoteName(Letter.E)))
        return listOf(
            Explanation(
                "intro", res(R.string.a09_intro_title), res(R.string.a09_intro_body), examples,
            ),
            make.slashNote("bass", concept, askBass = true),
            make.slashNote("root", concept, askBass = false),
            make.slashSymbol("symbol", concept),
            make.slashKeys("keys1", concept),
            make.slashSymbol("symbol2", concept),
            make.slashKeys("keys2", concept),
            RealPianoPractice("piano", examples),
        )
    }

    /** Every concept of the itinerary once, with other roots and in another order. */
    private fun review(make: ExerciseFactory): List<Activity> {
        val reading = CONCEPT_QUALITIES.entries.mapIndexed { index, (concept, qualities) ->
            val quality = make.pick(qualities)
            when ((index + make.pick(listOf(0, 1, 2))) % 3) {
                0 -> make.keys("r_$concept", concept, quality)
                1 -> make.symbol("r_$concept", concept, quality, ChordQuality.entries)
                else -> make.formula("r_$concept", concept, quality, ChordQuality.entries)
            }
        } + make.slashKeys("r_INVERSION", Concept.INVERSION)
        return listOf(
            Explanation("intro", res(R.string.a10_intro_title), res(R.string.a10_intro_body)),
        ) + make.shuffle(reading) + listOf(
            make.ear("ear1", Concept.SEVENTHS, make.pick(SEVENTHS), SEVENTHS),
            make.ear("ear2", Concept.TRIADS, make.pick(TRIADS), TRIADS),
        )
    }

    private val TRIADS = listOf(MAJOR, MINOR)
    private val SEVENTHS = listOf(DOMINANT_SEVENTH, MAJOR_SEVENTH)

    /** The qualities that each concept practises. */
    val CONCEPT_QUALITIES: Map<Concept, List<ChordQuality>> = linkedMapOf(
        Concept.TRIADS to TRIADS,
        Concept.SEVENTHS to SEVENTHS,
        Concept.MINOR_SEVENTH to listOf(MINOR_SEVENTH),
        Concept.DIMINISHED to listOf(DIMINISHED),
        Concept.AUGMENTED to listOf(AUGMENTED),
        Concept.HALF_AND_FULL_DIMINISHED to listOf(HALF_DIMINISHED, DIMINISHED_SEVENTH),
        Concept.SUSPENDED to listOf(SUSPENDED_SECOND, SUSPENDED_FOURTH),
        Concept.ADDED_NOTE to listOf(ADDED_NINTH),
    )

    /** What each concept is told apart from by ear. */
    val EAR_CONTRAST: Map<Concept, List<ChordQuality>> = mapOf(
        Concept.TRIADS to TRIADS,
        Concept.SEVENTHS to SEVENTHS,
        Concept.MINOR_SEVENTH to listOf(MINOR_SEVENTH, DOMINANT_SEVENTH, MAJOR_SEVENTH),
        Concept.DIMINISHED to listOf(DIMINISHED, MINOR, MAJOR),
        Concept.AUGMENTED to listOf(AUGMENTED, MAJOR, DIMINISHED),
        Concept.HALF_AND_FULL_DIMINISHED to listOf(HALF_DIMINISHED, DIMINISHED_SEVENTH),
        Concept.SUSPENDED to listOf(SUSPENDED_FOURTH, SUSPENDED_SECOND, MAJOR),
        Concept.ADDED_NOTE to listOf(ADDED_NINTH, MAJOR, MAJOR_SEVENTH),
    )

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
