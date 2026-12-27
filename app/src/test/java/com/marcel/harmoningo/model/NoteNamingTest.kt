package com.marcel.harmoningo.model

import com.marcel.harmoningo.learning.Activity
import com.marcel.harmoningo.learning.ChoiceExercise
import com.marcel.harmoningo.learning.Curriculum
import com.marcel.harmoningo.learning.Label
import com.marcel.harmoningo.learning.Lessons
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class NoteNamingTest {
    private fun solfege(text: String) = NoteNaming.SOLFEGE.write(text)

    @Test
    fun writesNotesAndChordSymbols() {
        val expected = mapOf(
            "C D E F G A B" to "Do Re Mi Fa Sol La Si",
            "Bb F# A#/Bb" to "Sib Fa# La#/Sib",
            "Cmaj7 Dm Bm7b5 Ebdim Gsus4 Cadd9 C/E" to "Domaj7 Rem Sim7b5 Mibdim Solsus4 Doadd9 Do/Mi",
            "Dm – G7 – C" to "Rem – Sol7 – Do",
            "C (I), Bdim (vii°)" to "Do (I), Sidim (vii°)",
        )
        expected.forEach { (letters, names) -> assertEquals(names, solfege(letters)) }
    }

    @Test
    fun formulasAndNumeralsAreNotNotes() {
        for (text in listOf("1 – b3 – b5 – bb7", "V7/V", "ii – V7 – I", "Imaj7", "viiø7", "IV", "3")) {
            assertEquals(text, solfege(text))
        }
    }

    @Test
    fun proseChangesOnlyTheMarkedNotes() {
        val text = "A {C} major, la {B} puja a {C}. A més, {G7}."
        assertEquals("A Do major, la Si puja a Do. A més, Sol7.", NoteNaming.SOLFEGE.fill(text))
        assertEquals("A C major, la B puja a C. A més, G7.", NoteNaming.LETTERS.fill(text))
    }

    @Test
    fun optionsStayDifferentInBothNamings() {
        fun raw(activity: Activity) = (activity as? ChoiceExercise)?.options.orEmpty()
            .mapNotNull { (it.label as? Label.Raw)?.text }
        for (info in Curriculum.lessons) for (seed in 0L..20L) {
            Lessons.create(info.id, seed).activities.map(::raw).forEach {
                assertEquals(it.toSet().size, it.map(::solfege).toSet().size)
            }
        }
    }

    /** A note without braces in a lesson would stay in letters. */
    @Test
    fun everyNoteInTheLessonTextsIsMarked() {
        val note = Regex("(?<![A-Za-z0-9#])[A-G](?:#|b|m|maj|dim|aug|sus|add)*[0-9]*(?![\\p{L}0-9])")
        // Words of each language: "A" in Catalan, Spanish and English, and "Amb" in Catalan.
        val word = Regex("\\bAmb\\b|(?:^|[.:] |\\\\n)A (?=\\{|[a-zé])")
        for (folder in listOf("values", "values-es", "values-en")) {
            File("src/main/res/$folder/strings_lessons.xml").readLines()
                .mapNotNull { Regex("<string name=\"(\\w+)\">(.*)</string>").find(it) }
                .forEach {
                    val prose = it.groupValues[2].replace(Regex("\\{[^}]*\\}"), "{}")
                        .replace(word, " ").replace("\\n", " ")
                    assertFalse("$folder ${it.groupValues[1]}: $prose", note.containsMatchIn(prose))
                }
        }
    }

    @Test
    fun lettersAreTheDefault() {
        assertEquals(NoteNaming.LETTERS, NoteNaming.fromStoredValue(null))
        NoteNaming.entries.forEach { assertEquals(it, NoteNaming.fromStoredValue(it.name)) }
    }
}
