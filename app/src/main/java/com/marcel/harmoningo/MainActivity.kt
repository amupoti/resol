package com.marcel.harmoningo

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
import com.marcel.harmoningo.data.LearningProgressRepository
import com.marcel.harmoningo.data.SettingsRepository
import com.marcel.harmoningo.learning.PracticeMode
import com.marcel.harmoningo.model.AppLanguage
import com.marcel.harmoningo.model.NoteNaming
import com.marcel.harmoningo.model.ThemePreference
import com.marcel.harmoningo.ui.AppLanguageController
import com.marcel.harmoningo.ui.AppTheme
import com.marcel.harmoningo.ui.AppUiState
import com.marcel.harmoningo.ui.AppViewModel
import com.marcel.harmoningo.ui.AppViewModelFactory
import com.marcel.harmoningo.ui.LearningHomeScreen
import com.marcel.harmoningo.ui.LessonScreen
import com.marcel.harmoningo.ui.LessonViewModel
import com.marcel.harmoningo.ui.LocalNoteNaming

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
    private val progressRepository get() =
        (application as HarmoningoApplication).progressRepository
    private val soundPlayer get() = (application as HarmoningoApplication).soundPlayer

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
                CompositionLocalProvider(LocalNoteNaming provides state.noteNaming) {
                    HarmoningoApp(
                        state = state,
                        onNoteNamingChange = viewModel::setNoteNaming,
                        onLanguageChange = { language ->
                            if (language != state.language) {
                                viewModel.setLanguage(language)
                                recreate()
                            }
                        },
                        onPracticeModeChange = viewModel::setPracticeMode,
                        lessonViewModel = lessonViewModel,
                        progress = progressRepository,
                        onThemePreferenceChange = viewModel::setThemePreference,
                    )
                }
            }
        }
    }
}

@Composable
private fun HarmoningoApp(
    state: AppUiState,
    onNoteNamingChange: (NoteNaming) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onPracticeModeChange: (PracticeMode) -> Unit,
    lessonViewModel: LessonViewModel,
    progress: LearningProgressRepository,
    onThemePreferenceChange: (ThemePreference) -> Unit,
) {
    var inSettings by rememberSaveable { mutableStateOf(false) }
    val lesson by lessonViewModel.state.collectAsStateWithLifecycle()
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        val open = lesson
        when {
            open != null -> {
                BackHandler { lessonViewModel.close() }
                LessonScreen(open, lessonViewModel, onExit = lessonViewModel::close)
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
            )
        }
    }
}
