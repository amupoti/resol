package com.amupoti.resol.learning

import com.amupoti.resol.R
import com.amupoti.resol.audio.NoteSynthesizer
import com.amupoti.resol.music.Chord
import com.amupoti.resol.music.ChordBuilder
import com.amupoti.resol.music.ChordQuality
import com.amupoti.resol.music.Interval
import com.amupoti.resol.music.Letter
import com.amupoti.resol.music.NoteName
import kotlin.math.abs
import kotlin.random.Random

/** Builds chord questions. The same seed always gives the same questions. */
class ExerciseFactory(private val random: Random) {
    private var lastRoot: NoteName? = null

    fun flip(): Boolean = random.nextBoolean()

    fun <T> pick(from: List<T>): T = from.random(random)

    fun <T> shuffle(items: List<T>): List<T> = items.shuffled(random)

    /** A comfortable root, different from the previous one, without double accidentals. */
    fun chord(quality: ChordQuality): Chord {
        val candidates = ROOTS.filter { root ->
            root != lastRoot && ChordBuilder.build(Chord(root, quality)).all { isSimple(it.note.name) }
        }
        val root = candidates.random(random)
        lastRoot = root
        return Chord(root, quality)
    }

    fun formula(
        id: String,
        concept: Concept,
        quality: ChordQuality,
        known: List<ChordQuality>,
    ): ChoiceExercise {
        val chord = chord(quality)
        return choice(
            id, concept, chord,
            prompt = res(R.string.ask_formula, raw(chord.symbol)),
            options = qualityOptions(quality, known).map {
                Option(raw(it.formula), mixedUp(chord, Chord(chord.root, it)))
            },
            right = raw(quality.formula),
            type = "formula",
        )
    }

    /** From the keys to the symbol. */
    fun symbol(
        id: String,
        concept: Concept,
        quality: ChordQuality,
        known: List<ChordQuality>,
    ): ChoiceExercise {
        val chord = chord(quality)
        return choice(
            id, concept, chord,
            prompt = res(R.string.ask_symbol),
            options = qualityOptions(quality, known).map {
                Chord(chord.root, it).let { c -> Option(raw(c.symbol), mixedUp(chord, c)) }
            },
            right = raw(chord.symbol),
            type = "symbol",
        ).copy(shownChord = chord)
    }

    /** Which note plays the given role: the third, the fifth, the seventh… */
    fun tone(id: String, concept: Concept, quality: ChordQuality, number: Int): ChoiceExercise {
        val chord = chord(quality)
        val tones = ChordBuilder.build(chord)
        val target = tones.first { it.interval.number == number }
        val root = tones.first().note
        val variants = listOf(-1, 1).map {
            root.up(Interval(number, target.interval.semitones + it)).name
        }.filter(::isSimple)
        val others = tones.map { it.note.name }.filter { it != target.note.name && it != chord.root }
        val names = (listOf(target.note.name) + variants + others).distinct().take(4)
        return choice(
            id, concept, chord,
            prompt = res(R.string.ask_tone, res(degreeName(number)), raw(chord.symbol)),
            options = names.map { Option(raw(it.toString())) },
            right = raw(target.note.name.toString()),
            type = "tone$number",
        )
    }

    fun keys(id: String, concept: Concept, quality: ChordQuality): KeysExercise {
        val chord = chord(quality)
        return KeysExercise(
            id = id,
            concept = concept,
            prompt = res(R.string.ask_keys, raw(chord.symbol)),
            chord = chord,
            hint = res(chord.quality.hint),
            explanation = explain(chord),
            key = "keys:${chord.symbol}",
        )
    }

    fun ear(
        id: String,
        concept: Concept,
        quality: ChordQuality,
        among: List<ChordQuality>,
    ): ChoiceExercise {
        val chord = chord(quality)
        // Lower register only for the roots from F up, so that it never gets muddy.
        val octave = if (chord.root.pitchClass >= 5 && random.nextBoolean()) 3 else 4
        val exercise = choice(
            id, concept, chord,
            prompt = res(R.string.ask_ear),
            options = qualityOptions(quality, among).map { Option(res(it.displayName)) },
            right = res(quality.displayName),
            type = "ear$octave",
        )
        return exercise.copy(
            shownChord = chord,
            sound = SoundPrompt(NoteSynthesizer.chord(ChordBuilder.build(chord, octave).map { it.note })),
            // The usual hint describes this very quality and would give it away.
            hint = res(R.string.hint_ear),
        )
    }

