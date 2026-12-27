package com.marcel.harmoningo.data

import android.content.Context
import com.marcel.harmoningo.learning.PracticeMode
import com.marcel.harmoningo.model.AppLanguage
import com.marcel.harmoningo.model.NoteNaming
import com.marcel.harmoningo.model.ThemePreference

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

    private companion object {
        const val PRACTICE_MODE_KEY = "practice_mode"
        const val NOTE_NAMING_KEY = "note_naming"
        const val LANGUAGE_KEY = "language"
        const val THEME_PREFERENCE_KEY = "theme_preference"
    }
}
