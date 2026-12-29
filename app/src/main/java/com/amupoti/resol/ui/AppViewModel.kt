package com.amupoti.resol.ui

import androidx.lifecycle.ViewModel
import com.amupoti.resol.data.SettingsRepository
import com.amupoti.resol.learning.PracticeMode
import com.amupoti.resol.model.AppLanguage
import com.amupoti.resol.model.ChordDisplay
import com.amupoti.resol.model.NoteNaming
import com.amupoti.resol.model.ThemePreference

data class AppUiState(
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val language: AppLanguage = AppLanguage.CATALAN,
    val practiceMode: PracticeMode = PracticeMode.SOUND,
    val noteNaming: NoteNaming = NoteNaming.LETTERS,
    val chordDisplay: ChordDisplay = ChordDisplay.BOTH,
)

class AppViewModel(private val repository: SettingsRepository) : ViewModel() {
    private val _uiState = kotlinx.coroutines.flow.MutableStateFlow(
        AppUiState(
            themePreference = repository.themePreference(),
            language = repository.language(),
            practiceMode = repository.practiceMode(),
            noteNaming = repository.noteNaming(),
            chordDisplay = repository.chordDisplay(),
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

    fun setChordDisplay(display: ChordDisplay) {
        repository.saveChordDisplay(display)
        _uiState.value = _uiState.value.copy(chordDisplay = display)
    }

    fun setLanguage(language: AppLanguage) {
        repository.saveLanguage(language)
        _uiState.value = _uiState.value.copy(language = language)
    }
}
