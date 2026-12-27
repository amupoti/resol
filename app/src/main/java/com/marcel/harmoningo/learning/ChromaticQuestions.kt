package com.marcel.harmoningo.learning

import com.marcel.harmoningo.R
import com.marcel.harmoningo.music.Chord
import com.marcel.harmoningo.music.ChordQuality
import com.marcel.harmoningo.music.Interval
import com.marcel.harmoningo.music.Note
import com.marcel.harmoningo.music.NoteName
import com.marcel.harmoningo.music.TonalContext
import com.marcel.harmoningo.music.VoiceLeading

/** Questions of the last routes: changes of key, jazz chords and free choices. */
private fun above(note: NoteName, interval: Interval): NoteName = Note(note, 4).up(interval).name

private fun notes(names: List<NoteName>): Label = raw(names.joinToString(" "))

/** E#, B#, Fb and Cb are right, but they would only distract here. */
private fun simple(name: NoteName) = kotlin.math.abs(name.accidental) <= 1 &&
    (name.accidental == 0 || name.pitchClass !in Interval.MAJOR_SCALE)

/** Another chord with the same function. Options with an arguable function are left out. */
fun LessonMaker.substitute(keys: List<TonalContext>) = ask {
    val key = key(keys)
    val (from, to, wrong) = listOf(
        Triple("IV", "ii", "I V vii°"), Triple("ii", "IV", "I V iii"),
        Triple("I", "vi", "ii IV V"), Triple("V", "vii°", "I ii IV"),
    ).random(random)
    val chord = LessonMaker.chord(key, from)
    val right = LessonMaker.chord(key, to)
    choice(
        "substitute:$from:${key.tonic}",
        prompt = res(R.string.ask_substitute, LessonMaker.name(key), raw(chord.symbol), LessonMaker.roman(from)),
        right = raw(right.symbol),
        wrong = LessonMaker.split(wrong).map { raw(LessonMaker.chord(key, it).symbol) },
        explanation = res(
            R.string.explain_substitute,
            raw(chord.symbol), raw(right.symbol), notes(VoiceLeading.common(chord, right)),
        ),
    )
}

/** The parallel key that lends a chord. */
fun LessonMaker.lender(keys: List<TonalContext>, about: List<String>) = ask {
    val key = key(keys)
    val numeral = about.random(random)
    val chord = LessonMaker.chord(key, numeral)
    choice(
        "lender:$numeral:${key.tonic}",
        prompt = res(R.string.ask_lender, LessonMaker.name(key), raw(chord.symbol), LessonMaker.roman(numeral)),
        right = LessonMaker.name(key.parallel),
        wrong = listOf(key.relative, TonalContext(key.scale[4]), TonalContext(key.scale[1], true)).map(LessonMaker::name),
        explanation = res(
            R.string.explain_lender,
            LessonMaker.name(key.parallel), raw(key.parallel.scale.joinToString(" ")), raw(chord.symbol), notes(LessonMaker.names(chord)),
        ),
    )
}

/** The only chord of a progression with a note from outside the key. */
fun LessonMaker.outsider(keys: List<TonalContext>, patterns: List<String>) = ask {
    val key = key(keys)
    val pattern = patterns.random(random)
    val chords = show(key, pattern).chords
    val numeral = LessonMaker.split(pattern)
        .single { LessonMaker.foreign(key, LessonMaker.chord(key, it)).isNotEmpty() }
    val right = LessonMaker.chord(key, numeral)
    choice(
        "outsider:$pattern:${key.tonic}",
        prompt = res(R.string.ask_outsider, LessonMaker.name(key)),
        right = raw(right.symbol),
        wrong = chords.map { raw(it.symbol) },
        explanation = LessonMaker.explainChord(key, numeral),
        progression = show(key, pattern),
    )
}

