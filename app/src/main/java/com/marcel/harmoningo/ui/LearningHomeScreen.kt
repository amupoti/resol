package com.marcel.harmoningo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marcel.harmoningo.R
import com.marcel.harmoningo.data.LearningProgressRepository
import com.marcel.harmoningo.learning.LessonId
import com.marcel.harmoningo.learning.PracticeMode
import com.marcel.harmoningo.learning.SessionKind

@Composable
fun LearningHomeScreen(
    repository: LearningProgressRepository,
    mode: PracticeMode,
    onModeChange: (PracticeMode) -> Unit,
    onOpenLesson: (LessonId, SessionKind) -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress by repository.progress.collectAsStateWithLifecycle()
    val saveFailed by repository.saveFailed.collectAsStateWithLifecycle()
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge,
            )
            Text(
                text = stringResource(R.string.app_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
        if (repository.startedFromUnreadableFile || saveFailed) {
            item {
                Notice(
                    stringResource(
                        if (saveFailed) R.string.progress_save_failed else R.string.progress_unreadable,
                    ),
                )
            }
        }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = MaterialTheme.shapes.large,
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = stringResource(R.string.learn_welcome_title),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.learn_welcome_body),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }
        item { PracticeModePicker(mode, onModeChange) }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceContainerLow),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(stringResource(R.string.a02_name), style = MaterialTheme.typography.titleLarge)
                    Text(
                        stringResource(R.string.a02_goal),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onOpenLesson(LessonId.A02, SessionKind.LESSON) },
                        modifier = Modifier.testTag("open_A02"),
                    ) {
                        val status = when {
                            progress.session?.lessonId == LessonId.A02.name -> R.string.lesson_resume
                            progress.isCompleted(LessonId.A02) -> R.string.lesson_repeat
                            else -> R.string.lesson_start
                        }
                        Text(stringResource(status))
                    }
                    if (progress.lesson(LessonId.A02)?.earPending == true) {
                        OutlinedButton(
                            onClick = { onOpenLesson(LessonId.A02, SessionKind.EAR) },
                            enabled = mode != PracticeMode.SILENT,
                            modifier = Modifier.testTag("ear_A02"),
                        ) { Text(stringResource(R.string.lesson_practice_ear)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Notice(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.medium,
    ) {
        Text(text, Modifier.padding(16.dp), style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun PracticeModePicker(mode: PracticeMode, onModeChange: (PracticeMode) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(R.string.practice_mode),
            style = MaterialTheme.typography.titleMedium,
        )
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            PracticeMode.entries.forEachIndexed { index, option ->
                SegmentedButton(
                    selected = mode == option,
                    onClick = { onModeChange(option) },
                    shape = SegmentedButtonDefaults.itemShape(index, PracticeMode.entries.size),
                    icon = {},
                    modifier = Modifier.testTag("mode_$option"),
                ) {
                    Text(
                        stringResource(
                            when (option) {
                                PracticeMode.SILENT -> R.string.mode_silent
                                PracticeMode.SOUND -> R.string.mode_sound
                                PracticeMode.PIANO -> R.string.mode_piano
                            },
                        ),
                    )
                }
            }
        }
        Text(
            stringResource(
                when (mode) {
                    PracticeMode.SILENT -> R.string.mode_silent_description
                    PracticeMode.SOUND -> R.string.mode_sound_description
                    PracticeMode.PIANO -> R.string.mode_piano_description
                },
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
    }
}
