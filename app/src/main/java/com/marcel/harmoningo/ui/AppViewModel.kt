package com.marcel.harmoningo.ui

import androidx.lifecycle.ViewModel
import com.marcel.harmoningo.data.SettingsRepository
import com.marcel.harmoningo.learning.PracticeMode
import com.marcel.harmoningo.model.AppLanguage
import com.marcel.harmoningo.model.NoteNaming
import com.marcel.harmoningo.model.ThemePreference

data class AppUiState(
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val language: AppLanguage = AppLanguage.CATALAN,
    val practiceMode: PracticeMode = PracticeMode.SOUND,
    val noteNaming: NoteNaming = NoteNaming.LETTERS,
)

class AppViewModel(private val repository: SettingsRepository) : ViewModel() {
    private val _uiState = kotlinx.coroutines.flow.MutableStateFlow(
        AppUiState(
            themePreference = repository.themePreference(),
            language = repository.language(),
            practiceMode = repository.practiceMode(),
            noteNaming = repository.noteNaming(),
        ),
    )
    val uiState: kotlinx.coroutines.flow.StateFlow<AppUiState> = _uiState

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
}