/** Where a progression ends up. Each pair is the pattern and the degree that becomes the tonic. */
fun LessonMaker.restingKey(keys: List<TonalContext>, patterns: List<Pair<String, String>>) = ask {
    val key = key(keys)
    val (pattern, rest) = patterns.random(random)
    fun asKey(numeral: String) = LessonMaker.chord(key, numeral)
        .let { TonalContext(it.root, it.quality == ChordQuality.MINOR) }
    val right = asKey(rest)
    val wrong = (patterns.map { it.second }.distinct().shuffled(random) + listOf("I", "V", "IV", "vi")).map(::asKey)
    choice(
        "resting:$pattern:${key.tonic}",
        prompt = res(R.string.ask_resting_key, LessonMaker.name(key)),
        right = LessonMaker.name(right),
        wrong = wrong.map(LessonMaker::name),
        explanation = LessonMaker.explainPattern(key, pattern),
        progression = show(key, pattern),
    )
}

/** One chord, two readings. */
fun LessonMaker.pivotDegree(keys: List<TonalContext>, targets: List<String>) = ask {
    val key = key(keys)
    val target = LessonMaker.chord(key, targets.random(random))
    val next = TonalContext(target.root, target.quality == ChordQuality.MINOR)
    val chord = key.triads.filter { it in next.triads && it.quality != ChordQuality.DIMINISHED }.random(random)
    val right = checkNotNull(next.roman(chord))
    val old = checkNotNull(key.roman(chord))
    choice(
        "pivot:${chord.symbol}:${key.tonic}:${next.tonic}",
        prompt = res(
            R.string.ask_pivot_degree,
            LessonMaker.name(key), raw(chord.symbol), raw(old), LessonMaker.name(next),
        ),
        right = raw(right),
        wrong = (listOf(old) + next.triads.shuffled(random).map { checkNotNull(next.roman(it)) }).map(::raw),
        explanation = res(
            R.string.explain_pivot,
            raw(chord.symbol), raw(old), LessonMaker.name(key), raw(right), LessonMaker.name(next),
        ),
    )
}

/** The chord that confirms the new tonic is its own dominant seventh. */
fun LessonMaker.newDominant(keys: List<TonalContext>, targets: List<String>) = ask {
    val key = key(keys)
    val target = LessonMaker.chord(key, targets.random(random))
    val next = TonalContext(target.root, target.quality == ChordQuality.MINOR)
    val right = LessonMaker.chord(next, "V7")
    val wrong = listOf(key.seventh(5), Chord(target.root, ChordQuality.DOMINANT_SEVENTH), Chord(right.root, ChordQuality.MINOR_SEVENTH))
    choice(
        "newdominant:${key.tonic}:${next.tonic}",
        prompt = res(R.string.ask_new_dominant, LessonMaker.name(key), LessonMaker.name(next)),
        right = raw(right.symbol),
        wrong = wrong.map { raw(it.symbol) },
        explanation = LessonMaker.explainPattern(next, if (next.minor) "V7 i" else "V7 I"),
    )
}

/** A dominant seventh whose seventh is respelled becomes an augmented sixth. */
fun LessonMaker.respelledDominant(keys: List<TonalContext>) = ask {
    val key = key(keys)
    val chord = key.seventh(5)
    val seventh = LessonMaker.names(chord)[3]
    val respelled = above(chord.root, Interval(6, 10))
    val right = TonalContext(above(chord.root, Interval(3, 4)))
    choice(
        "respelled:${key.tonic}",
        prompt = res(
            R.string.ask_respelled,
            LessonMaker.name(key), raw(chord.symbol), raw("$seventh"), raw("$respelled"),
        ),
        right = LessonMaker.name(right),
        wrong = listOf(key, TonalContext(chord.root), TonalContext(right.scale[4])).map(LessonMaker::name),
        explanation = res(
            R.string.explain_respelled,
            raw("${chord.root}"), raw("$respelled"), raw("${right.scale[4]}"), LessonMaker.name(right),
        ),
    )
}

