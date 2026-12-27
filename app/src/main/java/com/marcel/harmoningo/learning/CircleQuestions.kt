package com.marcel.harmoningo.learning

import com.marcel.harmoningo.R
import com.marcel.harmoningo.audio.ProgressionTimeline
import com.marcel.harmoningo.audio.SoundStep
import com.marcel.harmoningo.music.Chord
import com.marcel.harmoningo.music.CircleOfFifths
import com.marcel.harmoningo.music.Interval
import com.marcel.harmoningo.music.Note
import com.marcel.harmoningo.music.NoteName
import com.marcel.harmoningo.music.TonalContext

/** Questions about distances, keys and their neighbours. */
private val FIFTH = Interval(5, 7)
private val FOURTH = Interval(4, 5)

/** Left out: B, whose fifth is F#, comes later in the circle itself. */
private val STARTS = listOf("C", "G", "D", "A", "E", "F", "Bb", "Eb", "Ab").map(NoteName::parse)

/** The place of a major key; F# and Gb share one, and nobody asks about it here. */
private fun at(position: Int) = TonalContext(CircleOfFifths.KEYS[position])

private fun label(position: Int): Label = raw(CircleOfFifths.LABELS[position])

private fun signature(position: Int): Label = raw(accidentals(CircleOfFifths.signature(position)))

private fun accidentals(count: Int) = if (count < 0) "${-count}b" else "$count#"

private fun major(position: Int): Label = LessonMaker.name(at(position))

/** A fifth or a fourth, up or down. A fifth up and a fourth down give the same note. */
fun LessonMaker.distance(fifth: Boolean, up: Boolean) = ask {
    val from = STARTS.random(random)
    val byFifth = Note(from, 4).up(FIFTH).name
    val byFourth = Note(from, 4).up(FOURTH).name
    val right = if (fifth == up) byFifth else byFourth
    val other = if (fifth == up) byFourth else byFifth
    val near = TonalContext(from).scale.let { listOf(it[1], it[2], it[5]) }.shuffled(random)
    choice(
        "distance$fifth$up:$from",
        prompt = res(
            when {
                fifth && up -> R.string.ask_fifth_up
                fifth -> R.string.ask_fifth_down
                up -> R.string.ask_fourth_up
                else -> R.string.ask_fourth_down
            },
            raw("$from"),
        ),
        right = raw("$right"),
        wrong = (listOf(other) + near).map { raw("$it") },
        explanation = res(R.string.explain_distance, raw("$from"), raw("$byFifth"), raw("$byFourth")),
    )
}

/** Two notes going up, one after the other. */
fun LessonMaker.earDistance() = ask {
    val from = Note(STARTS.random(random), 4)
    val fifth = random.nextBoolean()
    val to = from.up(if (fifth) FIFTH else FOURTH)
    val labels = listOf(res(R.string.interval_fifth), res(R.string.interval_fourth))
    choice(
        "eardistance$fifth:${from.name}",
        prompt = res(R.string.ask_ear_distance),
        right = labels[if (fifth) 0 else 1],
        wrong = labels,
        explanation = res(
            if (fifth) R.string.explain_ear_fifth else R.string.explain_ear_fourth,
            raw("${from.name}"), raw("${to.name}"),
        ),
        sound = listOf(SoundStep(listOf(from), 900), SoundStep(listOf(to), 900), SoundStep(listOf(from, to), 1800)),
        hint = res(R.string.hint_ear_distance),
    )
}

/** One or two steps round the circle, in either direction. */
fun LessonMaker.around(steps: Int) = ask {
    val from = (0..11).random(random)
    val right = CircleOfFifths.move(from, steps)
    val wrong = listOf(-steps, steps * 2, -steps * 2, 3).map { CircleOfFifths.move(from, it) }
    choice(
        "around$steps:$from",
        prompt = res(
            when (steps) {
                1 -> R.string.ask_clockwise
                -1 -> R.string.ask_counterclockwise
                2 -> R.string.ask_clockwise_two
                else -> R.string.ask_counterclockwise_two
            },
            label(from),
        ),
        right = label(right),
        wrong = (wrong - right - from).map(::label),
        explanation = res(
            if (steps > 0) R.string.explain_clockwise else R.string.explain_counterclockwise,
            label(from), label(right),
        ),
        circle = CirclePrompt(lit = setOf(from), hidden = right),
    )
}

fun LessonMaker.missingKey() = ask {
    val hidden = (0..11).random(random)
    val before = CircleOfFifths.move(hidden, -1)
    val after = CircleOfFifths.move(hidden, 1)
    choice(
        "missing:$hidden",
        prompt = res(R.string.ask_missing_key, label(before), label(after)),
        right = label(hidden),
        wrong = listOf(3, -3, 6, 5).map { label(CircleOfFifths.move(hidden, it)) },
        explanation = res(R.string.explain_clockwise, label(before), label(hidden)),
        circle = CirclePrompt(lit = setOf(before, after), hidden = hidden),
    )
}

