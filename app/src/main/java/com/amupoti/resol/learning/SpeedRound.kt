package com.amupoti.resol.learning

import com.amupoti.resol.learning.ExerciseFactory.Companion.isSimple
import com.amupoti.resol.music.Chord
import com.amupoti.resol.music.ChordBuilder
import com.amupoti.resol.music.ChordQuality
import com.amupoti.resol.music.ChordQuality.*
import com.amupoti.resol.music.Interval
import com.amupoti.resol.music.Letter
import com.amupoti.resol.music.NoteName
import kotlin.random.Random

/** A type of chord to read; [inverted] when it is written with a slash, as in C/E. */
data class ChordKind(val quality: ChordQuality, val inverted: Boolean = false) {
    /** How it is written, on C. */
    val example: Chord
        get() = Chord(NoteName(Letter.C), quality).let { if (inverted) it.over(1) else it }
}

private fun Chord.over(tone: Int) = copy(bass = ChordBuilder.build(this)[tone].note.name)

/** A symbol and four ways to spell it, from the lowest note to the highest. */
data class SpeedQuestion(val chord: Chord, val options: List<String>, val correct: Int)

/**
 * Reading as many symbols as possible in one minute. Only the chords that the completed
 * lessons ask about come out, and they get harder as the right answers add up.
 */
object SpeedRounds {
    const val DURATION_MS = 60_000L
    const val LEVELS = 4
    private const val RIGHT_PER_LEVEL = 4

    fun level(right: Int): Int = (1 + right / RIGHT_PER_LEVEL).coerceAtMost(LEVELS)

    /** What can come out, from easier to harder. Empty until a lesson with chords is done. */
    fun kinds(progress: LearningProgress): List<ChordKind> {
        val known = TAUGHT.filterKeys(progress::isCompleted).values.flatten().toSet()
        return ORDER.filter { it in known }
    }

    private fun plain(vararg qualities: ChordQuality) = qualities.map { ChordKind(it) }

    private val INVERSIONS = listOf(ChordKind(MAJOR, inverted = true), ChordKind(MINOR, inverted = true))
    private val SYMBOLS = plain(
        MAJOR, MINOR, DOMINANT_SEVENTH, MAJOR_SEVENTH, MINOR_SEVENTH, DIMINISHED, AUGMENTED,
        HALF_DIMINISHED, DIMINISHED_SEVENTH, SUSPENDED_FOURTH, SUSPENDED_SECOND, ADDED_NINTH,
    ) + INVERSIONS
    val ORDER: List<ChordKind> = SYMBOLS + plain(
        DOMINANT_NINTH, MAJOR_NINTH, MINOR_NINTH, DOMINANT_THIRTEENTH, DOMINANT_FLAT_NINTH, ALTERED_DOMINANT,
    )

    private val TRIADS = plain(MAJOR, MINOR)
    private val WITH_DOMINANT = plain(MAJOR, MINOR, DOMINANT_SEVENTH)
    private val JAZZ = plain(MINOR_SEVENTH, DOMINANT_SEVENTH, MAJOR_SEVENTH)

    /**
     * The chords of the questions of each lesson; a test compares them. Lessons about keys
     * or scales have none, and the augmented sixths are left out: they are not chart symbols.
     */
    val TAUGHT: Map<LessonId, List<ChordKind>> = mapOf(
        LessonId.A01 to TRIADS,
        LessonId.A02 to plain(DOMINANT_SEVENTH, MAJOR_SEVENTH),
        LessonId.A03 to plain(MINOR_SEVENTH),
        LessonId.A04 to plain(DIMINISHED),
        LessonId.A05 to plain(AUGMENTED),
        LessonId.A06 to plain(HALF_DIMINISHED, DIMINISHED_SEVENTH),
        LessonId.A07 to plain(SUSPENDED_FOURTH, SUSPENDED_SECOND),
        LessonId.A08 to plain(ADDED_NINTH),
        LessonId.A09 to INVERSIONS,
        LessonId.A10 to SYMBOLS,
        LessonId.B02 to WITH_DOMINANT,
        LessonId.B03 to WITH_DOMINANT,
        LessonId.B04 to WITH_DOMINANT,
        LessonId.B05 to plain(MAJOR, DOMINANT_SEVENTH),
        LessonId.B06 to WITH_DOMINANT,
        LessonId.C04 to TRIADS,
        LessonId.C06 to TRIADS,
        LessonId.C07 to TRIADS,
        LessonId.D01 to TRIADS,
        LessonId.D02 to TRIADS,
        LessonId.D03 to TRIADS,
        LessonId.D04 to TRIADS,
        LessonId.D05 to TRIADS,
        LessonId.E02 to plain(MAJOR, MINOR, DIMINISHED),
        LessonId.E03 to WITH_DOMINANT,
        LessonId.E04 to WITH_DOMINANT + plain(HALF_DIMINISHED),
        LessonId.F01 to TRIADS,
        LessonId.F02 to INVERSIONS,
        LessonId.F04 to JAZZ,
        LessonId.F05 to TRIADS + INVERSIONS.take(1),
        LessonId.G01 to WITH_DOMINANT,
        LessonId.G02 to WITH_DOMINANT,
        LessonId.G03 to WITH_DOMINANT + plain(MINOR_SEVENTH, HALF_DIMINISHED),
        LessonId.G04 to WITH_DOMINANT,
        LessonId.G05 to WITH_DOMINANT + plain(DIMINISHED_SEVENTH),
        LessonId.H01 to TRIADS,
        LessonId.H02 to plain(MAJOR),
        LessonId.H03 to TRIADS,
        LessonId.I01 to WITH_DOMINANT,
        LessonId.I02 to WITH_DOMINANT,
        LessonId.I03 to WITH_DOMINANT,
        LessonId.I04 to WITH_DOMINANT,
        LessonId.J01 to JAZZ + plain(DOMINANT_NINTH, MAJOR_NINTH, MINOR_NINTH, DOMINANT_THIRTEENTH),
        LessonId.J02 to JAZZ + plain(DOMINANT_FLAT_NINTH),
        LessonId.J03 to JAZZ,
        LessonId.J04 to JAZZ + plain(DIMINISHED_SEVENTH),
        LessonId.J06 to plain(DOMINANT_SEVENTH, MINOR_SEVENTH),
        LessonId.J07 to JAZZ + plain(ALTERED_DOMINANT),
        LessonId.J08 to JAZZ,
        LessonId.J09 to plain(DOMINANT_SEVENTH, MINOR_SEVENTH),
        LessonId.K01 to plain(MINOR, DOMINANT_SEVENTH, HALF_DIMINISHED),
        LessonId.K02 to WITH_DOMINANT,
        LessonId.K03 to TRIADS,
        LessonId.K04 to plain(MAJOR, DOMINANT_SEVENTH),
        LessonId.K05 to TRIADS,
        LessonId.K06 to TRIADS,
        LessonId.L01 to WITH_DOMINANT,
        LessonId.L02 to WITH_DOMINANT,
        LessonId.L03 to WITH_DOMINANT,
        LessonId.L04 to WITH_DOMINANT,
    )
}

