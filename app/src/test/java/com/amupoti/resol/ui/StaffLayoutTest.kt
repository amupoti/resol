package com.amupoti.resol.ui

import com.amupoti.resol.learning.Explanation
import com.amupoti.resol.learning.LessonId
import com.amupoti.resol.learning.Lessons
import com.amupoti.resol.music.Chord
import com.amupoti.resol.music.ChordBuilder
import com.amupoti.resol.music.ChordQuality
import com.amupoti.resol.music.Letter
import com.amupoti.resol.music.NoteName
import com.amupoti.resol.ui.components.StaffLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StaffLayoutTest {
    private fun heads(root: String, quality: ChordQuality, bass: String? = null) = StaffLayout.heads(
        ChordBuilder.build(Chord(NoteName.parse(root), quality, bass?.let(NoteName::parse))).map { it.note },
    )

    @Test
    fun cMajorStartsOnTheLineBelowTheStaff() {
        assertEquals(listOf(-2, 0, 2), heads("C", ChordQuality.MAJOR).map { it.step })
        assertEquals(listOf(-2), StaffLayout.ledgerLines(-2))
        assertEquals(emptyList<Int>(), StaffLayout.ledgerLines(-1))
        assertEquals(emptyList<Int>(), StaffLayout.ledgerLines(9))
        assertEquals(listOf(10, 12), StaffLayout.ledgerLines(13))
    }

    @Test
    fun theSpellingDecidesTheHeightAndNotTheKey() {
        // D# and Eb are the same key.
        assertEquals(-1, heads("D#", ChordQuality.MINOR).first().step)
        assertEquals(0, heads("Eb", ChordQuality.MINOR).first().step)
        // B# sounds as the C above it, but is written on the line of B.
        assertEquals(listOf(2, 4, 6), heads("G#", ChordQuality.MAJOR).map { it.step })
    }

    @Test
    fun onlyTheUpperNoteOfASecondMovesAside() {
        assertEquals(listOf(0, 1, 0), heads("C", ChordQuality.SUSPENDED_SECOND).map { it.column })
        assertEquals(listOf(0, 0, 0, 1), heads("C", ChordQuality.DOMINANT_SEVENTH, "E").map { it.column })
        assertEquals(listOf(0, 0, 0, 0), heads("C", ChordQuality.DOMINANT_SEVENTH).map { it.column })
    }

    @Test
    fun nothingOverlapsInAnyChord() {
        for (letter in Letter.entries) for (accidental in -1..1) for (quality in ChordQuality.entries) {
            val root = NoteName(letter, accidental)
            val names = ChordBuilder.build(Chord(root, quality)).map { it.note.name }
            for (bass in listOf(null) + names) {
                val chord = Chord(root, quality, bass)
                val heads = StaffLayout.heads(ChordBuilder.build(chord).map { it.note })
                heads.groupBy { it.column }.values.forEach { column ->
                    column.zipWithNext { a, b -> assertTrue(chord.symbol, b.step - a.step >= 2) }
                }
                heads.filter { it.accidentalColumn != null }.groupBy { it.accidentalColumn }.values
                    .forEach { column -> column.zipWithNext { a, b -> assertTrue(chord.symbol, b.step - a.step >= 6) } }
            }
        }
    }

    @Test
    fun theAccidentalsOfTheExplanationsDoNotReachTheClef() {
        val explained = LessonId.entries.flatMap { Lessons.create(it, 1).activities }
            .filterIsInstance<Explanation>().flatMap { it.chords }
        assertTrue(explained.isNotEmpty())
        explained.forEach { chord ->
            val heads = StaffLayout.heads(ChordBuilder.build(chord).map { it.note })
            assertTrue(chord.symbol, heads.all { (it.accidentalColumn ?: 0) <= 3 })
        }
    }
}
