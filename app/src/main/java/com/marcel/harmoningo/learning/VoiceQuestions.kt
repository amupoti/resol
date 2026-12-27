package com.marcel.harmoningo.learning

import com.marcel.harmoningo.R
import com.marcel.harmoningo.audio.SoundStep
import com.marcel.harmoningo.music.Chord
import com.marcel.harmoningo.music.Interval
import com.marcel.harmoningo.music.Note
import com.marcel.harmoningo.music.NoteName
import com.marcel.harmoningo.music.TonalContext
import com.marcel.harmoningo.music.VoiceLeading

/** Questions about single voices: what stays, what moves and where to. */
private fun LessonMaker.pair(key: TonalContext, pairs: List<String>): Pair<Chord, Chord> {
    val (from, to) = LessonMaker.split(pairs.random(random)).map { LessonMaker.chord(key, it) }
    return if (random.nextBoolean()) from to to else to to from
}

private fun notes(names: List<Any>): Label = raw(names.joinToString(" "))

private fun explainCommon(from: Chord, to: Chord): Label = res(
    R.string.explain_common,
    raw(from.symbol), notes(LessonMaker.names(from)),
    raw(to.symbol), notes(LessonMaker.names(to)),
    raw("${VoiceLeading.common(from, to).size}"),
)

/** Only for pairs that share exactly one note. */
fun LessonMaker.commonNote(keys: List<TonalContext>, pairs: List<String>) = ask {
    val key = key(keys)
    val (from, to) = pair(key, pairs)
    val right = VoiceLeading.common(from, to).single()
    val others = (LessonMaker.names(from) + LessonMaker.names(to) - right).distinct().shuffled(random)
    choice(
        "common:${from.symbol}:${to.symbol}:${key.tonic}",
        prompt = res(R.string.ask_common_note, LessonMaker.name(key), raw(from.symbol), raw(to.symbol)),
        right = raw("$right"),
        wrong = others.map { raw("$it") },
        explanation = explainCommon(from, to),
    )
}

fun LessonMaker.countCommon(keys: List<TonalContext>, pairs: List<String>) = ask {
    val key = key(keys)
    val (from, to) = pair(key, pairs)
    choice(
        "countcommon:${from.symbol}:${to.symbol}:${key.tonic}",
        prompt = res(R.string.ask_count_common, LessonMaker.name(key), raw(from.symbol), raw(to.symbol)),
        right = raw("${VoiceLeading.common(from, to).size}"),
        wrong = (0..3).map { raw("$it") },
        explanation = explainCommon(from, to),
    )
}

private fun explainNearest(best: VoiceLeading.Connection): Label = res(
    R.string.explain_nearest,
    notes(best.from.map { it.name }), notes(best.to.map { it.name }), raw(best.chord.symbol), raw("${best.semitones}"),
)

/** The pairs whose smallest movement is a single one, not a tie. */
private fun LessonMaker.connection(key: TonalContext, pairs: List<String>): Pair<Chord, VoiceLeading.Connection> =
    generateSequence { pair(key, pairs) }.take(50)
        .firstNotNullOf { (from, to) -> VoiceLeading.nearest(from, to)?.let { from to it } }

fun LessonMaker.nearest(keys: List<TonalContext>, pairs: List<String>) = ask {
    val key = key(keys)
    val (from, best) = connection(key, pairs)
    val plain = best.chord.copy(bass = null)
    val positions = listOf(plain) + LessonMaker.names(plain).drop(1).map { plain.copy(bass = it) }
    choice(
        "nearest:${from.symbol}:${plain.symbol}:${key.tonic}",
        prompt = res(
            R.string.ask_nearest,
            LessonMaker.name(key), notes(best.from.map { it.name }), raw(plain.symbol),
        ),
        right = raw(best.chord.symbol),
        wrong = positions.map { raw(it.symbol) },
        explanation = explainNearest(best),
    )
}

