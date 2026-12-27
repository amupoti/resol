package com.amupoti.resol.learning

import com.amupoti.resol.R
import com.amupoti.resol.music.Chord
import com.amupoti.resol.music.ChordBuilder
import com.amupoti.resol.music.ChordQuality
import com.amupoti.resol.music.NoteName
import com.amupoti.resol.music.RomanNumerals
import com.amupoti.resol.music.Voicing
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdvancedLessonsTest {
    private val ids = Curriculum.lessons.filter { it.route > Route.HARMONY }.map { it.id }

    private fun lessons(seeds: LongRange = 0L..60L) =
        ids.flatMap { id -> seeds.map { id to Lessons.create(id, it).activities } }

    private fun choices(id: LessonId, type: String) = (0L..200L)
        .flatMap { Lessons.create(id, it).activities }
        .filterIsInstance<ChoiceExercise>().filter { it.key.startsWith("$type:") }
        .also { assertTrue("$id has no $type", it.isNotEmpty()) }

    private fun text(label: Label): String = when (label) {
        is Label.Raw -> label.text
        is Label.Res -> "${label.id}(${label.args.joinToString(transform = ::text)})"
        is Label.Joined -> label.parts.joinToString(label.separator, transform = ::text)
    }

    private fun ChoiceExercise.right() = text(options[correct].label)

    private fun mentions(label: Label, vararg ids: Int): Boolean = when (label) {
        is Label.Raw -> false
        is Label.Res -> label.id in ids || label.args.any { mentions(it, *ids) }
        is Label.Joined -> label.parts.any { mentions(it, *ids) }
    }

    @Test
    fun harmonyQuestionsNameTheirKey() {
        // These are about distances, places of the circle, scales, or a blues named by its tonic.
        val free = setOf(Concept.FIFTHS, Concept.MODES, Concept.MINOR_SCALES, Concept.BLUES, Concept.BLUES_VARIANTS)
        for ((id, activities) in lessons()) {
            activities.filterIsInstance<Exercise>().filter { it.concept !in free }.forEach {
                val named = mentions(it.prompt, R.string.key_major, R.string.key_minor) ||
                    it.key.startsWith("with:") || it.key.startsWith("earscale") || it.key.startsWith("quartal") ||
                    it.key.startsWith("songkey:")
                assertTrue("$id ${it.key}", named)
            }
        }
    }

    @Test
    fun lessonsPractiseTheirConceptAndDoNotRepeatQuestions() {
        for ((id, activities) in lessons()) {
            val exercises = activities.filterIsInstance<Exercise>()
            assertEquals("$id", 1, exercises.map { it.concept }.toSet().size)
            assertTrue("$id", exercises.map { it.key }.toSet().size >= exercises.size - 1)
        }
    }

    /** Reading comes first and listening last, and a shown numeral is never the answer. */
    @Test
    fun difficultyGrowsInsideEachLesson() {
        for ((id, activities) in lessons()) {
            val modalities = activities.filterIsInstance<Exercise>().map { it.modality }
            assertEquals("$id", modalities.sorted(), modalities)
            activities.filterIsInstance<ChoiceExercise>().filter { it.progression?.showNumerals == true }
                .forEach { assertTrue("$id ${it.key}", it.key.startsWith("transpose:")) }
        }
    }

    @Test
    fun everyProgressionFitsTheKeyboardAndHasItsNumerals() {
        for ((id, activities) in lessons(0L..25L)) {
            val shown = activities.filterIsInstance<Explanation>().mapNotNull { it.progression } +
                activities.filterIsInstance<ChoiceExercise>().mapNotNull { it.progression }
            for (progression in shown) {
                progression.chords.indices.forEach { assertNotNull("$id", progression.numeral(it)) }
                Voicing.progression(progression.chords).flatten().forEach {
                    assertTrue("$id $progression", it.midi in Voicing.WIDE_RANGE)
                }
            }
        }
    }

    @Test
    fun noChordNeedsMoreThanADoubleAccidental() {
        for ((id, activities) in lessons()) {
            val chords = activities.filterIsInstance<KeysExercise>().map { it.chord } +
                activities.filterIsInstance<ChoiceExercise>().flatMap { it.progression?.chords.orEmpty() }
            chords.forEach { chord ->
                assertTrue("$id ${chord.symbol}", chord.root.accidental in -1..1)
                ChordBuilder.build(chord).forEach { assertTrue("$id ${chord.symbol}", it.note.name.accidental in -2..1) }
            }
        }
    }

    @Test
    fun everyConceptCanBeReviewedInTheWaysItIsTaught() {
        val taught = lessons(0L..5L).flatMap { (_, activities) ->
            activities.filterIsInstance<Exercise>().map { Skill(it.concept, it.modality) }
        }.toSet()
        for (skill in taught) for (seed in 0L..10L) {
            val review = ReviewLessons.create(listOf(skill), seed)
            assertEquals(review, ReviewLessons.create(listOf(skill), seed))
            assertEquals(review.activities.size, review.activities.map { it.id }.toSet().size)
            review.activities.filterIsInstance<Exercise>().forEach {
                assertEquals(skill, Skill(it.concept, it.modality))
            }
        }
        assertEquals(Concept.entries.filter { it > Concept.SECONDARY_DOMINANT }.toSet(), taught.map { it.concept }.toSet())
    }

    /** Checked with the notes: no wrong option may also be right. */
    @Test
    fun onlyOneOptionAnswersAMelodyOrAReharmonization() {
        fun names(symbols: String, chords: List<Chord>) =
            symbols.split(" – ").map { symbol -> chords.first { it.symbol == symbol } }.map { ChordBuilder.names(it) }
        for (exercise in choices(LessonId.K05, "melody")) {
            val key = LessonMaker.ALL.first { "${it.tonic}" == exercise.key.substringAfterLast(':') }
            val melody = text((exercise.prompt as Label.Res).args[1]).split(" ")
            val fitting = exercise.options.map { text(it.label) }.filter { option ->
                names(option, key.triads).withIndex().all { (index, notes) -> melody[index] in notes }
            }
            assertEquals(listOf(exercise.right()), fitting)
        }
        for (exercise in choices(LessonId.K05, "reharmonizetrue") + choices(LessonId.K05, "reharmonizefalse")) {
            val (_, _, note, tonic) = exercise.key.split(":")
            val key = LessonMaker.ALL.first { "${it.tonic}" == tonic }
            val pool = if ("true" in exercise.key) {
                listOf("iv", "bVI", "bVII", "bIII").map { RomanNumerals.chord(key, it) }
            } else {
                key.triads
            }
            val fitting = exercise.options.map { text(it.label) }.filter { option ->
                pool.any { it.symbol == option && note in ChordBuilder.names(it) }
            }
            assertEquals(exercise.key, listOf(exercise.right()), fitting)
        }
    }

    @Test
    fun commonNotesAreReallyCommon() {
        for (exercise in choices(LessonId.F01, "common") + choices(LessonId.K03, "common")) {
            val (first, second) = (exercise.prompt as Label.Res).args.drop(1).map(::text)
            val shared = notesOf(first).intersect(notesOf(second).toSet())
            assertEquals(setOf(exercise.right()), shared)
        }
    }

    private fun notesOf(symbol: String): List<String> {
        val root = symbol.take(if (symbol.getOrNull(1) in listOf('#', 'b')) 2 else 1)
        val quality = ChordQuality.entries.first { it.suffix == symbol.drop(root.length) }
        return ChordBuilder.names(Chord(NoteName.parse(root), quality))
    }

    @Test
    fun earQuestionsStartFromTheTonicAndAreDifferentToHear() {
        for ((id, activities) in lessons(0L..25L)) {
            activities.filterIsInstance<ChoiceExercise>().filter { it.key.startsWith("ear:") }.forEach {
                val key = it.progression!!.key
                assertEquals("$id", key.tonic, it.sound!!.steps.first().notes.first().name)
                assertTrue("$id", it.sound!!.steps[1].notes.isEmpty())
            }
        }
    }

    @Test
    fun handCheckedAnswers() {
        fun right(id: LessonId, key: String): String {
            val type = key.substringBefore(':')
            return choices(id, type).first { it.key == key }.right()
        }
        assertEquals("B", right(LessonId.C01, "distancetruetrue:E"))
        assertEquals("Ab", right(LessonId.C01, "distancefalsetrue:Eb"))
        assertEquals("G", right(LessonId.C02, "around1:0"))
        assertEquals("F", right(LessonId.C02, "around-1:0"))
        assertEquals("F#/Gb", right(LessonId.C02, "around1:5"))
        assertEquals("2#", right(LessonId.C03, "count:2"))
        assertEquals("3b", right(LessonId.C03, "count:9"))
        assertEquals("F – B", right(LessonId.C06, "tritone:C"))
        assertEquals("C – B – A – G", right(LessonId.F05, "bassline:I V6 vi V:C"))
        assertEquals("F C", right(LessonId.F04, "guides:ii7:C"))
        assertEquals("B F", right(LessonId.J03, "sharedguides:C"))
        assertEquals("F C E", right(LessonId.J05, "rootlessnotes:Dm9:C"))
        assertEquals("E", right(LessonId.K02, "sixth:A"))
        assertEquals("Eb", right(LessonId.I04, "door:D:C"))
        assertTrue(right(LessonId.I04, "respelled:F").endsWith("(E)"))
        assertEquals("C#", right(LessonId.G01, "foreign:V7/ii:C"))
        assertEquals("Ab", right(LessonId.H01, "foreign:iv:C"))
        assertEquals("G#", right(LessonId.E03, "foreign:V:A"))
    }

    @Test
    fun handCheckedAnswersOfAltChordsScalesBluesAndSixths() {
        fun right(id: LessonId, key: String) =
            choices(id, key.substringBefore(':')).first { it.key == key }.right()
        assertEquals("B F A# Eb", right(LessonId.J07, "altnotes:C"))
        assertEquals("Ab", right(LessonId.J07, "altscale:C"))
        assertEquals("Db", right(LessonId.J07, "altscale:F"))
        assertEquals("A", right(LessonId.J07, "altoutsider:9:C"))
        assertTrue(right(LessonId.J08, "chordscale:ii7:C").startsWith("D "))
        assertEquals("Fmaj7", right(LessonId.J08, "scalechord:IVmaj7:C"))
        assertEquals("F", right(LessonId.J08, "avoid:Imaj7:C"))
        assertEquals("C", right(LessonId.J08, "avoid:V7:C"))
        assertEquals("F", right(LessonId.J08, "avoid:vi7:C"))
        assertEquals("F7", right(LessonId.J09, "variantfalse:2:C"))
        assertEquals("F#dim7", right(LessonId.J09, "varianttrue:6:C"))
        assertEquals("E7", right(LessonId.J09, "varianttrue:8:G"))
        assertEquals("Eb7", right(LessonId.J09, "swap:/ii:C"))
        assertEquals("Gb7", right(LessonId.J09, "swap:/IV:C"))
        assertEquals("Db7", right(LessonId.J09, "swap::C"))
        assertEquals("F A D#", right(LessonId.K06, "sixthnotes:+6it:A"))
        assertEquals("F A B D#", right(LessonId.K06, "sixthnotes:+6fr:A"))
        assertEquals("Ab C D F#", right(LessonId.K06, "sixthnotes:+6fr:C"))
    }

    @Test
    fun questionsNeverShowTheHiddenKeyOfTheCircle() {
        for ((id, activities) in lessons()) {
            activities.filterIsInstance<ChoiceExercise>().mapNotNull { it.circle }.forEach {
                assertFalse("$id", it.hidden in it.lit)
            }
        }
    }

    @Test
    fun aQuestionAboutTheMotionOfTwoVoicesMatchesTheNotes() {
        val random = Random(1)
        val kinds = (0..300).map {
            LessonMaker(Concept.MOTION, raw(""), random).apply { motion(LessonMaker.ALL, listen = false) }
                .activities.single() as ChoiceExercise
        }
        for (exercise in kinds) {
            val (_, kind, down, up) = exercise.key.split(":")
            val low = down.toInt()
            val high = up.toInt()
            val expected = when {
                low == 0 || high == 0 -> "OBLIQUE"
                low * high < 0 -> "CONTRARY"
                low == high -> "PARALLEL"
                else -> "SIMILAR"
            }
            assertEquals(expected, kind)
        }
        assertEquals(4, kinds.map { it.right() }.toSet().size)
    }
}