/** Writes the questions of one round. [kinds] goes from easier to harder. */
class SpeedQuestions(private val kinds: List<ChordKind>, private val random: Random) {
    private val recent = ArrayDeque<Chord>()

    /** The types that a level allows: more at each one, and all of them in the last. */
    fun allowed(level: Int): List<ChordKind> =
        kinds.take(((kinds.size * level + SpeedRounds.LEVELS - 1) / SpeedRounds.LEVELS).coerceAtLeast(2))

    fun next(level: Int): SpeedQuestion {
        val allowed = allowed(level)
        val new = if (level > 1) allowed - allowed(level - 1).toSet() else emptyList()
        // Half of the questions are about what the level has just brought.
        val kind = (if (new.isNotEmpty() && random.nextBoolean()) new else allowed).random(random)
        val chord = chord(kind, level)
        recent += chord
        if (recent.size > REMEMBERED) recent.removeFirst()
        val right = spell(chord)
        val options = (listOf(right) + wrong(chord, allowed, level).take(OPTIONS - 1)).shuffled(random)
        return SpeedQuestion(chord, options, options.indexOf(right))
    }

    private fun chord(kind: ChordKind, level: Int): Chord {
        val every = ROOTS.flatten().map { Chord(it, kind.quality) }.filter(::readable)
        val easy = ROOTS.take(level).flatten()
        val roots = every.filter { it.root in easy }.ifEmpty { every }
        val chords = if (kind.inverted) roots.flatMap { listOf(it.over(1), it.over(2)) } else roots
        return chords.filter { it !in recent }.ifEmpty { chords }.random(random)
    }

    /** The other types on the same root, and to fill in, the chord with a note or two changed. */
    private fun wrong(chord: Chord, allowed: List<ChordKind>, level: Int): List<String> {
        val plain = chord.copy(bass = null)
        val turned = if (chord.bass == null) emptyList() else {
            listOf(plain, plain.over(1), plain.over(2)).filter { it != chord }
        }
        val right = ChordBuilder.names(plain).toSet()
        val others = allowed.map { Chord(chord.root, it.quality) }.distinct()
            .filter { it.quality != chord.quality && readable(it) }.shuffled(random)
            .let { all ->
                if (level <= 2) all else all.sortedByDescending { ChordBuilder.names(it).count(right::contains) }
            }
        return ((turned + others).map(::spell) + changed(chord)).distinct() - spell(chord)
    }

    private fun changed(chord: Chord): List<String> {
        val names = ChordBuilder.build(chord).map { it.note.name }
        val once = names.indices.drop(1).flatMap { moved(names, it) }
        val twice = once.flatMap { changed -> names.indices.drop(1).flatMap { moved(changed, it) } }
        return (once.shuffled(random) + twice.shuffled(random)).map { it.joinToString(" ") }
    }

    /** One note a semitone up or down, with the same letter. */
    private fun moved(names: List<NoteName>, index: Int): List<List<NoteName>> =
        listOf(-1, 1).map { names[index].copy(accidental = names[index].accidental + it) }
            .filter(::isSimple)
            .map { note -> names.toMutableList().also { it[index] = note } }

    companion object {
        const val OPTIONS = 4
        private const val REMEMBERED = 3

        /** From the friendliest keys to all the usual ones, a group for each level. */
        private val ROOTS = listOf("C F G D A", "E B Bb", "Eb Ab", "Db F#")
            .map { group -> group.split(" ").map(NoteName::parse) }

        private fun readable(chord: Chord) = ChordBuilder.build(chord).all { isSimple(it.note.name) }

        fun spell(chord: Chord): String = ChordBuilder.names(chord).joinToString(" ")
    }
}