    /** A triad with its third or its fifth in the bass. */
    private fun inversion(quality: ChordQuality): Chord {
        val chord = chord(quality)
        val bass = ChordBuilder.build(chord).drop(1).random(random).note.name
        return chord.copy(bass = bass)
    }

    /** Asks for the lowest note, or for the root, of a slash chord. */
    fun slashNote(id: String, concept: Concept, askBass: Boolean): ChoiceExercise {
        val chord = inversion(pick(TRIADS))
        val right = if (askBass) chord.bass!! else chord.root
        return choice(
            id, concept, chord,
            prompt = res(if (askBass) R.string.ask_bass else R.string.ask_root, raw(chord.symbol)),
            options = ChordBuilder.names(chord).map { Option(raw(it)) },
            right = raw(right.toString()),
            type = if (askBass) "bass" else "root",
        ).copy(hint = res(R.string.hint_slash))
    }

    /** Same notes, different lowest one: which symbol is it? */
    fun slashSymbol(id: String, concept: Concept): ChoiceExercise {
        val chord = inversion(pick(TRIADS))
        val plain = chord.copy(bass = null)
        val symbols = listOf(plain) +
            ChordBuilder.build(plain).drop(1).map { plain.copy(bass = it.note.name) }
        return choice(
            id, concept, chord,
            prompt = res(R.string.ask_symbol),
            options = symbols.map { Option(raw(it.symbol)) },
            right = raw(chord.symbol),
            type = "slash",
        ).copy(shownChord = chord, hint = res(R.string.hint_slash))
    }

    fun slashKeys(id: String, concept: Concept): KeysExercise {
        val chord = inversion(pick(TRIADS))
        return KeysExercise(
            id = id,
            concept = concept,
            prompt = res(R.string.ask_keys, raw(chord.symbol)),
            chord = chord,
            hint = res(R.string.hint_slash),
            explanation = explain(chord),
            key = "keys:${chord.symbol}",
        )
    }

    private fun choice(
        id: String,
        concept: Concept,
        chord: Chord,
        prompt: Label,
        options: List<Option>,
        right: Label,
        type: String,
    ): ChoiceExercise {
        val shuffled = options.shuffled(random)
        return ChoiceExercise(
            id = id,
            concept = concept,
            prompt = prompt,
            options = shuffled,
            correct = shuffled.indexOfFirst { it.label == right },
            hint = res(chord.quality.hint),
            explanation = explain(chord),
            key = "$type:${chord.symbol}",
        )
    }

    /** The right quality and up to three already introduced ones, closest first. */
    private fun qualityOptions(right: ChordQuality, known: List<ChordQuality>): List<ChordQuality> =
        listOf(right) + (known - right).shuffled(random)
            .sortedByDescending { it.intervals.size == right.intervals.size }
            .take(3)

    private fun mixedUp(right: Chord, chosen: Chord): Label? =
        if (right == chosen) null else res(R.string.wrong_chord, raw(chosen.symbol), notes(chosen))

