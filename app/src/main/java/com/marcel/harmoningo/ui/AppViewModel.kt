package com.marcel.harmoningo.ui

import androidx.lifecycle.ViewModel
import com.marcel.harmoningo.ReminderScheduler
import com.marcel.harmoningo.data.SettingsRepository
import com.marcel.harmoningo.learning.PracticeMode
import com.marcel.harmoningo.model.AppLanguage
import com.marcel.harmoningo.model.NoteNaming
import com.marcel.harmoningo.model.ReminderSettings
import com.marcel.harmoningo.model.ThemePreference
import java.time.LocalTime

data class AppUiState(
    val reminderSettings: ReminderSettings = ReminderSettings(),
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val language: AppLanguage = AppLanguage.CATALAN,
    val practiceMode: PracticeMode = PracticeMode.SOUND,
    val noteNaming: NoteNaming = NoteNaming.LETTERS,
)

class AppViewModel(
    private val repository: SettingsRepository,
    private val reminderScheduler: ReminderScheduler,
) : ViewModel() {
    private val _uiState = kotlinx.coroutines.flow.MutableStateFlow(
        AppUiState(
            reminderSettings = repository.reminderSettings(),
            themePreference = repository.themePreference(),
            language = repository.language(),
            practiceMode = repository.practiceMode(),
            noteNaming = repository.noteNaming(),
        ),
    )
    val uiState: kotlinx.coroutines.flow.StateFlow<AppUiState> = _uiState

    init {
        reminderScheduler.sync(repository.reminderSettings())
    }

    fun setRemindersEnabled(enabled: Boolean) {
        updateReminderSettings(_uiState.value.reminderSettings.copy(enabled = enabled))
    }

    fun setReminderTime(index: Int, time: LocalTime) {
        val current = _uiState.value.reminderSettings
        updateReminderSettings(
            if (index == 0) {
                current.copy(firstTime = time)
            } else {
                current.copy(secondTime = time)
            },
        )
    }

    fun setThemePreference(themePreference: ThemePreference) {
        repository.saveThemePreference(themePreference)
        _uiState.value = _uiState.value.copy(themePreference = themePreference)
    }

    fun setPracticeMode(mode: PracticeMode) {
        repository.savePracticeMode(mode)
        _uiState.value = _uiState.value.copy(practiceMode = mode)
    }

    fun setNoteNaming(naming: NoteNaming) {
        repository.saveNoteNaming(naming)
        _uiState.value = _uiState.value.copy(noteNaming = naming)
    }

    fun setLanguage(language: AppLanguage) {
        repository.saveLanguage(language)
        _uiState.value = _uiState.value.copy(language = language)
    }

    private fun updateReminderSettings(settings: ReminderSettings) {
        repository.saveReminderSettings(settings)
        reminderScheduler.sync(settings)
        _uiState.value = _uiState.value.copy(reminderSettings = settings)
    }
}