/** Up to [reach] steps from C on each side. */
fun LessonMaker.countAccidentals(reach: Int) = ask {
    val position = ((-reach..reach) - 0).random(random).mod(12)
    val count = CircleOfFifths.signature(position)
    choice(
        "count:$position",
        prompt = res(R.string.ask_signature, major(position)),
        right = signature(position),
        wrong = listOf(-count, count + 1, count - 1).map { raw(accidentals(it)) },
        explanation = explainSignature(position),
        circle = CirclePrompt(lit = setOf(position)),
    )
}

fun LessonMaker.keyWithAccidentals(reach: Int) = ask {
    val position = ((-reach..reach) - 0).random(random).mod(12)
    choice(
        "with:$position",
        prompt = res(R.string.ask_key_with, signature(position)),
        right = major(position),
        wrong = listOf((-position).mod(12), (position + 1) % 12, (position + 11) % 12).map(::major),
        explanation = explainSignature(position),
    )
}

/** Moving one step changes a single note of the scale. */
fun LessonMaker.changedNote(reach: Int) = ask {
    val from = (-reach..reach).random(random)
    val to = if (random.nextBoolean()) from + 1 else from - 1
    val before = at(from.mod(12))
    val after = at(to.mod(12))
    val right = (after.scale - before.scale.toSet()).single()
    choice(
        "changed:$from:$to",
        prompt = res(R.string.ask_changed_note, LessonMaker.name(before), LessonMaker.name(after)),
        right = raw("$right"),
        wrong = (after.scale - right).shuffled(random).map { raw("$it") },
        explanation = res(
            R.string.explain_changed_note,
            LessonMaker.name(after), raw(after.scale.joinToString(" ")), raw("$right"),
        ),
        circle = CirclePrompt(lit = setOf(from.mod(12), to.mod(12))),
    )
}

private fun explainSignature(position: Int): Label = res(
    R.string.explain_signature,
    major(position), signature(position),
    raw(at(position).scale.filter { it.accidental != 0 }.joinToString(" ")),
)

/** The minor key with the same notes, or the major one. */
fun LessonMaker.relative(keys: List<TonalContext>, askMinor: Boolean) = ask {
    val major = key(keys)
    val minor = major.relative
    val from = if (askMinor) major else minor
    val right = from.relative
    val wrong = if (askMinor) {
        listOf(major.parallel, TonalContext(major.scale[1], true), TonalContext(major.scale[2], true))
    } else {
        listOf(minor.parallel, TonalContext(major.scale[3]), TonalContext(major.scale[4]))
    }
    choice(
        "relative$askMinor:${major.tonic}",
        prompt = res(if (askMinor) R.string.ask_relative_minor else R.string.ask_relative_major, LessonMaker.name(from)),
        right = LessonMaker.name(right),
        wrong = wrong.map(LessonMaker::name),
        explanation = explainRelative(major),
    )
}

/** Both keys share the signature; only the resting place tells them apart. */
fun LessonMaker.earRelative(keys: List<TonalContext>) = ask {
    val major = key(keys)
    val rest = if (random.nextBoolean()) major else major.relative
    val pattern = if (rest.minor) "i iv V7 i" else "I IV V7 I"
    val progression = show(rest, pattern)
    choice(
        "earrelative${rest.minor}:${major.tonic}",
        prompt = res(R.string.ask_ear_relative, LessonMaker.name(major), LessonMaker.name(major.relative)),
        right = LessonMaker.name(rest),
        wrong = listOf(LessonMaker.name(rest.relative)),
        explanation = LessonMaker.explainPattern(rest, pattern),
        progression = progression,
        sound = ProgressionTimeline.steps(progression.chords),
    )
}

/** The same scale, read in one key or the other: which one ends at rest here? */
fun LessonMaker.tonicOfRelatives(keys: List<TonalContext>) = ask {
    val major = key(keys)
    val rest = if (random.nextBoolean()) major else major.relative
    val pattern = if (rest.minor) listOf("i iv V i", "i VI V i").random(random) else listOf("I IV V I", "I vi V I").random(random)
    choice(
        "tonicof:$pattern:${major.tonic}",
        prompt = res(R.string.ask_which_relative, raw(LessonMaker.symbols(rest, pattern)), LessonMaker.name(major), LessonMaker.name(major.relative)),
        right = LessonMaker.name(rest),
        wrong = listOf(LessonMaker.name(rest.relative)),
        explanation = LessonMaker.explainPattern(rest, pattern),
    )
}

