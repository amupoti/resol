package com.amupoti.resol.learning

import com.amupoti.resol.R
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

/**
 * A word or numeral is explained before it is used: going through the lessons in the
 * order of the app, it appears for the first time in an explanation of its lesson.
 */
class ContentOrderTest {
    private class Term(val lesson: LessonId, val ca: String, val es: String, val en: String?)

    private val words = listOf(
        Term(LessonId.A01, "tríad", "tríada", "triad"),
        Term(LessonId.A01, "semiton?s?", "semitonos?", "semitones?"),
        Term(LessonId.A01, "quint(a|es) just(a|es)", "quintas? justas?", "perfect fifth"),
        Term(LessonId.A01, "intervals?", "intervalos?", "intervals?"),
        Term(LessonId.A02, "octav(a|es)", "octavas?", "octaves?"),
        Term(LessonId.A06, "semidisminuït", "semidisminuido", "half-diminished"),
        Term(LessonId.A09, "inversi(ó|ons)", "inversi(ón|ones)", "inversions?"),
        Term(LessonId.B01, "escal(a|es)", "escalas?", "scales?"),
        Term(LessonId.B01, "tonalitats?", "tonalidad(es)?", null),
        Term(LessonId.B02, "diatònic", "diatónico", "diatonic"),
        Term(LessonId.B03, "progressi(ó|ons)", "progresi(ón|ones)", "progressions?"),
        Term(LessonId.B03, "predominants?", "predominantes?", "predominant"),
        Term(LessonId.B04, "cadènci(a|es)", "cadencias?", "cadences?"),
        Term(LessonId.B04, "mig to", "medio tono", null),
        Term(LessonId.C02, "alteraci(ó|ons)", "alteraci(ón|ones)", "accidentals?"),
        Term(LessonId.C03, "armadur(a|es)", "armaduras?", "key signature"),
        Term(LessonId.C04, "relativ(a|es)", "relativas?", "relative"),
        Term(LessonId.C06, "trítons?", "tritonos?", "tritones?"),
        Term(LessonId.E01, "sensibles?", "sensibles?", "leading tones?"),
        Term(LessonId.F02, "(una|dues|tres|les|la) veus?(?!\\p{L})", "vo(z|ces)", "voices?"),
        Term(LessonId.F04, "notes guia", "notas guía", "guide tones?"),
        Term(LessonId.G01, "dominants? secund.ri(a|es)", "dominantes? secundarias?", "secondary dominants?"),
        Term(LessonId.G04, "cromàtic", "cromática", "chromatic"),
        Term(LessonId.H01, "prestat", "prestado", "borrow"),
        Term(LessonId.H04, "modes", "modos", "modes"),
        Term(LessonId.I01, "modulaci(ó|ons)", "modulaci(ón|ones)", "modulations?"),
        Term(LessonId.I02, "pivot", "pivote", "pivot"),
        Term(LessonId.I04, "enharm", "enarm", "enharmonic"),
        Term(LessonId.I04, "sext(a|es) augmentad", "sextas? aumentada", "augmented sixth"),
        Term(LessonId.J06, "compass?(os)?|compàs", "comp(ás|ases)", "bars?"),
        Term(LessonId.K03, "mediants", "mediantes", "mediants?"),
    )

    /** Written the same in every language. */
    private val numerals = mapOf(
        "Imaj7" to LessonId.B02, "ii7" to LessonId.B02, "V7/V" to LessonId.B05,
        "iv" to LessonId.C04, "VI" to LessonId.C04, "III" to LessonId.E02, "iiø7" to LessonId.E04,
        "V6" to LessonId.F05, "V7/ii" to LessonId.G01, "V7/IV" to LessonId.G02, "ii7/IV" to LessonId.G03,
        "vii°7/ii" to LessonId.G05, "bVII" to LessonId.H02, "bVI" to LessonId.H02, "bIII" to LessonId.H03,
        "IV/V" to LessonId.I01, "vi = ii" to LessonId.I02, "+6" to LessonId.I04, "ii9" to LessonId.J01,
        "subV7" to LessonId.J03, "bVII7" to LessonId.J04, "#i°7" to LessonId.J04, "I7" to LessonId.J06,
        "bII6" to LessonId.K01, "+6fr" to LessonId.K06,
    )

    @Test
    fun everyTermIsExplainedBeforeItIsUsed() {
        val problems = listOf("values", "values-es", "values-en").flatMap { folder ->
            val course = read(folder)
            val patterns = words.mapNotNull { term ->
                when (folder) {
                    "values" -> term.ca
                    "values-es" -> term.es
                    else -> term.en
                }?.let { term.lesson to "(?i:$it)\\p{L}*" }
            } + numerals.map { (numeral, lesson) -> lesson to Regex.escape(numeral) }
            patterns.mapNotNull { (lesson, pattern) ->
                val word = Regex("(?<![\\p{L}\\d/#+°ø])(?:$pattern)(?![\\p{L}\\d/°ø])")
                val first = course.firstOrNull { word.containsMatchIn(it.text) }
                when {
                    first == null -> "$folder: $pattern never appears"
                    first.lesson != lesson || !first.explains ->
                        "$folder: $pattern is for $lesson but appears in ${first.lesson}: ${first.text}"
                    else -> null
                }
            }
        }
        assertEquals("", problems.joinToString("\n"))
    }

    private class Passage(val lesson: LessonId, val explains: Boolean, val text: String)

    /** Everything written in the lessons, in order, with several seeds of each question. */
    private fun read(folder: String): List<Passage> {
        val names = R.string::class.java.fields.associate { it.getInt(null) to it.name }
        val texts = listOf("strings", "strings_lessons", "strings_harmony").flatMap { file ->
            Regex("<string name=\"([^\"]+)\"[^>]*>(.*?)</string>", RegexOption.DOT_MATCHES_ALL)
                .findAll(File("src/main/res/$folder/$file.xml").readText())
                .map { it.groupValues[1] to it.groupValues[2].replace("\\'", "'").replace("\\n", "\n") }
        }.toMap()

        fun text(label: Label): String = when (label) {
            is Label.Raw -> label.text
            is Label.Joined -> label.parts.joinToString(label.separator) { text(it) }
            is Label.Res -> label.args.foldIndexed(texts.getValue(names.getValue(label.id))) { i, text, arg ->
                text.replace("%${i + 1}\$s", text(arg))
            }
        }

        return Curriculum.lessons.flatMap { info ->
            val seeds = (0L..15L).map { Lessons.create(info.id, it).activities }
            seeds.first().indices.flatMap { position ->
                seeds.mapNotNull { it.getOrNull(position) }.mapNotNull { activity ->
                    when (activity) {
                        is Explanation -> Passage(
                            info.id, true,
                            listOf(text(activity.title), text(activity.body), written(activity.progression, false))
                                .joinToString("\n"),
                        )
                        is Exercise -> Passage(
                            info.id, false,
                            (listOf(activity.prompt, activity.hint, activity.explanation) + options(activity))
                                .joinToString("\n") { text(it) } + "\n" +
                                written((activity as? ChoiceExercise)?.progression, true),
                        )
                        is RealPianoPractice -> null
                    }
                }
            }
        }
    }

    private fun options(exercise: Exercise): List<Label> =
        (exercise as? ChoiceExercise)?.options.orEmpty().flatMap { listOfNotNull(it.label, it.whyWrong) }

    private fun written(progression: Progression?, solved: Boolean): String =
        progression?.takeIf { solved || it.showNumerals }
            ?.let { shown -> shown.chords.indices.mapNotNull { shown.numeral(it) }.joinToString(" – ") }.orEmpty()
}
