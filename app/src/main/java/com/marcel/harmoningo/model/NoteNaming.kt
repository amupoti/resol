package com.marcel.harmoningo.model

/**
 * How notes are written on screen. The rest of the code, and what is stored, always
 * uses letters.
 */
enum class NoteNaming {
    LETTERS,
    SOLFEGE,
    ;

    /** For texts made only of notes, chord symbols, numerals or formulas: "Bb C7/E" → "Sib Do7/Mi". */
    fun write(music: String): String = when (this) {
        LETTERS -> music
        SOLFEGE -> NOTE.replace(music) { SYLLABLES.getValue(it.value.single()) }
    }

    /** For prose, where the music is marked: "The root of {C7}". */
    fun fill(text: String): String = MARKED.replace(text) { write(it.groupValues[1]) }

    companion object {
        /** Note letters open a symbol; upper-case letters elsewhere are never notes. */
        private val NOTE = Regex("(?<![A-Za-z])[A-G]")
        private val MARKED = Regex("\\{([^}]*)\\}")
        private val SYLLABLES = mapOf(
            'C' to "Do", 'D' to "Re", 'E' to "Mi", 'F' to "Fa", 'G' to "Sol", 'A' to "La", 'B' to "Si",
        )

        fun fromStoredValue(value: String?): NoteNaming =
            entries.find { it.name == value } ?: LETTERS
    }
}
