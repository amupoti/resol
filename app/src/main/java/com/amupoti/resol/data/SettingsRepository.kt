package com.amupoti.resol.data

import android.content.Context
import com.amupoti.resol.learning.PracticeMode
import com.amupoti.resol.model.AppLanguage
import com.amupoti.resol.model.ChordDisplay
import com.amupoti.resol.model.NoteNaming
import com.amupoti.resol.model.ThemePreference

class SettingsRepository(context: Context) {
    private val preferences =
        (context.applicationContext ?: context).getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    fun themePreference(): ThemePreference =
        ThemePreference.fromStoredValue(preferences.getString(THEME_PREFERENCE_KEY, null))

    fun saveThemePreference(themePreference: ThemePreference) {
        preferences.edit().putString(THEME_PREFERENCE_KEY, themePreference.name).apply()
    }

    fun language(): AppLanguage =
        AppLanguage.fromStoredValue(preferences.getString(LANGUAGE_KEY, null))

    fun saveLanguage(language: AppLanguage) {
        preferences.edit().putString(LANGUAGE_KEY, language.tag).apply()
    }

    fun practiceMode(): PracticeMode =
        PracticeMode.fromStoredValue(preferences.getString(PRACTICE_MODE_KEY, null))

    fun savePracticeMode(mode: PracticeMode) {
        preferences.edit().putString(PRACTICE_MODE_KEY, mode.name).apply()
    }

    fun noteNaming(): NoteNaming =
        NoteNaming.fromStoredValue(preferences.getString(NOTE_NAMING_KEY, null))

    fun saveNoteNaming(naming: NoteNaming) {
        preferences.edit().putString(NOTE_NAMING_KEY, naming.name).apply()
    }

    fun chordDisplay(): ChordDisplay =
        ChordDisplay.fromStoredValue(preferences.getString(CHORD_DISPLAY_KEY, null))

    fun saveChordDisplay(display: ChordDisplay) {
        preferences.edit().putString(CHORD_DISPLAY_KEY, display.name).apply()
    }

    private companion object {
        const val CHORD_DISPLAY_KEY = "chord_display"
        const val PRACTICE_MODE_KEY = "practice_mode"
        const val NOTE_NAMING_KEY = "note_naming"
        const val LANGUAGE_KEY = "language"
        const val THEME_PREFERENCE_KEY = "theme_preference"
    }
}