/** Any note of a diminished seventh can be the leading tone of a new key. */
fun LessonMaker.diminishedDoor(keys: List<TonalContext>) = ask {
    val key = key(keys)
    val chord = Chord(above(key.tonic, Interval(7, 11)), ChordQuality.DIMINISHED_SEVENTH)
    val names = LessonMaker.names(chord)
    // The seventh would need a double flat; from the others the new tonic is easy to write.
    val doors = names.take(3).map { it to above(it, Interval(2, 1)) }.filter { simple(it.second) }
    val (leading, right) = doors.random(random)
    choice(
        "door:$leading:${key.tonic}",
        prompt = res(R.string.ask_diminished_door, LessonMaker.name(key), raw(chord.symbol), notes(names), raw("$leading")),
        right = raw("$right"),
        wrong = (doors.map { it.second } + above(leading, Interval(2, 2)) + leading).map { raw("$it") },
        explanation = res(R.string.explain_diminished_door, raw("$leading"), raw("$right")),
    )
}

private val TENSIONS = listOf(
    Interval(9, 13), Interval(9, 14), Interval(9, 15), Interval(11, 18), Interval(13, 20), Interval(13, 21),
)

/** The colour notes above a dominant chord. */
fun LessonMaker.tension(keys: List<TonalContext>, altered: Boolean, askName: Boolean) = ask {
    val key = key(keys)
    val chord = key.seventh(5)
    val possible = TENSIONS.filter { simple(above(chord.root, it)) }
    val asked = possible.filter { (it.label.first().isDigit()) != altered }.random(random)
    val note = raw("${above(chord.root, asked)}")
    val others = (possible - asked).shuffled(random)
    choice(
        "tension$askName:${asked.label}:${key.tonic}",
        prompt = res(
            if (askName) R.string.ask_tension_name else R.string.ask_tension_note,
            LessonMaker.name(key), raw(chord.symbol), if (askName) note else raw(asked.label),
        ),
        right = if (askName) raw(asked.label) else note,
        wrong = others.map { if (askName) raw(it.label) else raw("${above(chord.root, it)}") },
        explanation = res(R.string.explain_tension, raw(chord.symbol), note, raw(asked.label)),
    )
}

/** Two dominants a tritone apart have the same third and seventh, swapped. */
fun LessonMaker.sharedGuides(keys: List<TonalContext>) = ask {
    val key = key(keys)
    val dominant = LessonMaker.chord(key, "V7")
    val substitute = LessonMaker.chord(key, "subV7")
    val names = LessonMaker.names(dominant)
    val other = LessonMaker.names(substitute)
    choice(
        "sharedguides:${key.tonic}",
        prompt = res(R.string.ask_shared_guides, LessonMaker.name(key), raw(dominant.symbol), raw(substitute.symbol)),
        right = notes(listOf(names[1], names[3])),
        wrong = listOf(0 to 2, 0 to 3, 1 to 2).map { (a, b) -> notes(listOf(names[a], names[b])) },
        explanation = res(
            R.string.explain_shared_guides,
            raw(dominant.symbol), notes(listOf(names[1], names[3])), raw(substitute.symbol), notes(listOf(other[1], other[3])),
        ),
    )
}

private val NINTHS = listOf(
    ChordQuality.DOMINANT_NINTH, ChordQuality.MINOR_NINTH, ChordQuality.MAJOR_NINTH, ChordQuality.DOMINANT_FLAT_NINTH,
)

private fun rootless(chord: Chord): List<NoteName> = LessonMaker.names(chord).let { listOf(it[1], it[3], it[4]) }