/** One voice of the smallest movement. */
fun LessonMaker.voiceGoesTo(keys: List<TonalContext>, pairs: List<String>) = ask {
    val key = key(keys)
    val (from, best) = connection(key, pairs)
    val voice = best.from.indices.filter { best.from[it] != best.to[it] }.random(random)
    val right = best.to[voice].name
    choice(
        "voice$voice:${from.symbol}:${best.chord.symbol}:${key.tonic}",
        prompt = res(
            R.string.ask_voice,
            LessonMaker.name(key), raw(from.symbol), raw(best.chord.copy(bass = null).symbol), raw("${best.from[voice].name}"),
        ),
        right = raw("$right"),
        wrong = (best.to.map { it.name } - right + best.from[voice].name).map { raw("$it") },
        explanation = explainNearest(best),
    )
}

/** Only connections that need an inversion, so that the lowest note matters. */
fun LessonMaker.playNearest(keys: List<TonalContext>, pairs: List<String>) = ask {
    val key = key(keys)
    val (from, best) = generateSequence { connection(key, pairs) }.first { it.second.chord.bass != null }
    keys(
        res(
            R.string.ask_play_nearest,
            LessonMaker.name(key), notes(best.from.map { it.name }), raw(best.chord.copy(bass = null).symbol),
        ),
        best.chord,
        "playnearest:${from.symbol}:${best.chord.symbol}:${key.tonic}",
    )
}

private enum class Motion(val label: Int, val moves: List<Pair<Int, Int>>) {
    /** Steps of the scale for the bass and for the upper voice, a tenth above it. */
    CONTRARY(R.string.motion_contrary, listOf(1 to -1, -1 to 1)),
    PARALLEL(R.string.motion_parallel, listOf(1 to 1, -1 to -1)),
    OBLIQUE(R.string.motion_oblique, listOf(0 to 1, 0 to -1, 1 to 0, -1 to 0)),
    SIMILAR(R.string.motion_similar, listOf(1 to 2, -1 to -2, 2 to 1, -2 to -1)),
}

/** By ear, similar and parallel are too close to be told apart here. */
fun LessonMaker.motion(keys: List<TonalContext>, listen: Boolean) = ask {
    val key = key(keys)
    val kinds = if (listen) Motion.entries - Motion.SIMILAR else Motion.entries
    val kind = kinds.random(random)
    val (down, up) = kind.moves.random(random)
    val bass = (2..5).random(random)
    fun at(step: Int) = Note(key.tonic, 3 + step.floorDiv(7))
        .up(Interval(step.mod(7) + 1, Interval.MAJOR_SCALE[step.mod(7)]))
    val low = listOf(at(bass), at(bass + down))
    val high = listOf(at(bass + 9), at(bass + 9 + up))
    fun line(notes: List<Note>) = raw(notes.joinToString(" – ") { "${it.name}" })
    choice(
        "motion$listen:$kind:$down:$up:$bass:${key.tonic}",
        prompt = if (listen) {
            res(R.string.ask_ear_motion, LessonMaker.name(key))
        } else {
            res(R.string.ask_motion, LessonMaker.name(key), line(low), line(high))
        },
        right = res(kind.label),
        wrong = kinds.map { res(it.label) },
        explanation = res(R.string.explain_motion, line(low), line(high), res(kind.label)),
        sound = low.indices.map { SoundStep(listOf(low[it], high[it]), if (it == 0) 1100 else 1900) }
            .takeIf { listen },
        hint = res(R.string.f03_hint),
    )
}

private fun guides(chord: Chord): List<NoteName> = LessonMaker.names(chord).let { listOf(it[1], it[3]) }

/** The third and the seventh say which type of chord it is. */
fun LessonMaker.guidePair(keys: List<TonalContext>, about: List<String>) = ask {
    val key = key(keys)
    val numeral = about.random(random)
    val chord = LessonMaker.chord(key, numeral)
    val names = LessonMaker.names(chord)
    choice(
        "guides:$numeral:${key.tonic}",
        prompt = res(R.string.ask_guides, LessonMaker.name(key), raw(chord.symbol)),
        right = notes(guides(chord)),
        wrong = listOf(0 to 2, 0 to 1, 2 to 3).map { (a, b) -> notes(listOf(names[a], names[b])) },
        explanation = LessonMaker.explainChord(key, numeral),
    )
}

