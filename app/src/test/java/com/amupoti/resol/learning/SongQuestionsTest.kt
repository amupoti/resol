package com.amupoti.resol.learning

import com.amupoti.resol.music.RomanNumerals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SongQuestionsTest {
    private val questions = listOf(LessonId.L01, LessonId.L02, LessonId.L03, LessonId.L04)
        .flatMap { id -> (0L..80L).flatMap { Lessons.create(id, it).activities } }
        .filterIsInstance<ChoiceExercise>()

    /** Written by hand from the published analyses, not from the numerals. */
    @Test
    fun everySongHasItsChords() {
        val chords = Songs.ALL.associate { song ->
            song.title to RomanNumerals.chords(song.tonality, song.pattern).joinToString(" ") { it.symbol }
        }
        assertEquals(
            mapOf(
                "Let It Be" to "C G Am F",
                "With or Without You" to "D A Bm G",
                "Stand by Me" to "A F#m D E",
                "Take Me Home, Country Roads" to "A F#m E D",
                "Bohemian Rhapsody" to "Bb Gm Cm F7",
                "Viva La Vida" to "Db Eb Ab Fm",
                "Zombie" to "Em C G D",
                "Sultans of Swing" to "Dm C Bb A",
                "Ain't No Sunshine" to "Am Em G Am",
                "House of the Rising Sun" to "Am C D F",
                "Hotel California" to "Bm F#7 A E G D Em F#7",
                "Wicked Game" to "Bm A E",
                "Yesterday" to "F Em7 A7 Dm",
                "Hallelujah" to "F G E7 Am",
                "Georgia on My Mind" to "G B7 Em C",
                "Can't Help Falling in Love" to "F#m B7 Em7 A7",
                "Don't Look Back in Anger" to "C G Am E7 F G C",
                "Creep" to "G B C Cm",
                "Hey Jude" to "F Eb Bb F",
                "In My Life" to "A E F#m A7 D Dm A",
                "Wake Me Up When September Ends" to "C Cm G",
                "Sympathy for the Devil" to "E D A E",
                "When I Was Your Man" to "Am D7 F Fm C",
            ),
            chords,
        )
    }

    @Test
    fun everyQuestionNamesItsSongAndEverySongAppears() {
        questions.forEach { assertTrue(it.key, it.song!!.title in it.key) }
        assertEquals(Songs.ALL.toSet(), questions.map { it.song }.toSet())
        assertEquals(Songs.ALL.size, Songs.ALL.map { it.video }.toSet().size)
        Songs.ALL.forEach { assertTrue(it.title, Regex("[A-Za-z0-9_-]{11}").matches(it.video)) }
    }

    /** The relative key and any key with all the chords could be defended as right. */
    @Test
    fun noOtherKeyOnOfferCouldBeRight() {
        for (song in Songs.ALL) {
            val others = otherKeys(song)
            assertTrue(song.title, others.size >= 2)
            assertFalse(song.title, song.tonality in others || song.tonality.relative in others)
            val chords = RomanNumerals.chords(song.tonality, song.pattern)
            for (key in others) assertTrue(song.title, chords.any { LessonMaker.foreign(key, it).isNotEmpty() })
        }
        questions.filter { it.key.startsWith("songkey") }.forEach { assertTrue(it.key, it.progression!!.hideKey) }
    }

    @Test
    fun wrongNumeralsAreOtherChords() {
        for (question in questions.filter { it.key.startsWith("songromans") }) {
            assertEquals(question.key, 4, question.options.size)
            val key = question.song!!.tonality
            val read = question.options.map { option ->
                (option.label as Label.Raw).text.split(" – ").map { RomanNumerals.chord(key, it).symbol }
            }
            assertEquals(question.key, 4, read.toSet().size)
        }
    }
}
