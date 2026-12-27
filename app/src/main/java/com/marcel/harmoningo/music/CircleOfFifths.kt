package com.marcel.harmoningo.music

/** The twelve major keys, each a fifth above the previous one. */
object CircleOfFifths {
    val KEYS: List<NoteName> =
        listOf("C", "G", "D", "A", "E", "B", "F#", "Db", "Ab", "Eb", "Bb", "F").map(NoteName::parse)

    /** Where sharps meet flats the same key has two names. */
    val LABELS: List<String> = KEYS.map { if ("$it" == "F#") "F#/Gb" else "$it" }

    /** Clockwise when positive; the circle closes after twelve steps. */
    fun move(position: Int, steps: Int): Int = (position + steps).mod(KEYS.size)

    /** Sharps are positive and flats negative: D is 2 and Eb is -3. */
    fun signature(position: Int): Int = if (position <= 6) position else position - KEYS.size
}
