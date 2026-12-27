package com.marcel.harmoningo

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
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
import com.marcel.harmoningo.ui.AppUiState
import com.marcel.harmoningo.ui.AppViewModel
import com.marcel.harmoningo.ui.AppViewModelFactory
import com.marcel.harmoningo.ui.LearningHomeScreen
import com.marcel.harmoningo.ui.LessonScreen
import com.marcel.harmoningo.ui.LessonViewModel
import com.marcel.harmoningo.ui.LocalNoteNaming
import java.time.LocalTime

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels {
        AppViewModelFactory(
            repository = SettingsRepository(applicationContext),
            reminderScheduler = ReminderScheduler(applicationContext),
        )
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
                val notificationPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission(),
                ) { granted ->
                    if (granted) {
                        viewModel.setRemindersEnabled(true)
                    }
                }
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
                        onRemindersEnabledChange = { enabled ->
                            if (
                                !enabled ||
                                android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU ||
                                ContextCompat.checkSelfPermission(
                                    this,
                                    Manifest.permission.POST_NOTIFICATIONS,
                                ) == PackageManager.PERMISSION_GRANTED
                            ) {
                                viewModel.setRemindersEnabled(enabled)
                            } else {
                                notificationPermissionLauncher.launch(
                                    Manifest.permission.POST_NOTIFICATIONS,
                                )
                            }
                        },
                        onReminderTimeChange = viewModel::setReminderTime,
                        onThemePreferenceChange = viewModel::setThemePreference,
                    )
                }
            }
        }
    }
}

@Composable
internal fun AppTheme(
    themePreference: ThemePreference,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themePreference) {
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = Color(0xFF81D5C7),
            onPrimary = Color(0xFF003730),
            primaryContainer = Color(0xFF005047),
            onPrimaryContainer = Color(0xFF9EF2E2),
            secondary = Color(0xFFB1CCC5),
            secondaryContainer = Color(0xFF334B46),
            onSecondaryContainer = Color(0xFFCDE8E1),
            background = Color(0xFF0E1513),
            surface = Color(0xFF0E1513),
            surfaceVariant = Color(0xFF3F4946),
            outline = Color(0xFF89938F),
            surfaceContainerLow = Color(0xFF17201D),
            surfaceContainer = Color(0xFF1B2522),
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF006B5F),
            onPrimary = Color.White,
            primaryContainer = Color(0xFF9EF2E2),
            onPrimaryContainer = Color(0xFF00201C),
            secondary = Color(0xFF4A635E),
            secondaryContainer = Color(0xFFCDE8E1),
            onSecondaryContainer = Color(0xFF06201B),
            background = Color(0xFFF5FBF8),
            surface = Color(0xFFF5FBF8),
            surfaceVariant = Color(0xFFDAE5E1),
            outline = Color(0xFF6F7976),
            surfaceContainerLow = Color(0xFFE9F3EF),
            surfaceContainer = Color(0xFFE3EEEA),
        )
    }
    val systemBarColor = Color.Transparent.toArgb()
    val activity = LocalActivity.current as? ComponentActivity
    SideEffect {
        activity?.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                lightScrim = systemBarColor,
                darkScrim = systemBarColor,
                detectDarkMode = { darkTheme },
            ),
            navigationBarStyle = SystemBarStyle.auto(
                lightScrim = systemBarColor,
                darkScrim = systemBarColor,
                detectDarkMode = { darkTheme },
            ),
        )
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(
            headlineLarge = Typography().headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp,
            ),
            headlineMedium = Typography().headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp,
            ),
            titleLarge = Typography().titleLarge.copy(fontWeight = FontWeight.SemiBold),
            titleMedium = Typography().titleMedium.copy(fontWeight = FontWeight.SemiBold),
        ),
        shapes = Shapes(
            extraSmall = RoundedCornerShape(8.dp),
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(18.dp),
            large = RoundedCornerShape(24.dp),
            extraLarge = RoundedCornerShape(32.dp),
        ),
        content = content,
    )
}

private enum class Tab { LEARN, SETTINGS }

@Composable
private fun HarmoningoApp(
    state: AppUiState,
    onNoteNamingChange: (NoteNaming) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onPracticeModeChange: (PracticeMode) -> Unit,
    lessonViewModel: LessonViewModel,
    progress: LearningProgressRepository,
    onRemindersEnabledChange: (Boolean) -> Unit,
    onReminderTimeChange: (Int, LocalTime) -> Unit,
    onThemePreferenceChange: (ThemePreference) -> Unit,
) {
    var tab by rememberSaveable { mutableStateOf(Tab.LEARN) }
    BackHandler(enabled = tab != Tab.LEARN) { tab = Tab.LEARN }
    val lesson by lessonViewModel.state.collectAsStateWithLifecycle()
    lesson?.let { ui ->
        BackHandler { lessonViewModel.close() }
        Surface(color = MaterialTheme.colorScheme.background) {
            LessonScreen(ui, lessonViewModel, onExit = lessonViewModel::close)
        }
        return
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
            ) {
                NavigationBarItem(
                    selected = tab == Tab.LEARN,
                    onClick = { tab = Tab.LEARN },
                    icon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                    label = { Text(stringResource(R.string.navigation_learn)) },
                )
                NavigationBarItem(
                    selected = tab == Tab.SETTINGS,
                    onClick = { tab = Tab.SETTINGS },
                    icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                    label = { Text(stringResource(R.string.navigation_settings)) },
                )
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                Tab.LEARN -> LearningHomeScreen(
                    repository = progress,
                    mode = state.practiceMode,
                    onModeChange = onPracticeModeChange,
                    onOpenLesson = { id, kind -> lessonViewModel.open(id, state.practiceMode, kind) },
                    onOpenReview = { lessonViewModel.openReview(state.practiceMode) },
                )
                Tab.SETTINGS -> SettingsScreen(
                    settings = state.reminderSettings,
                    themePreference = state.themePreference,
                    language = state.language,
                    onLanguageChange = onLanguageChange,
                    noteNaming = state.noteNaming,
                    onNoteNamingChange = onNoteNamingChange,
                    onEnabledChange = onRemindersEnabledChange,
                    onTimeChange = onReminderTimeChange,
                    onThemePreferenceChange = onThemePreferenceChange,
                )
            }
        }
    }
}
