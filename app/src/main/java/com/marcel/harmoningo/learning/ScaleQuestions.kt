package com.marcel.harmoningo.learning

import com.marcel.harmoningo.R
import com.marcel.harmoningo.audio.SoundStep
import com.marcel.harmoningo.music.Interval
import com.marcel.harmoningo.music.Note
import com.marcel.harmoningo.music.NoteName
import com.marcel.harmoningo.music.Scale
import com.marcel.harmoningo.music.TonalContext

/** Questions about whole scales: the three forms of minor and the modes. */
private val Scale.label: Label
    get() = res(
        when (this) {
            Scale.MAJOR -> R.string.scale_major
            Scale.NATURAL_MINOR -> R.string.scale_natural_minor
            Scale.HARMONIC_MINOR -> R.string.scale_harmonic_minor
            Scale.MELODIC_MINOR -> R.string.scale_melodic_minor
            Scale.DORIAN -> R.string.scale_dorian
            Scale.PHRYGIAN -> R.string.scale_phrygian
            Scale.LYDIAN -> R.string.scale_lydian
            Scale.MIXOLYDIAN -> R.string.scale_mixolydian
        },
    )

/** Tonics that need few accidentals in each scale. */
private fun tonics(scale: Scale): List<NoteName> = when (scale) {
    Scale.LYDIAN -> listOf("F", "C", "G", "D", "Bb")
    Scale.PHRYGIAN -> listOf("E", "A", "B", "D", "F#")
    Scale.MIXOLYDIAN, Scale.MAJOR -> listOf("G", "D", "C", "A", "F")
    else -> listOf("D", "A", "E", "G", "B", "C")
}.map(NoteName::parse)

private fun notes(scale: Scale, tonic: NoteName): Label = raw(scale.names(tonic).joinToString(" "))

private fun explain(scale: Scale, tonic: NoteName): Label =
    res(R.string.explain_scale, raw("$tonic"), scale.label, notes(scale, tonic))

/** The sixth or the seventh degree, which is what changes from one form to another. */
fun LessonMaker.minorNote(keys: List<TonalContext>, forms: List<Scale>) = ask {
    val key = key(keys)
    val form = forms.random(random)
    val degree = listOf(6, 7).random(random)
    val names = form.names(key.tonic)
    val right = names[degree - 1]
    val versions = Scale.entries.filter { it.label in MINOR_FORMS }.map { it.names(key.tonic)[degree - 1] }
    choice(
        "minornote:$form:$degree:${key.tonic}",
        prompt = res(R.string.ask_minor_note, LessonMaker.name(key), form.label, raw("$degree")),
        right = raw("$right"),
        wrong = (versions + names[if (degree == 6) 6 else 5] + names[4] + names[3]).map { raw("$it") },
        explanation = explain(form, key.tonic),
    )
}

private val MINOR_FORMS = listOf(Scale.NATURAL_MINOR, Scale.HARMONIC_MINOR, Scale.MELODIC_MINOR).map { it.label }

/** Which scale has these notes? */
fun LessonMaker.scaleName(scales: List<Scale>) = ask {
    val scale = scales.random(random)
    val tonic = tonics(scale).random(random)
    choice(
        "scalename:$scale:$tonic",
        prompt = res(R.string.ask_scale_name, raw("$tonic"), notes(scale, tonic)),
        right = scale.label,
        wrong = scales.shuffled(random).map { it.label },
        explanation = explain(scale, tonic),
    )
}

/** The note that tells a mode from the major or minor scale on the same tonic. */
fun LessonMaker.modeColour(modes: List<Scale>) = ask {
    val mode = modes.random(random)
    val tonic = tonics(mode).random(random)
    val names = mode.names(tonic)
    val right = names[mode.degree - 1]
    val plain = reference(mode)
    choice(
        "colour:$mode:$tonic",
        prompt = res(R.string.ask_mode_colour, raw("$tonic"), mode.label, plain.label),
        right = raw("$right"),
        wrong = listOf(raw("${plain.names(tonic)[mode.degree - 1]}")) +
            (names - right).shuffled(random).map { raw("$it") },
        explanation = explain(mode, tonic),
    )
}

/** The major key that has the same notes with another resting place. */
fun LessonMaker.modeParent(modes: List<Scale>) = ask {
    val mode = modes.random(random)
    val tonic = tonics(mode).random(random)
    val names = mode.names(tonic)
    val parent = names.map { TonalContext(it) }.first { it.scale.toSet() == names.toSet() }
    choice(
        "parent:$mode:$tonic",
        prompt = res(R.string.ask_mode_parent, raw("$tonic"), mode.label),
        right = LessonMaker.name(parent),
        wrong = listOf(TonalContext(tonic), TonalContext(parent.scale[4]), TonalContext(parent.scale[3]))
            .map(LessonMaker::name),
        explanation = explain(mode, tonic),
    )
}

private fun reference(mode: Scale) =
    if (mode.semitones[2] == 4) Scale.MAJOR else Scale.NATURAL_MINOR

/** The scale goes up over its tonic, so that the resting place is never in doubt. */
fun LessonMaker.earScale(scales: List<Scale>) = ask {
    val scale = scales.random(random)
    val tonic = Note(tonics(scale).random(random), 3)
    val upper = scale.notes(tonic.shiftOctave(1)) + tonic.shiftOctave(2)
    val open = SoundStep(listOf(tonic, tonic.up(Interval(5, 7))), 1200)
    choice(
        "earscale:$scale:${tonic.name}",
        prompt = res(R.string.ask_ear_scale, raw("${tonic.name}")),
        right = scale.label,
        wrong = scales.map { it.label },
        explanation = explain(scale, tonic.name),
        sound = listOf(open) + upper.map { SoundStep(listOf(tonic, it), 480) } + open,
        hint = res(R.string.hint_ear_scale),
    )
}
