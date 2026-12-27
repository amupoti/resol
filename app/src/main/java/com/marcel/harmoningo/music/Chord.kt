package com.marcel.harmoningo.music

/** The single definition used for symbols, answers, drawing and sound. */
enum class ChordQuality(val suffix: String, vararg val intervals: Interval) {
    MAJOR("", Interval(1, 0), Interval(3, 4), Interval(5, 7)),
    MINOR("m", Interval(1, 0), Interval(3, 3), Interval(5, 7)),
    DOMINANT_SEVENTH("7", Interval(1, 0), Interval(3, 4), Interval(5, 7), Interval(7, 10)),
    MAJOR_SEVENTH("maj7", Interval(1, 0), Interval(3, 4), Interval(5, 7), Interval(7, 11)),
    ;

    val formula: String get() = intervals.joinToString(" – ") { it.label }
}

data class Chord(val root: NoteName, val quality: ChordQuality) {
    val symbol: String get() = "$root${quality.suffix}"
}

/** A sounding note together with its role in the chord. */
data class ChordTone(val note: Note, val interval: Interval)
