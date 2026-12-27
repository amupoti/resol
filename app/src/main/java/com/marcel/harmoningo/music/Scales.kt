package com.marcel.harmoningo.music

/** Seven-note scales as semitones above the tonic, one for each degree. */
enum class Scale(val semitones: List<Int>, /** The degree that gives it its colour. */ val degree: Int) {
    MAJOR(Interval.MAJOR_SCALE, 7),
    NATURAL_MINOR(TonalContext.MINOR_SCALE, 6),
    HARMONIC_MINOR(listOf(0, 2, 3, 5, 7, 8, 11), 7),

    /** As it goes up. Going down, the classical one is the natural minor. */
    MELODIC_MINOR(listOf(0, 2, 3, 5, 7, 9, 11), 6),
    DORIAN(listOf(0, 2, 3, 5, 7, 9, 10), 6),
    PHRYGIAN(listOf(0, 1, 3, 5, 7, 8, 10), 2),
    LYDIAN(listOf(0, 2, 4, 6, 7, 9, 11), 4),
    MIXOLYDIAN(listOf(0, 2, 4, 5, 7, 9, 10), 7),
    ;

    fun notes(tonic: Note): List<Note> =
        semitones.mapIndexed { index, semitones -> tonic.up(Interval(index + 1, semitones)) }

    fun names(tonic: NoteName): List<NoteName> = notes(Note(tonic, 4)).map { it.name }
}
