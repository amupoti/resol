package com.marcel.harmoningo.ui.components

/** Pure geometry of the keyboard: which keys to draw and in which order. */
object PianoLayout {
    private val WHITE = setOf(0, 2, 4, 5, 7, 9, 11)

    fun isWhite(midi: Int): Boolean = midi.mod(12) in WHITE

    fun whiteKeys(range: IntRange): List<Int> = range.filter(::isWhite)

    /** Number of white keys to the left of [midi]; a black key sits on that boundary. */
    fun whitesBefore(midi: Int, range: IntRange): Int = (range.first until midi).count(::isWhite)

    /** Smallest C/F to B/E range containing every note, so that no key is cut. */
    fun rangeFor(midis: Collection<Int>): IntRange {
        var low = midis.min()
        while (low.mod(12) != 0 && low.mod(12) != 5) low--
        var high = midis.max()
        while (high.mod(12) != 11 && high.mod(12) != 4) high++
        if (high - low < 11) high = low + 11
        return low..high
    }

    /** Neutral name used when the chord does not tell which spelling applies. */
    fun neutralName(midi: Int): String = NAMES[midi.mod(12)]

    private val NAMES =
        listOf("C", "C#/Db", "D", "D#/Eb", "E", "F", "F#/Gb", "G", "G#/Ab", "A", "A#/Bb", "B")
}
