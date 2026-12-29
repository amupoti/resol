package com.amupoti.resol

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amupoti.resol.data.LearningProgressRepository
import com.amupoti.resol.model.AppLanguage
import com.amupoti.resol.model.ChordDisplay
import com.amupoti.resol.model.NoteNaming
import com.amupoti.resol.model.ThemePreference
import com.amupoti.resol.ui.ProgressTransfer
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    themePreference: ThemePreference,
    onThemePreferenceChange: (ThemePreference) -> Unit,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    noteNaming: NoteNaming,
    onNoteNamingChange: (NoteNaming) -> Unit,
    chordDisplay: ChordDisplay,
    onChordDisplayChange: (ChordDisplay) -> Unit,
    progress: LearningProgressRepository,
    onBack: () -> Unit,
) {
    var showingChangelog by remember { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(bottom = 24.dp),
    ) {
        Row(Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.lesson_back_home))
            }
            Text(
                stringResource(R.string.navigation_settings),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() },
            )
        }
        Section(stringResource(R.string.note_naming)) {
            Choice(NoteNaming.entries, noteNaming, onNoteNamingChange, { "naming_$it" }) {
                it.write("C, D, E")
            }
            Text(
                noteNaming.fill(stringResource(R.string.note_naming_example)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
        Section(stringResource(R.string.chord_display)) {
            Choice(ChordDisplay.entries, chordDisplay, onChordDisplayChange, { "display_$it" }) {
                stringResource(
                    when (it) {
                        ChordDisplay.BOTH -> R.string.chord_display_both
                        ChordDisplay.KEYBOARD -> R.string.chord_display_keyboard
                        ChordDisplay.STAFF -> R.string.chord_display_staff
                    },
                )
            }
            Text(
                stringResource(R.string.chord_display_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
        Section(stringResource(R.string.language)) {
            Choice(AppLanguage.entries, language, onLanguageChange, { "language_$it" }) {
                stringResource(
                    when (it) {
                        AppLanguage.CATALAN -> R.string.language_ca
                        AppLanguage.SPANISH -> R.string.language_es
                        AppLanguage.ENGLISH -> R.string.language_en
                    },
                )
            }
        }
        Section(stringResource(R.string.appearance)) {
            Choice(ThemePreference.entries, themePreference, onThemePreferenceChange, { "theme_$it" }) {
                stringResource(
                    when (it) {
                        ThemePreference.LIGHT -> R.string.theme_light
                        ThemePreference.DARK -> R.string.theme_dark
                        ThemePreference.SYSTEM -> R.string.theme_system
                    },
                )
            }
        }
        Section(stringResource(R.string.progress_transfer)) { ProgressTransfer(progress) }
        if (AppUpdateChecker.isConfigured) {
            Section(stringResource(R.string.app_updates)) { AppUpdate() }
        }
        HorizontalDivider(Modifier.padding(horizontal = 20.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { showingChangelog = true }
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.changelog), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.current_version, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
        }
    }

    if (showingChangelog) {
        ChangelogDialog(onDismiss = { showingChangelog = false })
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    HorizontalDivider(Modifier.padding(horizontal = 20.dp))
    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        content()
    }
}

@Composable
private fun <T> Choice(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    tag: (T) -> String,
    name: @Composable (T) -> String,
) {
    // Enlarged words would be cut in the middle if they shared a row.
    if (LocalDensity.current.fontScale > 1.3f) {
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach {
                ChoiceButton(name(it), it == selected, Modifier.fillMaxWidth().testTag(tag(it))) {
                    onSelect(it)
                }
            }
        }
    } else {
        Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach {
                ChoiceButton(name(it), it == selected, Modifier.weight(1f).testTag(tag(it))) {
                    onSelect(it)
                }
            }
        }
    }
}

@Composable
private fun ChoiceButton(text: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val content = if (selected) colors.onSecondaryContainer else colors.onSurface
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = modifier.heightIn(min = 52.dp).semantics { role = Role.RadioButton },
        shape = MaterialTheme.shapes.medium,
        color = if (selected) colors.secondaryContainer else colors.surfaceContainerLow,
        contentColor = content,
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) content else colors.outline,
        ),
    ) {
        Box(Modifier.padding(horizontal = 4.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
            Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
        }
    }
}

