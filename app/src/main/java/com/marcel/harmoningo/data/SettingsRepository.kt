package com.marcel.harmoningo.data

import android.content.Context
import com.marcel.harmoningo.learning.PracticeMode
import com.marcel.harmoningo.model.AppLanguage
import com.marcel.harmoningo.model.NoteNaming
import com.marcel.harmoningo.model.ReminderSettings
import com.marcel.harmoningo.model.ThemePreference
import java.time.LocalTime

class SettingsRepository(context: Context) {
    private val preferences =
        (context.applicationContext ?: context).getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    fun reminderSettings(): ReminderSettings = ReminderSettings(
        enabled = preferences.getBoolean(REMINDERS_ENABLED_KEY, false),
        firstTime = storedTime(FIRST_REMINDER_TIME_KEY, ReminderSettings().firstTime),
        secondTime = storedTime(SECOND_REMINDER_TIME_KEY, ReminderSettings().secondTime),
    )

    fun saveReminderSettings(settings: ReminderSettings) {
        preferences.edit()
            .putBoolean(REMINDERS_ENABLED_KEY, settings.enabled)
            .putString(FIRST_REMINDER_TIME_KEY, settings.firstTime.toString())
            .putString(SECOND_REMINDER_TIME_KEY, settings.secondTime.toString())
            .apply()
    }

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

    private fun storedTime(key: String, default: LocalTime): LocalTime =
        preferences.getString(key, null)
            ?.let { value -> runCatching { LocalTime.parse(value) }.getOrNull() }
            ?: default

    private companion object {
        const val REMINDERS_ENABLED_KEY = "reminders_enabled"
        const val FIRST_REMINDER_TIME_KEY = "first_reminder_time"
        const val SECOND_REMINDER_TIME_KEY = "second_reminder_time"
        const val PRACTICE_MODE_KEY = "practice_mode"
        const val NOTE_NAMING_KEY = "note_naming"
        const val LANGUAGE_KEY = "language"
        const val THEME_PREFERENCE_KEY = "theme_preference"
    }
}
