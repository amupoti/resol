package com.marcel.harmoningo.learning

import com.marcel.harmoningo.R
import com.marcel.harmoningo.music.Chord
import com.marcel.harmoningo.music.ChordQuality
import com.marcel.harmoningo.music.NoteName
import com.marcel.harmoningo.music.TonalContext
import kotlin.random.Random

/** Builds questions about chords inside a key. Every prompt names its key. */
class HarmonyExercises(private val random: Random) {
    private var lastKey: TonalContext? = null

    /** A key with few accidentals, different from the previous one. */
    private fun key(): TonalContext = (KEYS - setOfNotNull(lastKey)).random(random).also { lastKey = it }

    /** Degree 1 would be the tonic itself, so it is never asked. */
    fun degreeNote(id: String): ChoiceExercise {
        val key = key()
        val degree = (2..7).random(random)
        val note = key.scale[degree - 1]
        return choice(
            id, Concept.SCALE_DEGREES, "degree:$degree:${key.tonic}",
            prompt = res(R.string.ask_degree_note, name(key), raw("$degree")),
            right = raw("$note"),
            wrong = (key.scale - note).shuffled(random).take(3).map { raw("$it") },
            hint = scale(key),
            explanation = explainDegree(key, degree),
        )
    }

    fun noteDegree(id: String): ChoiceExercise {
        val key = key()
        val degree = (2..7).random(random)
        return choice(
            id, Concept.SCALE_DEGREES, "note:$degree:${key.tonic}",
            prompt = res(R.string.ask_note_degree, name(key), raw("${key.scale[degree - 1]}")),
            right = raw("$degree"),
            wrong = ((1..7) - degree).shuffled(random).take(3).map { raw("$it") },
            hint = scale(key),
            explanation = explainDegree(key, degree),
        )
    }

    /** The tonic belongs to the key; the root belongs to the chord. */
    fun tonicOrRoot(id: String, askTonic: Boolean): ChoiceExercise {
        val key = key()
        val chord = key.triad((2..6).random(random))
        val right = if (askTonic) key.tonic else chord.root
        val names = listOf(key.tonic, chord.root) +
            (key.scale - key.tonic - chord.root).shuffled(random).take(1)
        return choice(
            id, Concept.SCALE_DEGREES, "tonic$askTonic:${chord.symbol}:${key.tonic}",
            prompt = res(
                if (askTonic) R.string.ask_tonic_of else R.string.ask_root_of,
                name(key), raw(chord.symbol),
            ),
            right = raw("$right"),
            wrong = (names - right).map { raw("$it") },
            hint = res(R.string.hint_tonic_root),
            explanation = res(
                R.string.explain_tonic_root,
                name(key), raw("${key.tonic}"), raw(chord.symbol), raw("${chord.root}"),
            ),
        )
    }

    fun romanToChord(id: String): ChoiceExercise {
        val key = key()
        val chord = key.triads.random(random)
        val others = (key.triads - chord).shuffled(random).take(2)
        return choice(
            id, Concept.DIATONIC_CHORDS, "roman:${chord.symbol}:${key.tonic}",
            prompt = res(R.string.ask_roman_chord, name(key), roman(key, chord)),
            right = raw(chord.symbol),
            wrong = (others + otherMode(chord)).map { raw(it.symbol) },
            hint = res(R.string.hint_diatonic),
            explanation = diatonic(key),
        )
    }

    fun chordToRoman(id: String): ChoiceExercise {
        val key = key()
        val chord = key.triads.random(random)
        return choice(
            id, Concept.DIATONIC_CHORDS, "chord:${chord.symbol}:${key.tonic}",
            prompt = res(R.string.ask_chord_roman, name(key), raw(chord.symbol)),
            right = roman(key, chord),
            wrong = (key.triads - chord).shuffled(random).take(3).map { roman(key, it) },
            hint = scale(key),
            explanation = diatonic(key),
        )
    }

    /** Its root is in the scale, but major and minor have been swapped. */
    fun outsider(id: String): ChoiceExercise {
        val key = key()
        val real = key.triads.take(6).random(random)
        val foreign = otherMode(real)
        return choice(
            id, Concept.DIATONIC_CHORDS, "outsider:${foreign.symbol}:${key.tonic}",
            prompt = res(R.string.ask_outsider, name(key)),
            right = raw(foreign.symbol),
            wrong = (key.triads - real).shuffled(random).take(3).map { raw(it.symbol) },
            hint = res(R.string.hint_diatonic),
            explanation = res(
                R.string.explain_outsider,
                raw(foreign.symbol), roman(key, real), name(key), raw(real.symbol),
            ),
        )
    }

    fun romanKeys(id: String, dominantSeventh: Boolean): KeysExercise {
        val key = key()
        val chord = if (dominantSeventh) key.seventh(5) else key.triad((2..6).random(random))
        return keys(id, Concept.DIATONIC_CHORDS, key, chord, res(R.string.hint_diatonic))
    }

    private fun keys(id: String, concept: Concept, key: TonalContext, chord: Chord, hint: Label) =
        KeysExercise(
            id = id,
            concept = concept,
            prompt = res(R.string.ask_keys_roman, name(key), roman(key, chord)),
            chord = chord,
            hint = hint,
            explanation = ExerciseFactory.explain(chord),
            key = "romankeys:${chord.symbol}:${key.tonic}",
        )

    private fun choice(
        id: String,
        concept: Concept,
        key: String,
        prompt: Label,
        right: Label,
        wrong: List<Label>,
        hint: Label,
        explanation: Label,
    ): ChoiceExercise {
        val options = (listOf(right) + wrong).shuffled(random)
        return ChoiceExercise(
            id = id,
            concept = concept,
            prompt = prompt,
            options = options.map { Option(it) },
            correct = options.indexOf(right),
            hint = hint,
            explanation = explanation,
            key = key,
        )
    }

    companion object {
        val KEYS = listOf("C", "G", "D", "A", "F", "Bb", "Eb").map { TonalContext(NoteName.parse(it)) }

        fun name(key: TonalContext): Label = res(R.string.key_major, raw("${key.tonic}"))

        private fun roman(key: TonalContext, chord: Chord): Label = raw(checkNotNull(key.roman(chord)))

        private fun scale(key: TonalContext): Label =
            res(R.string.hint_scale, name(key), raw(key.scale.joinToString(" ")))

        private fun explainDegree(key: TonalContext, degree: Int): Label = res(
            R.string.explain_degree,
            name(key), raw(key.scale.joinToString(" ")), raw("$degree"), raw("${key.scale[degree - 1]}"),
        )

        private fun diatonic(key: TonalContext): Label = res(
            R.string.explain_diatonic,
            name(key),
            raw(key.triads.joinToString(", ") { "${it.symbol} (${key.roman(it)})" }),
        )

        private fun otherMode(chord: Chord) = chord.copy(
            quality = if (chord.quality == ChordQuality.MINOR) ChordQuality.MAJOR else ChordQuality.MINOR,
        )
    }
}
