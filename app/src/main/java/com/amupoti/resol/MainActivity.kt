package com.amupoti.resol

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.amupoti.resol.data.LearningProgressRepository
import com.amupoti.resol.data.SettingsRepository
import com.amupoti.resol.learning.PracticeMode
import com.amupoti.resol.model.AppLanguage
import com.amupoti.resol.model.ChordDisplay
import com.amupoti.resol.model.NoteNaming
import com.amupoti.resol.model.ThemePreference
import com.amupoti.resol.ui.AppLanguageController
import com.amupoti.resol.ui.AppTheme
import com.amupoti.resol.ui.AppUiState
import com.amupoti.resol.ui.AppViewModel
import com.amupoti.resol.ui.AppViewModelFactory
import com.amupoti.resol.ui.DictationScreen
import com.amupoti.resol.ui.DictationViewModel
import com.amupoti.resol.ui.LearningHomeScreen
import com.amupoti.resol.ui.LessonScreen
import com.amupoti.resol.ui.LessonViewModel
import com.amupoti.resol.ui.LocalNoteNaming
import com.amupoti.resol.ui.SpeedRoundScreen
import com.amupoti.resol.ui.SpeedRoundViewModel
import com.amupoti.resol.ui.components.LocalChordDisplay

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels {
        AppViewModelFactory(SettingsRepository(applicationContext))
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguageController.wrap(newBase))
    }

    private val lessonViewModel: LessonViewModel by viewModels {
        viewModelFactory { initializer { LessonViewModel(soundPlayer, progressRepository) } }
    }
    private val roundViewModel: SpeedRoundViewModel by viewModels {
        viewModelFactory { initializer { SpeedRoundViewModel(progressRepository) } }
    }
    private val dictationViewModel: DictationViewModel by viewModels {
        viewModelFactory { initializer { DictationViewModel(soundPlayer, progressRepository) } }
    }
    private val progressRepository get() =
        (application as ReSolApplication).progressRepository
    private val soundPlayer get() = (application as ReSolApplication).soundPlayer

    override fun onStop() {
        soundPlayer.stop()
        super.onStop()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            AppTheme(themePreference = state.themePreference) {
                CompositionLocalProvider(
                    LocalNoteNaming provides state.noteNaming,
                    LocalChordDisplay provides state.chordDisplay,
                ) {
                    ReSolApp(
                        state = state,
                        onNoteNamingChange = viewModel::setNoteNaming,
                        onChordDisplayChange = viewModel::setChordDisplay,
                        onLanguageChange = { language ->
                            if (language != state.language) {
                                viewModel.setLanguage(language)
                                recreate()
                            }
                        },
                        onPracticeModeChange = viewModel::setPracticeMode,
                        lessonViewModel = lessonViewModel,
                        roundViewModel = roundViewModel,
                        dictationViewModel = dictationViewModel,
                        progress = progressRepository,
                        onThemePreferenceChange = viewModel::setThemePreference,
                    )
                }
            }
        }
    }
}

@Composable
private fun ReSolApp(
    state: AppUiState,
    onNoteNamingChange: (NoteNaming) -> Unit,
    onChordDisplayChange: (ChordDisplay) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onPracticeModeChange: (PracticeMode) -> Unit,
    lessonViewModel: LessonViewModel,
    roundViewModel: SpeedRoundViewModel,
    dictationViewModel: DictationViewModel,
    progress: LearningProgressRepository,
    onThemePreferenceChange: (ThemePreference) -> Unit,
) {
    var inSettings by rememberSaveable { mutableStateOf(false) }
    val lesson by lessonViewModel.state.collectAsStateWithLifecycle()
    val round by roundViewModel.state.collectAsStateWithLifecycle()
    val dictation by dictationViewModel.state.collectAsStateWithLifecycle()
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        val open = lesson
        val openRound = round
        val openDictation = dictation
        when {
            open != null -> {
                BackHandler { lessonViewModel.close() }
                LessonScreen(open, lessonViewModel, onExit = lessonViewModel::close)
            }
            openRound != null -> {
                BackHandler { roundViewModel.close() }
                SpeedRoundScreen(openRound, roundViewModel)
            }
            openDictation != null -> {
                BackHandler { dictationViewModel.close() }
                DictationScreen(openDictation, dictationViewModel)
            }
            inSettings -> {
                BackHandler { inSettings = false }
                SettingsScreen(
                    themePreference = state.themePreference,
                    onThemePreferenceChange = onThemePreferenceChange,
                    language = state.language,
                    onLanguageChange = onLanguageChange,
                    noteNaming = state.noteNaming,
                    onNoteNamingChange = onNoteNamingChange,
                    chordDisplay = state.chordDisplay,
                    onChordDisplayChange = onChordDisplayChange,
                    progress = progress,
                    onBack = { inSettings = false },
                )
            }
            else -> LearningHomeScreen(
                repository = progress,
                mode = state.practiceMode,
                onModeChange = onPracticeModeChange,
                onOpenLesson = { id, kind -> lessonViewModel.open(id, state.practiceMode, kind) },
                onOpenReview = { lessonViewModel.openReview(state.practiceMode) },
                onOpenSettings = { inSettings = true },
                onOpenRound = roundViewModel::open,
                onOpenDictation = dictationViewModel::open,
            )
        }
    }
}