    companion object {
        private val TRIADS = listOf(ChordQuality.MAJOR, ChordQuality.MINOR)
        private val ROOTS = listOf("C", "D", "E", "F", "G", "A", "B", "Bb", "Eb", "Ab", "Db", "F#")
            .map(NoteName::parse)

        private fun isSimple(name: NoteName) =
            abs(name.accidental) <= 1 && name !in ODD_NAMES

        /** Correct but confusing at this level: they are white keys with an accidental. */
        private val ODD_NAMES = listOf(
            NoteName(Letter.E, 1), NoteName(Letter.B, 1), NoteName(Letter.F, -1), NoteName(Letter.C, -1),
        )

        fun notes(chord: Chord): Label = raw(ChordBuilder.names(chord).joinToString(" "))

        fun explain(chord: Chord): Label = if (chord.bass != null) {
            res(
                R.string.explain_slash,
                raw(chord.symbol),
                raw(chord.copy(bass = null).symbol),
                raw(chord.bass.toString()),
                notes(chord),
            )
        } else res(
            R.string.explain_chord,
            raw(chord.symbol),
            notes(chord),
            raw(chord.quality.formula),
            res(chord.quality.hint),
        )

        fun degreeName(number: Int): Int = when (number) {
            1 -> R.string.degree_root
            2 -> R.string.degree_second
            3 -> R.string.degree_third
            4 -> R.string.degree_fourth
            5 -> R.string.degree_fifth
            6 -> R.string.degree_sixth
            7 -> R.string.degree_seventh
            9 -> R.string.degree_ninth
            13 -> R.string.degree_thirteenth
            else -> error("No name for degree $number")
        }

        val ChordQuality.displayName: Int
            get() = when (this) {
                ChordQuality.MAJOR -> R.string.quality_major
                ChordQuality.MINOR -> R.string.quality_minor
                ChordQuality.DOMINANT_SEVENTH -> R.string.quality_dominant_seventh
                ChordQuality.MAJOR_SEVENTH -> R.string.quality_major_seventh
                ChordQuality.MINOR_SEVENTH -> R.string.quality_minor_seventh
                ChordQuality.DIMINISHED -> R.string.quality_diminished
                ChordQuality.AUGMENTED -> R.string.quality_augmented
                ChordQuality.HALF_DIMINISHED -> R.string.quality_half_diminished
                ChordQuality.DIMINISHED_SEVENTH -> R.string.quality_diminished_seventh
                ChordQuality.SUSPENDED_SECOND -> R.string.quality_sus2
                ChordQuality.SUSPENDED_FOURTH -> R.string.quality_sus4
                ChordQuality.ADDED_NINTH -> R.string.quality_add9
                ChordQuality.DOMINANT_NINTH -> R.string.quality_dominant_ninth
                ChordQuality.MAJOR_NINTH -> R.string.quality_major_ninth
                ChordQuality.MINOR_NINTH -> R.string.quality_minor_ninth
                ChordQuality.DOMINANT_THIRTEENTH -> R.string.quality_dominant_thirteenth
                ChordQuality.DOMINANT_FLAT_NINTH -> R.string.quality_dominant_flat_ninth
                ChordQuality.AUGMENTED_SIXTH -> R.string.quality_augmented_sixth
                ChordQuality.ITALIAN_SIXTH -> R.string.quality_italian_sixth
                ChordQuality.FRENCH_SIXTH -> R.string.quality_french_sixth
                ChordQuality.ALTERED_DOMINANT -> R.string.quality_altered_dominant
            }

        val ChordQuality.hint: Int
            get() = when (this) {
                ChordQuality.MAJOR -> R.string.hint_major
                ChordQuality.MINOR -> R.string.hint_minor
                ChordQuality.DOMINANT_SEVENTH -> R.string.hint_dominant_seventh
                ChordQuality.MAJOR_SEVENTH -> R.string.hint_major_seventh
                ChordQuality.MINOR_SEVENTH -> R.string.hint_minor_seventh
                ChordQuality.DIMINISHED -> R.string.hint_diminished
                ChordQuality.AUGMENTED -> R.string.hint_augmented
                ChordQuality.HALF_DIMINISHED -> R.string.hint_half_diminished
                ChordQuality.DIMINISHED_SEVENTH -> R.string.hint_diminished_seventh
                ChordQuality.SUSPENDED_SECOND -> R.string.hint_sus2
                ChordQuality.SUSPENDED_FOURTH -> R.string.hint_sus4
                ChordQuality.ADDED_NINTH -> R.string.hint_add9
                ChordQuality.DOMINANT_NINTH -> R.string.hint_dominant_ninth
                ChordQuality.MAJOR_NINTH -> R.string.hint_major_ninth
                ChordQuality.MINOR_NINTH -> R.string.hint_minor_ninth
                ChordQuality.DOMINANT_THIRTEENTH -> R.string.hint_dominant_thirteenth
                ChordQuality.DOMINANT_FLAT_NINTH -> R.string.hint_dominant_flat_ninth
                ChordQuality.AUGMENTED_SIXTH -> R.string.hint_augmented_sixth
                ChordQuality.ITALIAN_SIXTH -> R.string.hint_italian_sixth
                ChordQuality.FRENCH_SIXTH -> R.string.hint_french_sixth
                ChordQuality.ALTERED_DOMINANT -> R.string.hint_altered_dominant
            }
    }
}
