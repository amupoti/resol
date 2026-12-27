package com.marcel.harmoningo.model

/** Catalan is the default whatever the device language is. */
enum class AppLanguage(val tag: String) {
    CATALAN("ca"),
    SPANISH("es"),
    ENGLISH("en"),
    ;

    companion object {
        fun fromStoredValue(value: String?): AppLanguage =
            entries.find { it.tag == value } ?: CATALAN
    }
}
