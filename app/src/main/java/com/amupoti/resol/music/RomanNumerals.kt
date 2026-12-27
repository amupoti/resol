package com.amupoti.resol.music

/**
 * Reads a chord from its numeral, so that one pattern serves every key. Besides the
 * diatonic numerals it knows borrowed ones (bVI, iv), applied ones (V7/ii), inversions
 * (V6, I64), subV7, the augmented sixths (+6 is
 * the German one, +6it and +6fr the others), a chord shared by two keys (vi=ii, read in the first one) and
 * a pedal (V7^1: the bass holds degree 1). Upper case is major and lower case minor.
 */
object RomanNumerals {
    private val NAMES = listOf("I", "II", "III", "IV", "V", "VI", "VII")
    private val SIXTHS = mapOf(
        "+6" to ChordQuality.AUGMENTED_SIXTH,
        "+6it" to ChordQuality.ITALIAN_SIXTH,
        "+6fr" to ChordQuality.FRENCH_SIXTH,
    )
    private val FORMAT = Regex("([b#]?)([IV]+|[iv]+)(.*)")

    fun chords(key: TonalContext, pattern: String): List<Chord> = split(pattern).map { chord(key, it) }

    fun split(pattern: String): List<String> = pattern.split(" ")

    /** As written on screen: the pedal is already visible in the symbol of the chord. */
    fun shown(numeral: String): String = numeral.substringBefore('^').replace("=", " = ")

    fun chord(key: TonalContext, numeral: String): Chord {
        if ('^' in numeral) {
            val degree = numeral.substringAfter('^').toInt()
            return chord(key, numeral.substringBefore('^')).copy(bass = key.scale[degree - 1])
        }
        if ('=' in numeral) return chord(key, numeral.substringBefore('='))
        if ('/' in numeral) {
            val target = chord(key, numeral.substringAfter('/')).root
            return chord(TonalContext(target), numeral.substringBefore('/'))
        }
        if (numeral == "subV7") return Chord(above(key, 2, 1), ChordQuality.DOMINANT_SEVENTH)
        SIXTHS[numeral]?.let { return Chord(above(key, 6, 8), it) }

        val (accidental, name, suffix) = checkNotNull(FORMAT.matchEntire(numeral)) { numeral }.destructured
        val number = NAMES.indexOf(name.uppercase()) + 1
        require(number > 0) { "Unknown numeral $numeral" }
        val major = name[0].isUpperCase()
        val quality = quality(suffix, major)
        val semitones = when {
            accidental == "b" -> Interval.MAJOR_SCALE[number - 1] - 1
            accidental == "#" -> Interval.MAJOR_SCALE[number - 1] + 1
            // In minor the diminished chord of degree 7 stands on the raised leading tone.
            key.minor && !(number == 7 && suffix.startsWith("°")) -> TonalContext.MINOR_SCALE[number - 1]
            else -> Interval.MAJOR_SCALE[number - 1]
        }
        val chord = Chord(above(key, number, semitones), quality)
        return when (suffix) {
            "6" -> chord.copy(bass = ChordBuilder.build(chord)[1].note.name)
            "64" -> chord.copy(bass = ChordBuilder.build(chord)[2].note.name)
            else -> chord
        }
    }

    private fun above(key: TonalContext, number: Int, semitones: Int): NoteName =
        Note(key.tonic, 4).up(Interval(number, semitones)).name

    private fun quality(suffix: String, major: Boolean): ChordQuality = when (suffix) {
        "", "6", "64" -> if (major) ChordQuality.MAJOR else ChordQuality.MINOR
        "7" -> if (major) ChordQuality.DOMINANT_SEVENTH else ChordQuality.MINOR_SEVENTH
        "maj7" -> ChordQuality.MAJOR_SEVENTH
        "9" -> if (major) ChordQuality.DOMINANT_NINTH else ChordQuality.MINOR_NINTH
        "maj9" -> ChordQuality.MAJOR_NINTH
        "13" -> ChordQuality.DOMINANT_THIRTEENTH
        "7b9" -> ChordQuality.DOMINANT_FLAT_NINTH
        "7alt" -> ChordQuality.ALTERED_DOMINANT
        "°" -> ChordQuality.DIMINISHED
        "°7" -> ChordQuality.DIMINISHED_SEVENTH
        "ø7" -> ChordQuality.HALF_DIMINISHED
        else -> error("Unknown suffix $suffix")
    }
}
