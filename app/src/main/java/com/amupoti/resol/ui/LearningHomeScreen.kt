package com.amupoti.resol.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amupoti.resol.R
import com.amupoti.resol.data.LearningProgressRepository
import com.amupoti.resol.learning.Curriculum
import com.amupoti.resol.learning.Dictations
import com.amupoti.resol.learning.Halfway
import com.amupoti.resol.learning.LessonId
import com.amupoti.resol.learning.LessonInfo
import com.amupoti.resol.learning.PracticeMode
import com.amupoti.resol.learning.ReviewScheduler
import com.amupoti.resol.learning.Route
import com.amupoti.resol.learning.SessionKind
import com.amupoti.resol.learning.SpeedRounds
import com.amupoti.resol.ui.components.LessonKey
import com.amupoti.resol.ui.components.StepBar
import java.time.LocalDate

/** One thing to do now, and below it the whole path drawn as a keyboard. */
@Composable
fun LearningHomeScreen(
    repository: LearningProgressRepository,
    mode: PracticeMode,
    onModeChange: (PracticeMode) -> Unit,
    onOpenLesson: (LessonId, SessionKind) -> Unit,
    onOpenReview: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenSettings: () -> Unit = {},
    onOpenRound: () -> Unit = {},
    onOpenDictation: () -> Unit = {},
    today: () -> LocalDate = LocalDate::now,
) {
    val progress by repository.progress.collectAsStateWithLifecycle()
    val saveFailed by repository.saveFailed.collectAsStateWithLifecycle()
    // Read again on every return, so that a new day shows its review.
    var day by remember { mutableStateOf(today()) }
    LifecycleResumeEffect(Unit) {
        day = today()
        onPauseOrDispose {}
    }
    val due = remember(progress, day, mode) { ReviewScheduler.queue(progress, day, mode).size }
    val kinds = remember(progress) { SpeedRounds.kinds(progress).size }
    val dictation = remember(progress) { Dictations.suggested(progress) }
    val halfway = remember(progress) {
        Curriculum.lessons.mapNotNull { info -> progress.halfway(info.id)?.let { info.id to it } }.toMap()
    }
    val open = { id: LessonId -> onOpenLesson(id, SessionKind.LESSON) }
    val recommended = Curriculum.recommended(progress)
    // The route being followed is open; the others open and close with a touch.
    var opened by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var closed by rememberSaveable { mutableStateOf(emptyList<String>()) }
    val inset = Modifier.padding(horizontal = 16.dp)
    LazyColumn(
        modifier = modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(
            bottom = 24.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
        ),
    ) {
        item { TopRow(onOpenSettings) }
        if (repository.startedFromUnreadableFile || saveFailed) {
            item {
                Notice(
                    stringResource(
                        if (saveFailed) R.string.progress_save_failed else R.string.progress_unreadable,
                    ),
                    inset.padding(bottom = 12.dp),
                )
            }
        }
        item {
            val resuming = recommended != null &&
                progress.unfinished(SessionKind.LESSON, recommended.id) != null
            NowPanel(
                recommended, resuming, recommended?.let { halfway[it.id] }, mode, onModeChange,
                onOpen = { recommended?.let { open(it.id) } },
                modifier = inset,
            )
        }
        val reviewing = progress.unfinished(SessionKind.REVIEW) != null
        if (due > 0 || reviewing) {
            item {
                ActionRow(
                    title = stringResource(R.string.review_title),
                    description = if (due > 0) {
                        stringResource(R.string.review_due, due.toString())
                    } else {
                        stringResource(R.string.review_unfinished)
                    },
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                    onOpen = onOpenReview,
                    modifier = inset.padding(top = 12.dp).testTag("review"),
                )
            }
        }
        if (kinds > 0) {
            item {
                val best = progress.bestRound(kinds)
                PracticeTiles(
                    round = if (best > 0) {
                        stringResource(R.string.round_best_short, best.toString())
                    } else {
                        stringResource(R.string.round_invitation)
                    },
                    dictation = when {
                        dictation == null -> stringResource(
                            R.string.dictation_first, musicResource(Curriculum.info(LessonId.B02).name),
                        )
                        mode == PracticeMode.SILENT -> stringResource(R.string.dictation_needs_sound)
                        else -> dictation.offers.joinToString("  ")
                    },
                    onOpenRound = onOpenRound,
                    // Without the chords of a key there is nothing to choose from: their lesson comes first.
                    onOpenDictation = { if (dictation == null) open(LessonId.B02) else onOpenDictation() },
                    modifier = inset,
                )
            }
        }
        Route.entries.forEach { route ->
            val lessons = Curriculum.lessons.filter { it.route == route }
            val expanded = route.name in opened ||
                (route == (recommended?.route ?: Route.entries.first()) && route.name !in closed)
            item(key = route.name) {
                RouteHeader(
                    route = route,
                    expanded = expanded,
                    onToggle = {
                        opened = if (expanded) opened - route.name else opened + route.name
                        closed = if (expanded) closed + route.name else closed - route.name
                    },
                    parts = lessons.map {
                        if (progress.isCompleted(it.id)) 1f else halfway[it.id]?.fraction ?: 0f
                    },
                )
            }
            if (expanded) itemsIndexed(lessons, key = { _, info -> info.id.name }) { index, info ->
                LessonKey(
                    info = info,
                    index = index,
                    last = index == lessons.lastIndex,
                    done = progress.lesson(info.id)?.takeIf { it.timesCompleted > 0 },
                    halfway = halfway[info.id],
                    lit = info == recommended,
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
private fun TopRow(onOpenSettings: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).semantics(mergeDescendants = true) { heading() }) {
            Text(
                stringResource(R.string.app_short_name),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onOpenSettings) {
            Icon(Icons.Rounded.Settings, stringResource(R.string.navigation_settings))
        }
    }
}

/** The next lesson, how it will be practised, and the only filled button of the screen. */
@Composable
private fun NowPanel(
    lesson: LessonInfo?,
    resuming: Boolean,
    halfway: Halfway?,
    mode: PracticeMode,
    onModeChange: (PracticeMode) -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.inverseSurface,
        contentColor = colors.inverseOnSurface,
        shape = MaterialTheme.shapes.large,
    ) {
        Column(Modifier.padding(20.dp)) {
            if (lesson != null) {
                Text(
                    stringResource(R.string.next_lesson),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.inversePrimary,
                )
            }
            Text(
                if (lesson != null) musicResource(lesson.name) else stringResource(R.string.path_finished),
                style = MaterialTheme.typography.headlineLarge,
            )
            Text(
                if (lesson != null) {
                    musicResource(lesson.goal)
                } else {
                    stringResource(R.string.path_finished_description)
                },
                Modifier.padding(top = 4.dp, bottom = 20.dp),
                style = MaterialTheme.typography.bodyLarge,
            )
            if (halfway != null) {
                Text(
                    stringResource(R.string.lesson_progress, halfway.step.toString(), halfway.total.toString()),
                    style = MaterialTheme.typography.labelLarge,
                )
                StepBar(
                    List(halfway.total) { if (it < halfway.step - 1) 1f else 0f },
                    Modifier.padding(top = 6.dp, bottom = 20.dp),
                    full = colors.inversePrimary,
                    track = colors.inverseOnSurface.copy(alpha = 0.25f),
                )
            }
            PracticeModePicker(mode, onModeChange)
            if (lesson != null) {
                Button(
                    onClick = onOpen,
                    modifier = Modifier
                        .padding(top = 20.dp)
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("recommended"),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(colors.inversePrimary, Ink),
                ) {
                    Text(
                        stringResource(if (resuming) R.string.lesson_resume else R.string.lesson_start),
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun PracticeModePicker(mode: PracticeMode, onModeChange: (PracticeMode) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    Text(stringResource(R.string.practice_mode), style = MaterialTheme.typography.labelLarge)
    Row(
        Modifier.padding(vertical = 8.dp).height(IntrinsicSize.Min).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PracticeMode.entries.forEach { option ->
            val selected = mode == option
            val (icon, name) = when (option) {
                PracticeMode.SILENT -> R.drawable.ic_silent to R.string.mode_silent
                PracticeMode.SOUND -> R.drawable.ic_sound to R.string.mode_sound
                PracticeMode.PIANO -> R.drawable.ic_piano to R.string.mode_piano
            }
            val color = if (selected) colors.inversePrimary else colors.inverseOnSurface
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(shape)
                    .border(
                        if (selected) 2.dp else 1.dp,
                        if (selected) color else Color.White.copy(alpha = 0.45f),
                        shape,
                    )
                    .selectable(selected, role = Role.RadioButton) { onModeChange(option) }
                    .testTag("mode_$option")
                    .padding(horizontal = 4.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(painterResource(icon), contentDescription = null, tint = color)
                Text(
                    stringResource(name),
                    color = color,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge,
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
    )
}

/** Ways to practise apart from the lessons, side by side so that these stay in sight. */
@Composable
private fun PracticeTiles(
    round: String,
    dictation: String,
    onOpenRound: () -> Unit,
    onOpenDictation: () -> Unit,
    modifier: Modifier,
) {
    Column(modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(R.string.practice_section),
            Modifier.padding(start = 4.dp).semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
        val roundTile = @Composable { tile: Modifier ->
            PracticeTile(stringResource(R.string.round_title), round, onOpenRound, tile.testTag("round"))
        }
        val dictationTile = @Composable { tile: Modifier ->
            PracticeTile(
                stringResource(R.string.dictation_title), dictation, onOpenDictation, tile.testTag("dictation"),
            )
        }
        if (LocalDensity.current.fontScale > 1.3f) {
            roundTile(Modifier.fillMaxWidth())
            dictationTile(Modifier.fillMaxWidth())
        } else {
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                roundTile(Modifier.weight(1f).fillMaxHeight())
                dictationTile(Modifier.weight(1f).fillMaxHeight())
            }
        }
    }
}

@Composable
private fun PracticeTile(title: String, description: String, onOpen: () -> Unit, modifier: Modifier) {
    Surface(
        onClick = onOpen,
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun ActionRow(
    title: String,
    description: String,
    border: BorderStroke,
    onOpen: () -> Unit,
    modifier: Modifier,
) {
    Surface(
        onClick = onOpen,
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.large,
        border = border,
    ) {
        Row(
            Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Text(description, style = MaterialTheme.typography.bodyMedium)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
        }
    }
}

@Composable
private fun RouteHeader(
    route: Route,
    expanded: Boolean,
    onToggle: () -> Unit,
    /** How much of each lesson is done, from 0 to 1. */
    parts: List<Float>,
) {
    val done = parts.count { it >= 1f }
    val state = stringResource(if (expanded) R.string.route_expanded else R.string.route_collapsed)
    Column(
        Modifier
            .padding(top = 12.dp)
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .semantics { stateDescription = state }
            .testTag("route_${route.name}")
            .heightIn(min = 56.dp)
            .padding(start = 20.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(route.title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            Text(
                stringResource(R.string.route_progress, done.toString(), parts.size.toString()),
                Modifier.padding(horizontal = 8.dp),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
            Icon(
                if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
            )
        }
        StepBar(parts, Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun Notice(text: String, modifier: Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.medium,
    ) {
        Text(text, Modifier.padding(16.dp), style = MaterialTheme.typography.bodyLarge)
    }
}