private fun explainRelative(major: TonalContext): Label = res(
    R.string.explain_relative,
    LessonMaker.name(major), LessonMaker.name(major.relative), raw(major.scale.joinToString(" ")),
)

/** The closest keys are the ones next door on the circle. */
fun LessonMaker.neighbour(reach: Int) = ask {
    val from = (-reach..reach).random(random).mod(12)
    val right = CircleOfFifths.move(from, if (random.nextBoolean()) 1 else -1)
    choice(
        "neighbour:$from:$right",
        prompt = res(R.string.ask_neighbour, major(from)),
        right = LessonMaker.name(at(right)),
        wrong = listOf(3, 4, -3, -4, 5).shuffled(random).map { major(CircleOfFifths.move(from, it)) },
        explanation = res(R.string.explain_neighbour, major(from), major(right)),
        circle = CirclePrompt(lit = setOf(from)),
    )
}

/** A triad that belongs to both keys, or the one that does not. */
fun LessonMaker.sharedChord(reach: Int, askShared: Boolean) = ask {
    val from = (-reach..reach).random(random)
    val here = at(from.mod(12))
    val there = at((if (random.nextBoolean()) from + 1 else from - 1).mod(12))
    val shared = here.triads.filter { it in there.triads }.shuffled(random)
    val only = (here.triads + there.triads).filter { (it in here.triads) != (it in there.triads) }.shuffled(random)
    val right = if (askShared) shared.first() else only.first()
    choice(
        "shared$askShared:${right.symbol}:${here.tonic}:${there.tonic}",
        prompt = res(
            if (askShared) R.string.ask_shared_chord else R.string.ask_unshared_chord,
            LessonMaker.name(here), LessonMaker.name(there),
        ),
        right = raw(right.symbol),
        wrong = (if (askShared) only else shared).map { raw(it.symbol) },
        explanation = res(
            R.string.explain_shared,
            LessonMaker.name(here), LessonMaker.name(there), raw(shared.sortedBy { here.degreeOf(it.root) }.joinToString(" ", transform = Chord::symbol)),
        ),
    )
}

/** Descending fifths that never leave the key. */
val DIATONIC_CIRCLE = listOf("I", "IV", "vii°", "iii", "vi", "ii", "V", "I")

/** Some steps of the sequence are visible; which chord comes next? */
fun LessonMaker.nextInSequence(keys: List<TonalContext>) = ask {
    val key = key(keys)
    val start = (0..4).random(random)
    val window = DIATONIC_CIRCLE.subList(start, start + 4)
    val right = LessonMaker.chord(key, window.last())
    val wrong = (key.triads - window.map { LessonMaker.chord(key, it) }.toSet()).shuffled(random)
    choice(
        "next:$start:${key.tonic}",
        prompt = res(R.string.ask_next_fifth, LessonMaker.name(key)),
        right = raw(right.symbol),
        wrong = wrong.map { raw(it.symbol) },
        explanation = LessonMaker.explainPattern(key, window.joinToString(" ")),
        progression = show(key, window.joinToString(" "), hideLast = true),
    )
}

/** Six of the seven steps are perfect fifths; from 4 to 7 there is a tritone. */
fun LessonMaker.tritoneStep(keys: List<TonalContext>) = ask {
    val key = key(keys)
    val steps = DIATONIC_CIRCLE.zipWithNext { a, b ->
        "${LessonMaker.chord(key, a).root} – ${LessonMaker.chord(key, b).root}"
    }
    choice(
        "tritone:${key.tonic}",
        prompt = res(R.string.ask_tritone_step, LessonMaker.name(key)),
        right = raw(steps[1]),
        wrong = (steps - steps[1]).shuffled(random).map(::raw),
        explanation = res(R.string.explain_tritone_step, LessonMaker.name(key), raw(steps[1]), raw("${key.scale[6]}")),
    )
}

/** A pattern in one key and then in another one: is it still the same? */
fun LessonMaker.earTransposed(keys: List<TonalContext>, patterns: List<String>) = ask {
    val from = key(keys)
    val to = key(keys)
    val first = patterns.random(random)
    val same = random.nextBoolean()
    val second = if (same) first else (patterns - first).random(random)
    val labels = listOf(res(R.string.same_progression), res(R.string.other_progression))
    val chords = listOf(from to first, to to second).map { (key, pattern) -> show(key, pattern).chords }
    choice(
        "eartransposed:$first:$second:${from.tonic}:${to.tonic}",
        prompt = res(R.string.ask_ear_transposed, LessonMaker.name(from), LessonMaker.name(to)),
        right = labels[if (same) 0 else 1],
        wrong = labels,
        explanation = Label.Joined(
            listOf(LessonMaker.explainPattern(from, first), LessonMaker.explainPattern(to, second)), " ",
        ),
        sound = ProgressionTimeline.question(chords[0], chords[1]),
    )
}