/** Somebody else plays the bass and the hand keeps the third, the seventh and the ninth. */
fun LessonMaker.rootlessName(keys: List<TonalContext>) = ask {
    val key = key(keys)
    val chord = LessonMaker.chord(key, listOf("ii9", "V9", "Imaj9", "vi9").random(random))
    choice(
        "rootlessname:${chord.symbol}:${key.tonic}",
        prompt = res(R.string.ask_rootless_name, LessonMaker.name(key), raw("${chord.root}"), notes(rootless(chord))),
        right = raw(chord.symbol),
        wrong = NINTHS.map { raw(chord.copy(quality = it).symbol) },
        explanation = ExerciseFactory.explain(chord),
    )
}

fun LessonMaker.rootlessNotes(keys: List<TonalContext>) = ask {
    val key = key(keys)
    val chord = LessonMaker.chord(key, listOf("ii9", "V9", "Imaj9", "vi9").random(random))
    val names = LessonMaker.names(chord)
    choice(
        "rootlessnotes:${chord.symbol}:${key.tonic}",
        prompt = res(R.string.ask_rootless_notes, LessonMaker.name(key), raw(chord.symbol)),
        right = notes(rootless(chord)),
        wrong = listOf(names.take(3), listOf(names[0], names[2], names[4]), rootless(chord.copy(quality = NINTHS.first { it != chord.quality })))
            .map(::notes),
        explanation = ExerciseFactory.explain(chord),
    )
}

/** Three phrases of four bars. */
const val BLUES = "I7 I7 I7 I7 IV7 IV7 I7 I7 V7 IV7 I7 V7"

fun LessonMaker.bluesBar(keys: List<TonalContext>, askNumeral: Boolean) = ask {
    val key = key(keys)
    val bar = listOf(1, 4, 5, 6, 7, 9, 10, 11, 12).random(random)
    val numeral = LessonMaker.split(BLUES)[bar - 1]
    fun shown(numeral: String) =
        if (askNumeral) LessonMaker.roman(numeral) else raw(LessonMaker.chord(key, numeral).symbol)
    choice(
        "blues$askNumeral:$bar:${key.tonic}",
        prompt = res(
            if (askNumeral) R.string.ask_blues_degree else R.string.ask_blues_chord,
            raw("${key.tonic}"), raw("$bar"),
        ),
        right = shown(numeral),
        wrong = listOf("I7", "IV7", "V7", "ii7").map(::shown),
        explanation = res(
            R.string.explain_blues,
            *LessonMaker.split(BLUES).chunked(4)
                .map { row -> raw(row.joinToString(" – ") { LessonMaker.chord(key, it).symbol }) }.toTypedArray(),
        ),
    )
}

/** Both ends of the augmented sixth open towards the same note. */
fun LessonMaker.sixthOpens(keys: List<TonalContext>) = ask {
    val key = key(keys)
    val chord = LessonMaker.chord(key, "+6")
    val names = LessonMaker.names(chord)
    val right = above(key.tonic, Interval(5, 7))
    choice(
        "sixth:${key.tonic}",
        prompt = res(R.string.ask_sixth_opens, LessonMaker.name(key), raw("${names[0]}"), raw("${names[3]}")),
        right = raw("$right"),
        wrong = listOf(key.tonic, key.scale[3], key.scale[2]).map { raw("$it") },
        explanation = LessonMaker.explainPattern(key, if (key.minor) "+6 V i" else "+6 V I"),
    )
}

/** Notes piled up in fourths instead of thirds. */
fun LessonMaker.quartal() = ask {
    val start = listOf("D", "E", "A", "G", "B", "C", "F#").map(NoteName::parse).random(random)
    val fourth = Interval(4, 5)
    val fifth = Interval(5, 7)
    val key = TonalContext(start)
    val second = above(start, fourth)
    val count = random.nextInt(3, 5)
    val right = generateSequence(start) { above(it, fourth) }.take(count).toList()
    val fifths = generateSequence(start) { above(it, fifth) }.take(count).toList()
    val thirds = listOf(1, 3, 5, 7).take(count).map { key.scale[it - 1] }
    choice(
        "quartal$count:$start",
        prompt = res(R.string.ask_quartal, raw("$start")),
        right = notes(right),
        wrong = listOf(thirds, fifths, listOf(start, second) + thirds.drop(2)).map(::notes),
        explanation = res(R.string.explain_quartal, notes(right)),
    )
}

