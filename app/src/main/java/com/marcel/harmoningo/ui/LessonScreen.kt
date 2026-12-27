package com.marcel.harmoningo.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marcel.harmoningo.R
import com.marcel.harmoningo.learning.ChoiceExercise
import com.marcel.harmoningo.learning.Exercise
import com.marcel.harmoningo.learning.Explanation
import com.marcel.harmoningo.learning.Feedback
import com.marcel.harmoningo.learning.KeysExercise
import com.marcel.harmoningo.learning.Label
import com.marcel.harmoningo.learning.Modality
import com.marcel.harmoningo.learning.Progression
import com.marcel.harmoningo.learning.RealPianoPractice
import com.marcel.harmoningo.learning.SessionKind
import com.marcel.harmoningo.learning.SoundPrompt
import com.marcel.harmoningo.music.ChordBuilder
import com.marcel.harmoningo.ui.components.ChordCard
import com.marcel.harmoningo.ui.components.KeyMark
import com.marcel.harmoningo.ui.components.ListenButtons
import com.marcel.harmoningo.ui.components.MarkedKey
import com.marcel.harmoningo.ui.components.NotePicker
import com.marcel.harmoningo.ui.components.PianoKeyboard
import com.marcel.harmoningo.ui.components.PianoLayout
import com.marcel.harmoningo.ui.components.ProgressionView
import com.marcel.harmoningo.ui.components.ToneRow
import com.marcel.harmoningo.ui.components.toneMarks

@Composable
fun Label.resolve(): String = when (this) {
    is Label.Raw -> musicText(text)
    is Label.Joined -> parts.map { it.resolve() }.joinToString(separator)
    is Label.Res -> LocalNoteNaming.current
        .fill(stringResource(id, *args.map { it.resolve() }.toTypedArray()))
}

@Composable
fun LessonScreen(ui: LessonUiState, viewModel: LessonViewModel, onExit: () -> Unit) {
    val session = ui.session
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        LessonTopBar(session.index, session.lesson.activities.size, onExit)
        val scroll = rememberScrollState()
        LaunchedEffect(session.index) { scroll.scrollTo(0) }
        LaunchedEffect(ui.feedback, ui.hintShown) {
            if (ui.feedback != null || ui.hintShown) scroll.animateScrollTo(scroll.maxValue)
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scroll)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (val activity = session.current) {
                is Explanation -> ExplanationContent(activity, viewModel)
                is ChoiceExercise -> ChoiceContent(activity, ui, viewModel)
                is KeysExercise -> KeysContent(activity, ui, viewModel)
                is RealPianoPractice -> RealPianoContent(activity, viewModel)
                null -> Summary(ui)
            }
            (session.current as? Exercise)?.let { exercise ->
                if (ui.hintShown && ui.feedback == null) Panel(exercise.hint.resolve())
                ui.feedback?.let { FeedbackPanel(it, exercise) }
            }
        }
        BottomActions(ui, viewModel, onExit)
    }
}

@Composable
private fun LessonTopBar(index: Int, total: Int, onExit: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(end = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onExit) {
            Icon(Icons.Rounded.Close, stringResource(R.string.lesson_exit))
        }
        val description = stringResource(
            R.string.lesson_progress, (index + 1).coerceAtMost(total).toString(), total.toString(),
        )
        LinearProgressIndicator(
            progress = { index / total.toFloat() },
            modifier = Modifier.weight(1f).semantics { contentDescription = description },
        )
    }
}

@Composable
private fun ExplanationContent(activity: Explanation, viewModel: LessonViewModel) {
    Heading(activity.title.resolve())
    Text(activity.body.resolve(), style = MaterialTheme.typography.bodyLarge)
    activity.progression?.let { LessonProgression(it, solved = true, viewModel) }
    activity.chords.forEach { chord ->
        ChordCard(chord) {
            ListenButtons(ChordBuilder.build(chord).map { it.note }, viewModel::play)
        }
    }
}

