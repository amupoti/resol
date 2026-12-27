package com.amupoti.resol.music

/** The single definition used for symbols, answers, drawing and sound. */
enum class ChordQuality(val suffix: String, vararg val intervals: Interval) {
    MAJOR("", Interval(1, 0), Interval(3, 4), Interval(5, 7)),
    MINOR("m", Interval(1, 0), Interval(3, 3), Interval(5, 7)),
    DOMINANT_SEVENTH("7", Interval(1, 0), Interval(3, 4), Interval(5, 7), Interval(7, 10)),
    MAJOR_SEVENTH("maj7", Interval(1, 0), Interval(3, 4), Interval(5, 7), Interval(7, 11)),
    MINOR_SEVENTH("m7", Interval(1, 0), Interval(3, 3), Interval(5, 7), Interval(7, 10)),
    DIMINISHED("dim", Interval(1, 0), Interval(3, 3), Interval(5, 6)),
    AUGMENTED("aug", Interval(1, 0), Interval(3, 4), Interval(5, 8)),
    HALF_DIMINISHED("m7b5", Interval(1, 0), Interval(3, 3), Interval(5, 6), Interval(7, 10)),
    DIMINISHED_SEVENTH("dim7", Interval(1, 0), Interval(3, 3), Interval(5, 6), Interval(7, 9)),
    SUSPENDED_SECOND("sus2", Interval(1, 0), Interval(2, 2), Interval(5, 7)),
    SUSPENDED_FOURTH("sus4", Interval(1, 0), Interval(4, 5), Interval(5, 7)),
    ADDED_NINTH("add9", Interval(1, 0), Interval(3, 4), Interval(5, 7), Interval(9, 14)),
    DOMINANT_NINTH("9", Interval(1, 0), Interval(3, 4), Interval(5, 7), Interval(7, 10), Interval(9, 14)),
    MAJOR_NINTH("maj9", Interval(1, 0), Interval(3, 4), Interval(5, 7), Interval(7, 11), Interval(9, 14)),
    MINOR_NINTH("m9", Interval(1, 0), Interval(3, 3), Interval(5, 7), Interval(7, 10), Interval(9, 14)),
    DOMINANT_THIRTEENTH(
        "13",
        Interval(1, 0), Interval(3, 4), Interval(5, 7), Interval(7, 10), Interval(9, 14), Interval(13, 21),
    ),
    DOMINANT_FLAT_NINTH(
        "7b9", Interval(1, 0), Interval(3, 4), Interval(5, 7), Interval(7, 10), Interval(9, 13),
    ),

    /** The keys of a dominant seventh, but the top note is written as a sixth and rises. */
    AUGMENTED_SIXTH("(#6)", Interval(1, 0), Interval(3, 4), Interval(5, 7), Interval(6, 10)),
    ITALIAN_SIXTH("(#6no5)", Interval(1, 0), Interval(3, 4), Interval(6, 10)),
    FRENCH_SIXTH("(#4#6)", Interval(1, 0), Interval(3, 4), Interval(4, 6), Interval(6, 10)),

    /** One usual way to play it: b9, #11 and the plain fifth are left out. */
    ALTERED_DOMINANT("7alt", Interval(1, 0), Interval(3, 4), Interval(7, 10), Interval(9, 15), Interval(13, 20)),
    ;

    val formula: String get() = intervals.joinToString(" – ") { it.label }
}

/** [bass] is the lowest note when it is not the root, as in C/E. */
data class Chord(val root: NoteName, val quality: ChordQuality, val bass: NoteName? = null) {
    val symbol: String get() = "$root${quality.suffix}" + if (bass != null) "/$bass" else ""
}

/** A sounding note together with its role in the chord. */
data class ChordTone(val note: Note, val interval: Interval)