/** One note of the melody for each chord: which progression contains them all? */
fun LessonMaker.melody(keys: List<TonalContext>, patterns: List<String>) = ask {
    val key = key(keys)
    fun tones(pattern: String) = show(key, pattern).chords.map(LessonMaker::names)
    fun fits(melody: List<NoteName>, pattern: String) =
        tones(pattern).withIndex().all { (index, names) -> melody[index] in names }
    val (right, melody) = generateSequence { patterns.random(random) }.map { pattern ->
        pattern to tones(pattern).map { it.random(random) }
    }.first { (right, melody) -> (patterns - right).count { !fits(melody, it) } >= 2 }
    choice(
        "melody:$right:${melody.joinToString("")}:${key.tonic}",
        prompt = res(R.string.ask_melody, LessonMaker.name(key), notes(melody)),
        right = raw(LessonMaker.symbols(key, right)),
        wrong = (patterns - right).filter { !fits(melody, it) }.shuffled(random).map { raw(LessonMaker.symbols(key, it)) },
        explanation = res(
            R.string.explain_melody,
            Label.Joined(
                show(key, right).chords.map { raw("${it.symbol}: ${LessonMaker.names(it).joinToString(" ")}") }, "; ",
            ),
        ),
    )
}

/** Changes the chord under a note. Anything else that would also be right is not offered. */
fun LessonMaker.reharmonize(keys: List<TonalContext>, borrowed: Boolean) = ask {
    val key = key(keys)
    val diatonic = listOf("I", "ii", "iii", "IV", "V", "vi")
    val lent = listOf("iv", "bVI", "bVII", "bIII")
    val now = listOf("I", "IV", "V").random(random)
    val from = if (borrowed) lent else diatonic - now
    fun has(numeral: String, note: NoteName) = note in LessonMaker.names(LessonMaker.chord(key, numeral))
    val note = LessonMaker.names(LessonMaker.chord(key, now)).filter { n -> from.any { has(it, n) } }.random(random)
    val right = from.filter { has(it, note) }.random(random)
    val wrong = (from.filter { !has(it, note) } + (if (borrowed) diatonic - now else lent)).shuffled(random)
    choice(
        "reharmonize$borrowed:$now:$note:${key.tonic}",
        prompt = res(
            if (borrowed) R.string.ask_reharmonize_borrowed else R.string.ask_reharmonize_diatonic,
            LessonMaker.name(key), raw("$note"), raw(LessonMaker.chord(key, now).symbol),
        ),
        right = raw(LessonMaker.chord(key, right).symbol),
        wrong = wrong.map { raw(LessonMaker.chord(key, it).symbol) },
        explanation = LessonMaker.explainChord(key, right),
    )
}

/** In which bar do the chords start to change faster? */
fun LessonMaker.harmonicRhythm(keys: List<TonalContext>) = ask {
    val key = key(keys)
    val fast = (1..4).random(random)
    val slow = listOf("I", "vi", "IV", "ii", "I").shuffled(random).map { LessonMaker.chord(key, it).symbol }
    val quick = "${LessonMaker.chord(key, "IV").symbol} ${LessonMaker.chord(key, "V").symbol}"
    val bars = (1..4).map { if (it == fast) quick else slow[it] }
    choice(
        "rhythm:$fast:${key.tonic}",
        prompt = res(R.string.ask_harmonic_rhythm, LessonMaker.name(key), raw(bars.joinToString(" | "))),
        right = raw("$fast"),
        wrong = (1..4).map { raw("$it") },
        explanation = res(R.string.explain_harmonic_rhythm, raw("$fast")),
    )
}