@Composable
private fun ChoiceContent(
    exercise: ChoiceExercise,
    ui: LessonUiState,
    viewModel: LessonViewModel,
) {
    Heading(exercise.prompt.resolve())
    val solved = ui.session.currentResult.solved
    // Once solved, the progression takes over: it plays the same chords and shows them.
    if (!solved || exercise.progression == null) {
        exercise.sound?.let { sound -> EarPrompt(sound, viewModel) }
    }
    // What an ear exercise is about appears only after it has been solved.
    val revealed = exercise.sound == null || solved
    if (revealed) exercise.progression?.let { LessonProgression(it, solved, viewModel) }
    val chord = exercise.shownChord.takeIf { revealed }
    if (chord != null) {
        val tones = ChordBuilder.build(chord)
        PianoKeyboard(PianoLayout.rangeFor(tones.map { it.note.midi }), toneMarks(tones))
    }
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        exercise.options.forEachIndexed { index, option ->
            val selected = ui.selectedOption == index
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("option_$index")
                    .selectable(
                        selected = selected,
                        enabled = !ui.session.currentResult.solved,
                        role = Role.RadioButton,
                        onClick = { viewModel.selectOption(index) },
                    ),
                shape = MaterialTheme.shapes.small,
                color = if (selected) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    if (selected) 2.dp else 1.dp,
                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                ),
            ) {
                Text(
                    option.label.resolve(),
                    Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
private fun EarPrompt(sound: SoundPrompt, viewModel: LessonViewModel) {
    val single = sound.steps.singleOrNull()
    if (single != null) {
        ListenButtons(single.notes, viewModel::play)
        return
    }
    val playing by viewModel.playingStep.collectAsStateWithLifecycle()
    FilledTonalButton(
        onClick = { if (playing == null) viewModel.play(sound.steps) else viewModel.stopSound() },
        modifier = Modifier.heightIn(min = 48.dp).testTag("listen_question"),
    ) {
        Text(
            stringResource(
                if (playing == null) R.string.progression_play else R.string.progression_stop,
            ),
        )
    }
}

@Composable
private fun LessonProgression(
    progression: Progression,
    solved: Boolean,
    viewModel: LessonViewModel,
) {
    val playing by viewModel.playingStep.collectAsStateWithLifecycle()
    ProgressionView(progression, solved, playing, viewModel::play, viewModel::stopSound)
}

@Composable
private fun RealPianoContent(activity: RealPianoPractice, viewModel: LessonViewModel) {
    Heading(stringResource(R.string.real_piano_title))
    Text(
        stringResource(R.string.real_piano_body, musicText(activity.chords.joinToString(", ") { it.symbol })),
        style = MaterialTheme.typography.bodyLarge,
    )
    OutlinedButton(
        onClick = { viewModel.selfAssess(true) },
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
    ) { Text(stringResource(R.string.real_piano_done)) }
    OutlinedButton(
        onClick = { viewModel.selfAssess(false) },
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
    ) { Text(stringResource(R.string.real_piano_more)) }
}

@Composable
private fun KeysContent(exercise: KeysExercise, ui: LessonUiState, viewModel: LessonViewModel) {
    Heading(exercise.prompt.resolve())
    val solved = ui.session.currentResult.solved
    val tones = ChordBuilder.build(exercise.chord)
    val marks = ui.selectedKeys.associateWith { midi ->
        when {
            // Once solved, the names are the ones this chord really uses.
            solved -> MarkedKey(
                KeyMark.TONE,
                tones.first { it.note.pitchClass == midi.mod(12) }.note.name.toString(),
            )
            midi in ui.feedback?.extraKeys.orEmpty() ->
                MarkedKey(KeyMark.EXTRA, PianoLayout.neutralName(midi))
            else -> MarkedKey(KeyMark.SELECTED, PianoLayout.neutralName(midi))
        }
    }
    if (ui.notesAsButtons) {
        NotePicker(ANSWER_RANGE, marks, viewModel::toggleKey)
    } else {
        PianoKeyboard(ANSWER_RANGE, marks, onToggle = viewModel::toggleKey)
    }
    TextButton(
        onClick = viewModel::switchKeyboard,
        modifier = Modifier.testTag("switch_keyboard"),
    ) {
        Text(
            stringResource(
                if (ui.notesAsButtons) R.string.keys_as_piano else R.string.keys_as_buttons,
            ),
        )
    }
    Text(
        stringResource(
            when {
                exercise.chord.bass != null && ui.notesAsButtons -> R.string.keys_help_bass_buttons
                exercise.chord.bass != null -> R.string.keys_help_bass
                ui.notesAsButtons -> R.string.keys_help_buttons
                else -> R.string.keys_help
            },
        ),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.secondary,
    )
    if (solved) {
        ToneRow(tones)
        ListenButtons(tones.map { it.note }, viewModel::play)
    }
}

/** Two octaves from middle C: enough for every chord in any octave. */
private val ANSWER_RANGE = 60..83

@Composable
private fun FeedbackPanel(feedback: Feedback, exercise: Exercise) {
    val title =
        stringResource(if (feedback.correct) R.string.lesson_correct else R.string.lesson_not_yet)
    val body = if (feedback.correct) {
        exercise.explanation.resolve()
    } else {
        // A wrong answer explains the difference without giving the solution away.
        listOfNotNull(feedback.detail, exercise.hint).map { it.resolve() }.joinToString("\n")
    }
    Panel(body, title, isError = !feedback.correct)
}

@Composable
private fun Panel(body: String, title: String? = null, isError: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
        shape = MaterialTheme.shapes.medium,
        color = if (isError) colors.errorContainer else colors.primaryContainer,
        contentColor = if (isError) colors.onErrorContainer else colors.onPrimaryContainer,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (title != null) Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun Summary(ui: LessonUiState) {
    val isReview = ui.session.lesson.kind == SessionKind.REVIEW
    Heading(stringResource(if (isReview) R.string.review_finished else R.string.lesson_finished))
    Text(
        stringResource(
            R.string.lesson_summary,
            ui.session.exerciseCount.toString(),
            ui.session.firstTryCount.toString(),
        ),
        style = MaterialTheme.typography.bodyLarge,
    )
    if (ui.session.earSkipped && !isReview) {
        Panel(stringResource(R.string.lesson_ear_pending))
    }
}

@Composable
private fun Heading(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier.semantics { heading() },
    )
}

@Composable
private fun BottomActions(ui: LessonUiState, viewModel: LessonViewModel, onExit: () -> Unit) {
    val session = ui.session
    val exercise = session.current as? Exercise
    val canSkip = exercise?.modality == Modality.EAR && !session.currentResult.solved
    val canHint = exercise != null && session.currentResult.attempts == 0 && !ui.hintShown
    val secondary: @Composable () -> Unit = {
        if (canSkip) {
            TextButton(onClick = { viewModel.skipEar() }, modifier = Modifier.testTag("skip_ear")) {
                Text(stringResource(R.string.lesson_skip_ear))
            }
        }
        if (canHint) {
            TextButton(onClick = viewModel::showHint) { Text(stringResource(R.string.lesson_hint)) }
        }
    }
    val primary: @Composable (Modifier) -> Unit = { modifier ->
        Button(
            modifier = modifier.heightIn(min = 52.dp).testTag("primary"),
            enabled = session.finished || session.canContinue ||
                (ui.answer != null && ui.feedback == null),
            onClick = when {
                session.finished -> onExit
                session.canContinue -> viewModel::next
                else -> viewModel::check
            },
        ) {
            Text(
                stringResource(
                    when {
                        session.finished -> R.string.lesson_back_home
                        session.current is RealPianoPractice -> R.string.lesson_skip
                        session.canContinue -> R.string.lesson_continue
                        ui.feedback != null -> R.string.lesson_retry
                        else -> R.string.lesson_check
                    },
                ),
            )
        }
    }
    // Side by side the main button would be squeezed by long or enlarged texts.
    val stacked = (canSkip && canHint) || LocalDensity.current.fontScale > 1.3f
    if (stacked) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
            FlowRow { secondary() }
            primary(Modifier.fillMaxWidth())
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            secondary()
            primary(Modifier.weight(1f))
        }
    }
}
