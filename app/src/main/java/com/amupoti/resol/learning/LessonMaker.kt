package com.amupoti.resol.learning

import com.amupoti.resol.R
import com.amupoti.resol.audio.ProgressionTimeline
import com.amupoti.resol.audio.SoundStep
import com.amupoti.resol.music.Chord
import com.amupoti.resol.music.ChordBuilder
import com.amupoti.resol.music.ChordQuality
import com.amupoti.resol.music.Note
import com.amupoti.resol.music.NoteName
import com.amupoti.resol.music.RomanNumerals
import com.amupoti.resol.music.TonalContext
import kotlin.random.Random

/**
 * Writes one lesson of the advanced routes, in order. Most questions come from patterns of
 * numerals ("I vi=ii V7/V V"), so the same pattern gives a question in any key. Lessons
 * go from easy keys to all of them, and from recognising to building and listening.
 */
class LessonMaker(
    private val concept: Concept,
    private val hint: Label,
    val random: Random,
) {
    private val items = mutableListOf<Activity>()
    val activities: List<Activity> get() = items
    private var lastKey: TonalContext? = null

    fun key(keys: List<TonalContext>): TonalContext =
        (keys - setOfNotNull(lastKey)).ifEmpty { keys }.random(random).also { lastKey = it }

    fun explain(
        title: Int,
        body: Int,
        progression: Progression? = null,
        chords: List<Chord> = emptyList(),
        circle: Boolean = false,
    ) {
        items += Explanation("a${items.size + 1}", res(title), res(body), chords, progression, circle)
    }

    fun piano(key: TonalContext, pattern: String) {
        items += RealPianoPractice("a${items.size + 1}", RomanNumerals.chords(key, pattern))
    }

    /** Adds a question that has not appeared yet in this lesson, if there is one. */
    fun ask(make: () -> Exercise) {
        val asked = items.filterIsInstance<Exercise>().map { it.key }.toSet()
        var exercise = make()
        repeat(12) { if (exercise.key in asked) exercise = make() }
        items += exercise
    }

    /** Wrong options come closest first; repeated ones are dropped and three are kept. */
    fun choice(
        key: String,
        prompt: Label,
        right: Label,
        wrong: List<Label>,
        explanation: Label,
        progression: Progression? = null,
        sound: List<SoundStep>? = null,
        circle: CirclePrompt? = null,
        hint: Label = if (sound == null) this.hint else res(R.string.hint_ear_pattern),
    ): ChoiceExercise {
        val options = (listOf(right) + wrong.distinct().filter { it != right }.take(3)).shuffled(random)
        return ChoiceExercise(
            id = "a${items.size + 1}",
            concept = concept,
            prompt = prompt,
            options = options.map { Option(it) },
            correct = options.indexOf(right),
            hint = hint,
            explanation = explanation,
            progression = progression,
            sound = sound?.let(::SoundPrompt),
            circle = circle,
            key = key,
        )
    }

    fun keys(prompt: Label, chord: Chord, key: String): KeysExercise = KeysExercise(
        id = "a${items.size + 1}",
        concept = concept,
        prompt = prompt,
        chord = chord,
        hint = hint,
        explanation = ExerciseFactory.explain(chord),
        key = key,
    )

    fun harmony(key: TonalContext, melody: List<Note>, borrowed: Boolean, example: String): HarmonizeExercise {
        val names = melody.joinToString(" ") { "${it.name}" }
        val exercise = HarmonizeExercise(
            id = "a${items.size + 1}",
            concept = concept,
            prompt = res(if (borrowed) R.string.ask_harmonize_borrowed else R.string.ask_harmonize, name(key)),
            tonality = key,
            melody = melody,
            offers = Harmonization.offers(borrowed),
            needsBorrowed = borrowed,
            hint = hint,
            explanation = raw(""),
            key = "harmonize$borrowed:$names:${key.tonic}",
        )
        val count = Harmonization.solutions(exercise).size
        return exercise.copy(
            explanation = res(R.string.explain_harmonize, raw("$count"), raw(symbols(key, example))),
        )
    }

    // Questions about patterns

    /** Which degree is this chord of a visible progression? */
    fun numeral(keys: List<TonalContext>, patterns: List<String>, about: List<String>) = ask {
        val key = key(keys)
        val pattern = patterns.filter { p -> split(p).any(about::contains) }.random(random)
        val numerals = split(pattern)
        val focus = numerals.indices.filter { numerals[it] in about }.random(random)
        val chord = chord(key, numerals[focus])
        val others = (about.shuffled(random) + numerals.shuffled(random) + common(key))
            .filter { chord(key, it).symbol != chord.symbol }
        choice(
            "numeral:$focus:$pattern:${key.tonic}",
            prompt = res(R.string.ask_secondary_role, name(key), raw(chord.symbol)),
            right = roman(numerals[focus]),
            wrong = others.map(::roman),
            explanation = explainChord(key, numerals[focus]),
            progression = show(key, pattern, focus),
        )
    }

    /** Which chord is this degree? The other options keep the root or belong to the topic. */
    fun chordOf(keys: List<TonalContext>, about: List<String>) = ask {
        val key = key(keys)
        val numeral = about.random(random)
        val chord = chord(key, numeral)
        val others = (about - numeral).shuffled(random).take(2).map { chord(key, it) } +
            sameRoot(chord) + common(key).shuffled(random).map { chord(key, it) }
        choice(
            "chordof:$numeral:${key.tonic}",
            prompt = res(R.string.ask_roman_chord, name(key), roman(numeral)),
            right = raw(chord.symbol),
            wrong = others.filter { it.symbol != chord.symbol }.map { raw(it.symbol) },
            explanation = explainChord(key, numeral),
        )
    }

    fun play(keys: List<TonalContext>, about: List<String>) = ask {
        val key = key(keys)
        val numeral = about.random(random)
        keys(
            res(R.string.ask_keys_roman, name(key), roman(numeral)),
            chord(key, numeral),
            "play:$numeral:${key.tonic}",
        )
    }

    /** The only note of the chord that does not belong to the scale of the key. */
    fun foreignNote(keys: List<TonalContext>, about: List<String>) = ask {
        val key = key(keys)
        val numeral = about.filter { foreign(key, chord(key, it)).size == 1 }.random(random)
        val chord = chord(key, numeral)
        val right = foreign(key, chord).single()
        choice(
            "foreign:$numeral:${key.tonic}",
            prompt = res(R.string.ask_chromatic, name(key), raw(chord.symbol)),
            right = raw("$right"),
            wrong = (names(chord) - right).map { raw("$it") },
            explanation = Label.Joined(listOf(explainChord(key, numeral), HarmonyExercises.scale(key)), " "),
        )
    }

    /** From the chords to the numerals of the whole progression. */
    fun romans(keys: List<TonalContext>, patterns: List<String>) = ask {
        val key = key(keys)
        val right = patterns.random(random)
        choice(
            "romans:$right:${key.tonic}",
            prompt = res(R.string.ask_cadence_romans, name(key), raw(symbols(key, right))),
            right = roman(right),
            wrong = others(right, patterns).map(::roman),
            explanation = explainPattern(key, right),
            progression = show(key, right),
        )
    }

    /** From the numerals to the chords. */
    fun chords(keys: List<TonalContext>, patterns: List<String>) = ask {
        val key = key(keys)
        val right = patterns.random(random)
        choice(
            "chords:$right:${key.tonic}",
            prompt = res(R.string.ask_cadence_chords, name(key), roman(right)),
            right = raw(symbols(key, right)),
            wrong = others(right, patterns).map { raw(symbols(key, it)) },
            explanation = explainPattern(key, right),
        )
    }

    /** The same degrees in another key; wrong options change a chord or land elsewhere. */
    fun transpose(keys: List<TonalContext>, patterns: List<String>) = ask {
        val from = key(keys)
        val to = key(keys - from)
        val elsewhere = (keys - from - to).shuffled(random)
        val pattern = patterns.random(random)
        val swapped = RomanNumerals.chords(to, pattern).let { chords ->
            val index = chords.indices.random(random)
            chords.mapIndexed { i, c -> if (i == index) sameRoot(c).first() else c }
        }
        choice(
            "transpose:$pattern:${from.tonic}:${to.tonic}",
            prompt = res(R.string.ask_transpose, raw(symbols(from, pattern)), name(from), name(to)),
            right = raw(symbols(to, pattern)),
            wrong = listOf(raw(symbols(swapped))) +
                others(pattern, patterns).take(1).map { raw(symbols(to, it)) } +
                elsewhere.take(2).map { raw(symbols(it, pattern)) },
            explanation = explainPattern(to, pattern),
            progression = show(from, pattern, showNumerals = true),
        )
    }

    /**
     * Where a tense chord goes. Each pair is the chord and its resolution. Other places
     * where it could also go are never offered as mistakes.
     */
    fun resolve(
        keys: List<TonalContext>,
        pairs: List<Pair<String, String>>,
        prompt: Int = R.string.ask_resolution,
    ) = ask {
        val key = key(keys)
        val (tense, target) = pairs.random(random)
        val chord = chord(key, tense)
        val right = chord(key, target)
        val alsoRight = alsoResolves(key, tense) + right.root.pitchClass
        val others = (pairs.map { it.second }.distinct().shuffled(random) + common(key) + if (key.minor) "III" else "iii")
            .map { chord(key, it) }
            .filter { it.root.pitchClass !in alsoRight && it.symbol != chord.symbol }
            .map { it.symbol }
        choice(
            "resolve:$tense:$target:${key.tonic}",
            prompt = res(prompt, name(key), raw(chord.symbol), roman(tense)),
            right = raw(right.symbol),
            wrong = others.map(::raw),
            explanation = explainPattern(key, "$tense $target"),
            progression = Progression(
                key, listOf(chord, right), hideLast = true, numerals = listOf(tense, target).map(RomanNumerals::shown),
            ),
        )
    }

    /** The tonic, a silence and one of the patterns. Those should differ in what is being learnt. */
    fun ear(keys: List<TonalContext>, patterns: List<String>) = ask {
        val key = key(keys)
        val right = patterns.random(random)
        choice(
            "ear:$right:${key.tonic}",
            prompt = res(R.string.ask_ear_pattern, name(key)),
            right = roman(right),
            wrong = others(right, patterns).map(::roman),
            explanation = explainPattern(key, right),
            progression = show(key, right),
            sound = heard(key, right),
        )
    }

    /** Names what happens in a progression: by reading it or only by listening. */
    fun classify(
        keys: List<TonalContext>,
        prompt: Int,
        labels: List<Pair<String, Int>>,
        listen: Boolean = false,
    ) = ask {
        val key = key(keys)
        val (pattern, label) = labels.random(random)
        choice(
            "classify$listen:$pattern:${key.tonic}",
            prompt = res(prompt, name(key)),
            right = res(label),
            wrong = labels.map { res(it.second) }.distinct().shuffled(random),
            explanation = explainPattern(key, pattern),
            progression = show(key, pattern),
            sound = if (listen) heard(key, pattern) else null,
        )
    }

    fun show(
        key: TonalContext,
        pattern: String,
        focus: Int? = null,
        hideLast: Boolean = false,
        showNumerals: Boolean = false,
    ) = Progression(
        key, RomanNumerals.chords(key, pattern), focus, hideLast, showNumerals,
        numerals = split(pattern).map(RomanNumerals::shown),
    )

    private fun others(right: String, patterns: List<String>): List<String> =
        (patterns - right).shuffled(random)

    companion object {
        /** Keys in order of difficulty: a question takes the first ones or all of them. */
        private fun majors(vararg names: String) = names.map { TonalContext(NoteName.parse(it)) }
        private fun minors(vararg names: String) = names.map { TonalContext(NoteName.parse(it), minor = true) }

        val C = TonalContext(NoteName.parse("C"))
        val A_MINOR = TonalContext(NoteName.parse("A"), minor = true)
        val EASY = majors("C", "G", "F")
        val MEDIUM = majors("C", "G", "F", "D", "Bb")
        val ALL = majors("C", "G", "F", "D", "Bb", "A", "Eb")

        /** Borrowed chords and tritone substitutes of these keys need no strange spellings. */
        val BORROWING = majors("C", "G", "D", "A", "F")
        val EASY_MINOR = minors("A", "E", "D")
        val ALL_MINOR = minors("A", "E", "D", "B", "G", "C")

        fun split(pattern: String): List<String> = RomanNumerals.split(pattern)

        fun chord(key: TonalContext, numeral: String): Chord = RomanNumerals.chord(key, numeral)

        fun name(key: TonalContext): Label = HarmonyExercises.name(key)

        fun roman(pattern: String): Label =
            raw(split(pattern).joinToString(" – ", transform = RomanNumerals::shown))

        fun symbols(chords: List<Chord>): String = chords.joinToString(" – ") { it.symbol }

        fun symbols(key: TonalContext, pattern: String): String =
            symbols(RomanNumerals.chords(key, pattern))

        fun names(chord: Chord): List<NoteName> =
            ChordBuilder.build(chord.copy(bass = null)).map { it.note.name }

        fun foreign(key: TonalContext, chord: Chord): List<NoteName> = names(chord) - key.scale.toSet()

        /** The tonic, long enough to settle, and then what is being asked about. */
        fun heard(key: TonalContext, pattern: String): List<SoundStep> = ProgressionTimeline.question(
            listOf(chord(key, if (key.minor) "i" else "I")), RomanNumerals.chords(key, pattern),
        )

        fun explainChord(key: TonalContext, numeral: String): Label = chord(key, numeral).let {
            res(
                R.string.explain_numeral,
                name(key), raw(it.symbol), roman(numeral),
                raw(ChordBuilder.build(it).joinToString(" ") { tone -> tone.note.name.toString() }),
            )
        }

        fun explainPattern(key: TonalContext, pattern: String): Label =
            res(R.string.explain_cadence, name(key), raw(symbols(key, pattern)), roman(pattern))

        /**
         * Roots of other acceptable resolutions: the tonic that the chord points to, and the
         * sixth degree above it, where a dominant makes a deceptive cadence.
         */
        fun alsoResolves(key: TonalContext, tense: String): Set<Int> {
            val applied = tense.substringAfter('/', "")
            if (applied.isEmpty() && !tense.startsWith("V") && !tense.startsWith("iv")) return emptySet()
            val tonic = chord(key, applied.ifEmpty { if (key.minor) "i" else "I" })
            val sixth = if (tonic.quality == ChordQuality.MINOR) 8 else 9
            val home = tonic.root.pitchClass
            return if (tense.startsWith("V")) setOf(home, (home + sixth) % 12) else setOf(home)
        }

        private fun common(key: TonalContext): List<String> =
            if (key.minor) listOf("i", "iv", "V", "VI") else listOf("I", "ii", "IV", "V", "vi")

        /** The most tempting mistakes: the right root with another type of chord. */
        private fun sameRoot(chord: Chord): List<Chord> = when (chord.quality) {
            ChordQuality.MAJOR -> listOf(ChordQuality.MINOR, ChordQuality.DIMINISHED)
            ChordQuality.MINOR, ChordQuality.DIMINISHED -> listOf(ChordQuality.MAJOR, ChordQuality.DOMINANT_SEVENTH)
            ChordQuality.DOMINANT_SEVENTH -> listOf(ChordQuality.MINOR_SEVENTH, ChordQuality.MAJOR_SEVENTH)
            ChordQuality.DOMINANT_NINTH -> listOf(ChordQuality.MINOR_NINTH, ChordQuality.MAJOR_NINTH)
            else -> listOf(ChordQuality.DOMINANT_SEVENTH, ChordQuality.MINOR)
        }.map { chord.copy(quality = it) }
    }
}
