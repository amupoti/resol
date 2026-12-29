package com.amupoti.resol.model

/** What the explanations draw for each chord. Exercises and progressions always use the keyboard. */
enum class ChordDisplay {
    BOTH,
    KEYBOARD,
    STAFF,
    ;

    val showsStaff: Boolean get() = this != KEYBOARD
    val showsKeyboard: Boolean get() = this != STAFF

    companion object {
        fun fromStoredValue(value: String?): ChordDisplay =
            entries.find { it.name == value } ?: BOTH
    }
}
