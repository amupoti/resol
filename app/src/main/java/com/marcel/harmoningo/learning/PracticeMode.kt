package com.marcel.harmoningo.learning

/** Where the person is practising. It chooses activities; it never changes results. */
enum class PracticeMode {
    /** In the street: nothing sounds and listening is left pending. */
    SILENT,
    SOUND,

    /** In front of a real piano: adds optional self-assessed practice. */
    PIANO,
    ;

    fun includes(activity: Activity): Boolean = when (activity) {
        is RealPianoPractice -> this == PIANO
        is Exercise -> activity.modality != Modality.EAR || this != SILENT
        is Explanation -> true
    }

    companion object {
        fun fromStoredValue(value: String?): PracticeMode =
            entries.find { it.name == value } ?: SOUND
    }
}