/** Between chords a fifth apart, the seventh falls a step and the third stays. */
fun LessonMaker.guideMove(keys: List<TonalContext>, pairs: List<String>) = ask {
    val key = key(keys)
    val pair = pairs.random(random)
    val (from, to) = LessonMaker.split(pair).map { LessonMaker.chord(key, it) }
    val seventh = guides(from)[1]
    val right = guides(to)[0]
    choice(
        "guidemove:$pair:${key.tonic}",
        prompt = res(
            R.string.ask_guide_move,
            LessonMaker.name(key), raw(from.symbol), raw(to.symbol), raw("$seventh"),
        ),
        right = raw("$right"),
        wrong = (LessonMaker.names(to) - right - seventh).shuffled(random).map { raw("$it") },
        explanation = explainGuides(from, to),
        progression = show(key, pair),
    )
}

fun LessonMaker.guideStays(keys: List<TonalContext>, pairs: List<String>) = ask {
    val key = key(keys)
    val pair = pairs.random(random)
    val (from, to) = LessonMaker.split(pair).map { LessonMaker.chord(key, it) }
    val third = guides(from)[0]
    val roles = listOf(1, 3, 5, 7).map { res(ExerciseFactory.degreeName(it)) }
    choice(
        "guidestays:$pair:${key.tonic}",
        prompt = res(
            R.string.ask_guide_stays,
            LessonMaker.name(key), raw(from.symbol), raw(to.symbol), raw("$third"),
        ),
        right = roles[LessonMaker.names(to).indexOf(third)],
        wrong = roles,
        explanation = explainGuides(from, to),
    )
}

private fun explainGuides(from: Chord, to: Chord): Label = res(
    R.string.explain_guides,
    raw(from.symbol), notes(guides(from)), raw(to.symbol), notes(guides(to)),
)

/** What the lowest voice plays through the whole progression. */
fun LessonMaker.bassLine(keys: List<TonalContext>, patterns: List<String>) = ask {
    val key = key(keys)
    val pattern = patterns.random(random)
    val chords = LessonMaker.split(pattern).map { LessonMaker.chord(key, it) }
    fun line(notes: List<NoteName>) = raw(notes.joinToString(" – "))
    val right = chords.map { it.bass ?: it.root }
    val wrong = listOf(chords.map { it.root }, chords.map { LessonMaker.names(it)[1] }, chords.map { LessonMaker.names(it)[2] })
    choice(
        "bassline:$pattern:${key.tonic}",
        prompt = res(
            R.string.ask_bass_line, LessonMaker.name(key), raw(LessonMaker.symbols(chords)),
        ),
        right = line(right),
        wrong = wrong.map(::line),
        explanation = LessonMaker.explainPattern(key, pattern),
    )
}

/** Close position has no room for another chord tone between two voices. */
fun LessonMaker.spacing(keys: List<TonalContext>) = ask {
    val key = key(keys)
    val chord = key.triads.take(6).random(random)
    val names = LessonMaker.names(chord)
    val start = (0..2).random(random)
    val open = random.nextBoolean()
    val order = if (open) listOf(0, 2, 1) else listOf(0, 1, 2)
    val labels = listOf(res(R.string.position_open), res(R.string.position_close))
    val shown = order.map { names[(start + it) % 3] }
    choice(
        "spacing:${shown.joinToString("")}:${key.tonic}",
        prompt = res(R.string.ask_spacing, LessonMaker.name(key), raw(chord.symbol), notes(shown)),
        right = labels[if (open) 0 else 1],
        wrong = labels,
        explanation = res(if (open) R.string.explain_open else R.string.explain_close, notes(shown), raw(chord.symbol)),
    )
}

