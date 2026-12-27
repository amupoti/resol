package com.marcel.harmoningo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marcel.harmoningo.R
import com.marcel.harmoningo.data.LearningProgressRepository
import com.marcel.harmoningo.learning.Curriculum
import com.marcel.harmoningo.learning.LessonId
import com.marcel.harmoningo.learning.LessonInfo
import com.marcel.harmoningo.learning.LessonStatus
import com.marcel.harmoningo.learning.PracticeMode
import com.marcel.harmoningo.learning.ProgressionPolicy
import com.marcel.harmoningo.learning.ReviewScheduler
import com.marcel.harmoningo.learning.Route
import com.marcel.harmoningo.learning.SessionKind
import java.time.LocalDate

@Composable
fun LearningHomeScreen(
    repository: LearningProgressRepository,
    mode: PracticeMode,
    onModeChange: (PracticeMode) -> Unit,
    onOpenLesson: (LessonId, SessionKind) -> Unit,
    onOpenReview: () -> Unit,
    modifier: Modifier = Modifier,
    today: () -> LocalDate = LocalDate::now,
) {
    val progress by repository.progress.collectAsStateWithLifecycle()
    val saveFailed by repository.saveFailed.collectAsStateWithLifecycle()
    val policy = remember { ProgressionPolicy() }
    // Read again on every return, so that a new day shows its review.
    var day by remember { mutableStateOf(today()) }
    LifecycleResumeEffect(Unit) {
        day = today()
        onPauseOrDispose {}
    }
    val due = remember(progress, day, mode) { ReviewScheduler.queue(progress, day, mode).size }
    val open = { id: LessonId -> onOpenLesson(id, SessionKind.LESSON) }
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
        item { PracticeModePicker(mode, onModeChange) }
        val reviewing = progress.session?.kind == SessionKind.REVIEW.name
        if (due > 0 || reviewing) item { ReviewCard(due, reviewing, onOpenReview) }
        policy.recommended(progress)?.let { info ->
            val resuming = progress.session?.lessonId == info.id.name &&
                progress.session?.kind == SessionKind.LESSON.name
            item { Recommended(info, resuming) { open(info.id) } }
        }
        Route.entries.forEach { route ->
            item {
                Text(
                    stringResource(route.title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 12.dp).semantics { heading() },
                )
            }
            items(Curriculum.lessons.filter { it.route == route }, key = { it.id.name }) { info ->
                LessonCard(
                    info = info,
                    status = policy.status(info, progress),
                    missing = policy.missing(info, progress),
                    onOpen = { open(info.id) },
                    onOpenEar = { onOpenLesson(info.id, SessionKind.EAR) }
                        .takeIf { progress.lesson(info.id)?.earPending == true },
                    canListen = mode != PracticeMode.SILENT,
                )
            }
        }
    }
}

@Composable
private fun Recommended(info: LessonInfo, resuming: Boolean, onOpen: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = MaterialTheme.shapes.large,
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(stringResource(R.string.next_lesson), style = MaterialTheme.typography.labelLarge)
            Text(stringResource(info.name), style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(info.goal), style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onOpen, modifier = Modifier.testTag("recommended")) {
                Text(stringResource(if (resuming) R.string.lesson_resume else R.string.lesson_start))
            }
        }
    }
}

@Composable
private fun ReviewCard(due: Int, resuming: Boolean, onOpen: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = MaterialTheme.shapes.large,
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(stringResource(R.string.review_title), style = MaterialTheme.typography.titleLarge)
            Text(
                if (due > 0) {
                    stringResource(R.string.review_due, due.toString())
                } else {
                    stringResource(R.string.review_unfinished)
                },
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(Modifier.height(12.dp))
            Button(onClick = onOpen, modifier = Modifier.testTag("review")) {
                Text(stringResource(if (resuming) R.string.lesson_resume else R.string.review_start))
            }
        }
    }
}

@Composable
private fun LessonCard(
    info: LessonInfo,
    status: LessonStatus,
    missing: List<LessonId>,
    onOpen: () -> Unit,
    onOpenEar: (() -> Unit)?,
    canListen: Boolean,
) {
    val locked = status == LessonStatus.LOCKED
    Card(
        onClick = onOpen,
        enabled = !locked,
        modifier = Modifier.fillMaxWidth().testTag("open_${info.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(info.name),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                when (status) {
                    LessonStatus.COMPLETED -> Icon(
                        Icons.Rounded.CheckCircle,
                        stringResource(R.string.lesson_completed),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    LessonStatus.LOCKED -> Icon(Icons.Rounded.Lock, stringResource(R.string.lesson_locked))
                    LessonStatus.AVAILABLE -> Unit
                }
            }
            Text(
                if (locked) {
                    val names = missing.map { stringResource(Curriculum.info(it).name) }
                    stringResource(R.string.lesson_requires, names.joinToString(", "))
                } else {
                    stringResource(info.goal)
                },
                style = MaterialTheme.typography.bodyMedium,
            )
            if (onOpenEar != null) {
                OutlinedButton(
                    onClick = onOpenEar,
                    enabled = canListen,
                    modifier = Modifier.padding(top = 8.dp).testTag("ear_${info.id}"),
                ) { Text(stringResource(R.string.lesson_practice_ear)) }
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
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            PracticeMode.entries.forEachIndexed { index, option ->
                SegmentedButton(
                    selected = mode == option,
                    onClick = { onModeChange(option) },
                    shape = SegmentedButtonDefaults.itemShape(index, PracticeMode.entries.size),
                    icon = {},
                    modifier = Modifier.fillMaxHeight().testTag("mode_$option"),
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