/** Only when a repository with releases has been configured. */
@Composable
private fun AppUpdate() {
    val context = LocalContext.current
    val updateInstaller = remember(context) {
        ApkUpdateInstaller(context.applicationContext)
    }
    val scope = rememberCoroutineScope()
    var updateState by remember { mutableStateOf<UpdateState>(UpdateState.Idle) }
    val installPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        val state = updateState
        if (state is UpdateState.ReadyToInstall && updateInstaller.canInstallPackages()) {
            runCatching { updateInstaller.install(state.apkUri) }
                .onFailure { updateState = UpdateState.DownloadError }
        }
    }

    Column {
        OutlinedButton(
            enabled = updateState !is UpdateState.Checking &&
                updateState !is UpdateState.Downloading,
            onClick = {
                updateState = UpdateState.Checking
                scope.launch {
                    updateState = try {
                        val release = AppUpdateChecker.fetchLatestRelease()
                        if (
                            isNewerVersion(
                                release.versionName,
                                BuildConfig.VERSION_NAME,
                            )
                        ) {
                            UpdateState.Available(release)
                        } else {
                            UpdateState.UpToDate
                        }
                    } catch (_: Exception) {
                        UpdateState.CheckError
                    }
                }
            },
        ) {
            Text(
                if (updateState is UpdateState.Checking) {
                    stringResource(R.string.checking_for_updates)
                } else {
                    stringResource(R.string.check_for_updates)
                },
            )
        }
        when (val state = updateState) {
            is UpdateState.Available -> {
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.update_available, state.release.versionName))
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        updateState = UpdateState.Downloading
                        scope.launch {
                            updateState = try {
                                val apkUri = updateInstaller.download(state.release)
                                val readyState = UpdateState.ReadyToInstall(apkUri)
                                if (updateInstaller.canInstallPackages()) {
                                    updateInstaller.install(apkUri)
                                } else {
                                    installPermissionLauncher.launch(
                                        updateInstaller.installPermissionIntent(),
                                    )
                                }
                                readyState
                            } catch (_: Exception) {
                                UpdateState.DownloadError
                            }
                        }
                    },
                ) {
                    Text(stringResource(R.string.download_and_install_update))
                }
            }

            UpdateState.Downloading -> {
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.downloading_update))
            }

            is UpdateState.ReadyToInstall -> {
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.update_downloaded))
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        if (updateInstaller.canInstallPackages()) {
                            runCatching { updateInstaller.install(state.apkUri) }
                                .onFailure {
                                    updateState = UpdateState.DownloadError
                                }
                        } else {
                            installPermissionLauncher.launch(
                                updateInstaller.installPermissionIntent(),
                            )
                        }
                    },
                ) {
                    Text(stringResource(R.string.install_update))
                }
            }

            UpdateState.UpToDate -> {
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.app_is_up_to_date))
            }

            UpdateState.CheckError -> {
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.update_check_failed))
            }

            UpdateState.DownloadError -> {
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.update_download_failed))
            }

            UpdateState.Checking,
            UpdateState.Idle,
            -> Unit
        }
    }
}

@Composable
private fun ChangelogDialog(
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.changelog)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                changelogEntries.forEach { entry ->
                    ChangelogEntryRow(entry = entry)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close))
            }
        },
    )
}

@Composable
private fun ChangelogEntryRow(
    entry: ChangelogEntry,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = entry.version,
            style = MaterialTheme.typography.titleSmall,
        )
        entry.changes.forEach { change ->
            Text(
                text = stringResource(R.string.changelog_item, stringResource(change)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}

private sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data object CheckError : UpdateState
    data object Downloading : UpdateState
    data object DownloadError : UpdateState
    data class Available(val release: AppRelease) : UpdateState
    data class ReadyToInstall(val apkUri: Uri) : UpdateState
}

private data class ChangelogEntry(
    val version: String,
    val changes: List<Int>,
)

/** Newest first. Every version that is published adds its own. */
private val changelogEntries = listOf(
    ChangelogEntry(
        version = "v1.7.0",
        changes = listOf(R.string.changelog_v170_dictation, R.string.changelog_v170_home),
    ),
    ChangelogEntry(
        version = "v1.6.0",
        changes = listOf(R.string.changelog_v160_staff),
    ),
    ChangelogEntry(
        version = "v1.5.0",
        changes = listOf(R.string.changelog_v150_rounds),
    ),
    ChangelogEntry(
        version = "v1.4.0",
        changes = listOf(R.string.changelog_v140_practice),
    ),
    ChangelogEntry(
        version = "v1.3.0",
        changes = listOf(R.string.changelog_v130_songs),
    ),
    ChangelogEntry(
        version = "v1.2.0",
        changes = listOf(R.string.changelog_v120_progress, R.string.changelog_v120_order),
    ),
    ChangelogEntry(
        version = "v1.1.0",
        changes = listOf(R.string.changelog_v110_songs),
    ),
    ChangelogEntry(
        version = "v1.0.1",
        changes = listOf(R.string.changelog_v101_answers),
    ),
    ChangelogEntry(
        version = "v1.0.0",
        changes = listOf(R.string.changelog_v100_initial_release),
    ),
)
