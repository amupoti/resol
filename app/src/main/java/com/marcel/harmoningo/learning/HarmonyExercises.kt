package com.marcel.harmoningo.learning

import com.marcel.harmoningo.R
import com.marcel.harmoningo.audio.ProgressionTimeline
import com.marcel.harmoningo.audio.SoundStep
import com.marcel.harmoningo.music.Chord
import com.marcel.harmoningo.music.ChordBuilder
import com.marcel.harmoningo.music.ChordQuality
import com.marcel.harmoningo.music.HarmonicFunction
import com.marcel.harmoningo.music.Interval
import com.marcel.harmoningo.music.Note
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

    /** Always about one chord of a visible progression, never about a chord on its own. */
    fun functionOf(id: String): ChoiceExercise {
        val key = key()
        val degrees = listOf(listOf(1, 4, 5, 1), listOf(1, 2, 5, 1), listOf(1, 4, 7, 1)).random(random)
        val focus = (1..3).random(random)
        return functionQuestion(id, key, chords(key, degrees), focus)
    }

    /** A dominant that becomes the tonic, or the predominant, of another key. */
    fun sameChord(id: String): ChoiceExercise {
        val before = key()
        val chord = before.triad(5)
        val becomesTonic = random.nextBoolean()
        val tonic =
            if (becomesTonic) chord.root else Note(chord.root, 4).up(Interval(5, 7)).name
        val key = TonalContext(tonic)
        val question = functionQuestion(
            id, key, chords(key, listOf(1, 4, 5, 1)), if (becomesTonic) 3 else 1,
        )
        return question.copy(
            prompt = res(R.string.ask_same_chord, name(key), raw(chord.symbol), name(before)),
            key = "same:${chord.symbol}:${key.tonic}",
        )
    }

    private fun functionQuestion(
        id: String,
        key: TonalContext,
        chords: List<Chord>,
        focus: Int,
    ): ChoiceExercise {
        val chord = chords[focus]
        val function = checkNotNull(key.function(chord))
        return choice(
            id, Concept.FUNCTIONS, "function$focus:${symbols(chords)}:${key.tonic}",
            prompt = res(R.string.ask_function, name(key), raw(chord.symbol)),
            right = label(function),
            wrong = (BASIC_FUNCTIONS - function).map(::label),
            hint = res(R.string.hint_function),
            explanation = explainFunction(key, chord),
            progression = Progression(key, chords, focus),
        )
    }

    /** The type of a chord is in its notes; the function is in the key. */
    fun functionSentence(id: String): ChoiceExercise {
        val key = key()
        val chords = chords(key, listOf(1, 4, 5, 1))
        val dominant = chords[2]
        return choice(
            id, Concept.FUNCTIONS, "sentence:${key.tonic}",
            prompt = res(R.string.ask_function_sentence, name(key), raw(dominant.symbol)),
            right = res(R.string.sentence_function, raw(key.triad(1).symbol)),
            wrong = listOf(
                res(R.string.sentence_notes, ExerciseFactory.notes(dominant)),
                res(R.string.sentence_formula, raw(dominant.quality.formula)),
                res(R.string.sentence_quality),
            ),
            hint = res(R.string.hint_function_sentence),
            explanation = res(
                R.string.explain_function_sentence,
                name(key), raw(dominant.symbol), raw(key.triad(1).symbol),
            ),
            progression = Progression(key, chords, focus = 2),
        )
    }

    /** The key is established with I, IV, V7 and I before the chord in question. */
    fun earFunction(id: String): ChoiceExercise {
        val key = key()
        val context = chords(key, listOf(1, 4, 5, 1))
        val asked = chord(key, listOf(1, 4, 5).random(random))
        val function = checkNotNull(key.function(asked))
        return choice(
            id, Concept.FUNCTIONS, "earfunction:${asked.symbol}:${key.tonic}",
            prompt = res(R.string.ask_ear_function, name(key)),
            right = label(function),
            wrong = (BASIC_FUNCTIONS - function).map(::label),
            hint = res(R.string.hint_ear_function),
            explanation = explainFunction(key, asked),
            progression = Progression(key, context + asked, focus = context.size),
            sound = ProgressionTimeline.question(context, listOf(asked)),
        )
    }

    fun completeCadence(id: String): ChoiceExercise {
        val key = key()
        val chords = chords(key, listOf(listOf(2, 5, 1), listOf(4, 5, 1), listOf(1, 4, 5, 1)).random(random))
        return choice(
            id, Concept.CADENCES, "complete:${symbols(chords)}",
            prompt = res(R.string.ask_complete, name(key)),
            right = raw(key.triad(1).symbol),
            wrong = listOf(2, 4, 5, 7).shuffled(random).take(3).map { raw(key.triad(it).symbol) },
            hint = res(R.string.hint_cadence),
            explanation = res(
                R.string.explain_complete,
                raw(key.triad(1).symbol), name(key), raw(key.seventh(5).symbol),
            ),
            progression = Progression(key, chords, hideLast = true),
        )
    }

    fun cadenceToRomans(id: String): ChoiceExercise {
        val key = key()
        val right = CADENCES.random(random)
        val chords = chords(key, right)
        return choice(
            id, Concept.CADENCES, "cadenceromans:${symbols(chords)}:${key.tonic}",
            prompt = res(R.string.ask_cadence_romans, name(key), raw(symbols(chords))),
            right = romans(key, right),
            wrong = (CADENCES - listOf(right).toSet()).shuffled(random).take(3).map { romans(key, it) },
            hint = scale(key),
            explanation = explainCadence(key, right),
            progression = Progression(key, chords),
        )
    }

    fun romansToCadence(id: String): ChoiceExercise {
        val key = key()
        val right = CADENCES.random(random)
        return choice(
            id, Concept.CADENCES, "romanscadence:${symbols(chords(key, right))}:${key.tonic}",
            prompt = res(R.string.ask_cadence_chords, name(key), romans(key, right)),
            right = raw(symbols(chords(key, right))),
            wrong = (CADENCES - listOf(right).toSet()).shuffled(random).take(3)
                .map { raw(symbols(chords(key, it))) },
            hint = scale(key),
            explanation = explainCadence(key, right),
        )
    }

    /** The third of V is a semitone below the tonic. */
    fun leadingNote(id: String): ChoiceExercise {
        val key = key()
        val chords = chords(key, listOf(5, 1))
        val leading = key.scale[6]
        return choice(
            id, Concept.CADENCES, "leading:${key.tonic}",
            prompt = res(
                R.string.ask_leading,
                name(key), raw(chords[0].symbol), raw(chords[1].symbol), raw("$leading"),
            ),
            right = raw("${key.tonic}"),
            wrong = listOf(2, 5, 6).map { raw("${key.scale[it - 1]}") },
            hint = scale(key),
            explanation = res(R.string.explain_leading, raw("$leading"), name(key)),
            progression = Progression(key, chords, focus = 0),
        )
    }

    fun earCadence(id: String): ChoiceExercise {
        val key = key()
        val patterns = listOf(listOf(1, 5, 1), listOf(1, 4, 1), listOf(2, 5, 1))
        val right = patterns.random(random)
        return choice(
            id, Concept.CADENCES, "earcadence:$right:${key.tonic}",
            prompt = res(R.string.ask_ear_cadence, name(key)),
            right = romans(key, right),
            wrong = (patterns - listOf(right).toSet()).map { romans(key, it) },
            hint = res(R.string.hint_ear_cadence),
            explanation = explainCadence(key, right),
            progression = Progression(key, chords(key, right)),
            sound = ProgressionTimeline.question(chords(key, listOf(1)), chords(key, right)),
        )
    }

    fun earEnding(id: String): ChoiceExercise {
        val key = key()
        val rests = random.nextBoolean()
        val degrees = if (rests) listOf(1, 4, 5, 1) else listOf(1, 1, 4, 5)
        val chords = chords(key, degrees)
        val labels = listOf(res(R.string.ending_rest), res(R.string.ending_tension))
        return choice(
            id, Concept.CADENCES, "earending$rests:${key.tonic}",
            prompt = res(R.string.ask_ear_ending, name(key)),
            right = labels[if (rests) 0 else 1],
            wrong = listOf(labels[if (rests) 1 else 0]),
            hint = res(R.string.hint_ear_function),
            explanation = explainCadence(key, degrees),
            progression = Progression(key, chords),
            sound = ProgressionTimeline.steps(chords),
        )
    }

    fun secondaryDominant(id: String): ChoiceExercise {
        val key = key()
        val right = key.secondaryDominant
        val wrong = listOf(key.seventh(2), key.seventh(5), Chord(key.tonic, ChordQuality.DOMINANT_SEVENTH))
        return choice(
            id, Concept.SECONDARY_DOMINANT, "secondary:${key.tonic}",
            prompt = res(R.string.ask_secondary, name(key)),
            right = raw(right.symbol),
            wrong = wrong.map { raw(it.symbol) },
            hint = res(R.string.hint_secondary),
            explanation = explainSecondary(key),
        )
    }

    /** The third of V7/V is the raised fourth degree. */
    fun chromaticNote(id: String): ChoiceExercise {
        val key = key()
        val names = ChordBuilder.names(key.secondaryDominant)
        val diatonic = key.seventh(2)
        return choice(
            id, Concept.SECONDARY_DOMINANT, "chromatic:${key.tonic}",
            prompt = res(R.string.ask_chromatic, name(key), raw(key.secondaryDominant.symbol)),
            right = raw(names[1]),
            wrong = (names - names[1]).map { raw(it) },
            hint = scale(key),
            explanation = res(
                R.string.explain_chromatic,
                raw(key.secondaryDominant.symbol), raw(names[1]), raw(diatonic.symbol),
                raw(ChordBuilder.names(diatonic)[1]), raw(key.triad(5).symbol),
            ),
        )
    }

    fun secondaryTarget(id: String): ChoiceExercise {
        val key = key()
        return choice(
            id, Concept.SECONDARY_DOMINANT, "target:${key.tonic}",
            prompt = res(R.string.ask_secondary_target, name(key), raw(key.secondaryDominant.symbol)),
            right = raw(key.triad(5).symbol),
            wrong = listOf(1, 4, 6).map { raw(key.triad(it).symbol) },
            hint = res(R.string.hint_secondary),
            explanation = explainSecondary(key),
        )
    }

    fun secondaryKeys(id: String): KeysExercise = key().let {
        keys(id, Concept.SECONDARY_DOMINANT, it, it.secondaryDominant, res(R.string.hint_secondary))
    }

    /** The same place in the progression holds V7/V or a diatonic chord. */
    fun secondaryRole(id: String): ChoiceExercise {
        val key = key()
        val possible = listOf(key.secondaryDominant, key.seventh(2), key.triad(4))
        val asked = possible.random(random)
        val chords = listOf(key.triad(1), asked, key.seventh(5), key.triad(1))
        return choice(
            id, Concept.SECONDARY_DOMINANT, "role:${asked.symbol}:${key.tonic}",
            prompt = res(R.string.ask_secondary_role, name(key), raw(asked.symbol)),
            right = roman(key, asked),
            wrong = (possible - asked + key.seventh(5)).map { roman(key, it) },
            hint = scale(key),
            explanation = explainFunction(key, asked),
            progression = Progression(key, chords, focus = 1),
        )
    }

    /** V7/V of one key is simply V7 a fifth higher. */
    fun secondaryElsewhere(id: String): ChoiceExercise {
        val before = key()
        val chord = before.secondaryDominant
        val key = TonalContext(before.scale[4])
        return choice(
            id, Concept.SECONDARY_DOMINANT, "elsewhere:${chord.symbol}:${key.tonic}",
            prompt = res(R.string.ask_secondary_elsewhere, name(key), raw(chord.symbol), name(before)),
            right = raw("V7"),
            wrong = listOf(raw("V7/V"), raw("ii7"), raw("Imaj7")),
            hint = scale(key),
            explanation = explainFunction(key, chord),
            progression = Progression(key, listOf(key.triad(1), key.triad(4), chord, key.triad(1)), focus = 2),
        )
    }

    fun earSecondary(id: String): ChoiceExercise {
        val key = key()
        val secondary = random.nextBoolean()
        val asked = if (secondary) key.secondaryDominant else key.seventh(2)
        val chords = listOf(asked, key.seventh(5), key.triad(1))
        val labels = listOf(res(R.string.ear_secondary), res(R.string.ear_diatonic))
        return choice(
            id, Concept.SECONDARY_DOMINANT, "earsecondary$secondary:${key.tonic}",
            prompt = res(R.string.ask_ear_secondary, name(key)),
            right = labels[if (secondary) 0 else 1],
            wrong = listOf(labels[if (secondary) 1 else 0]),
            hint = res(R.string.hint_ear_secondary),
            explanation = explainFunction(key, asked),
            progression = Progression(key, chords, focus = 0),
            sound = ProgressionTimeline.question(listOf(key.triad(1)), chords),
        )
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
        progression: Progression? = null,
        sound: List<SoundStep>? = null,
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
            progression = progression,
            sound = sound?.let(::SoundPrompt),
            key = key,
        )
    }

    companion object {
        val KEYS = listOf("C", "G", "D", "A", "F", "Bb", "Eb").map { TonalContext(NoteName.parse(it)) }

        fun name(key: TonalContext): Label =
            res(if (key.minor) R.string.key_minor else R.string.key_major, raw("${key.tonic}"))

        private fun roman(key: TonalContext, chord: Chord): Label = raw(checkNotNull(key.roman(chord)))

        fun scale(key: TonalContext): Label =
            res(R.string.hint_scale, name(key), raw(key.scale.joinToString(" ")))

        /** Patterns whose numerals and chords are all different from each other. */
        private val CADENCES =
            listOf(listOf(2, 5, 1), listOf(4, 5, 1), listOf(1, 5, 1), listOf(1, 4, 5), listOf(1, 4, 1))

        private val BASIC_FUNCTIONS =
            HarmonicFunction.entries - HarmonicFunction.SECONDARY_DOMINANT

        /** Triads, except for V, which carries its seventh. */
        fun chord(key: TonalContext, degree: Int): Chord =
            if (degree == 5) key.seventh(5) else key.triad(degree)

        private fun chords(key: TonalContext, degrees: List<Int>) = degrees.map { chord(key, it) }

        private fun symbols(chords: List<Chord>) = chords.joinToString(" – ") { it.symbol }

        private fun romans(key: TonalContext, degrees: List<Int>): Label =
            raw(chords(key, degrees).joinToString(" – ") { checkNotNull(key.roman(it)) })

        private fun label(function: HarmonicFunction): Label = res(
            when (function) {
                HarmonicFunction.TONIC -> R.string.function_tonic
                HarmonicFunction.PREDOMINANT -> R.string.function_predominant
                HarmonicFunction.DOMINANT -> R.string.function_dominant
                HarmonicFunction.SECONDARY_DOMINANT -> R.string.function_secondary
            },
        )

        private fun explainFunction(key: TonalContext, chord: Chord): Label = res(
            R.string.explain_function,
            name(key), raw(chord.symbol), roman(key, chord), label(checkNotNull(key.function(chord))),
        )

        private fun explainCadence(key: TonalContext, degrees: List<Int>): Label = res(
            R.string.explain_cadence, name(key), raw(symbols(chords(key, degrees))), romans(key, degrees),
        )

        private fun explainSecondary(key: TonalContext): Label = res(
            R.string.explain_secondary,
            name(key),
            raw(key.triad(5).symbol), raw(key.secondaryDominant.symbol), raw(key.triad(1).symbol),
        )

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
