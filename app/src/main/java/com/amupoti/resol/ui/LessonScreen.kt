package com.amupoti.resol.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amupoti.resol.R
import com.amupoti.resol.audio.NoteSynthesizer
import com.amupoti.resol.learning.ChoiceExercise
import com.amupoti.resol.learning.Explanation
import com.amupoti.resol.learning.HarmonizeExercise
import com.amupoti.resol.learning.KeysExercise
import com.amupoti.resol.learning.Label
import com.amupoti.resol.learning.Progression
import com.amupoti.resol.learning.RealPianoPractice
import com.amupoti.resol.learning.SessionKind
import com.amupoti.resol.learning.SoundPrompt
import com.amupoti.resol.music.ChordBuilder
import com.amupoti.resol.ui.components.ChordCard
import com.amupoti.resol.ui.components.CircleOfFifthsExplorer
import com.amupoti.resol.ui.components.CircleOfFifthsPrompt
import com.amupoti.resol.ui.components.HarmonizeOffers
import com.amupoti.resol.ui.components.HarmonizeView
import com.amupoti.resol.ui.components.KeyMark
import com.amupoti.resol.ui.components.ListenButtons
import com.amupoti.resol.ui.components.MarkedKey
import com.amupoti.resol.ui.components.NotePicker
import com.amupoti.resol.ui.components.PianoKeyboard
import com.amupoti.resol.ui.components.PianoLayout
import com.amupoti.resol.ui.components.PlayButton
import com.amupoti.resol.ui.components.ProgressionView
import com.amupoti.resol.ui.components.SongCard
import com.amupoti.resol.ui.components.ToneRow
import com.amupoti.resol.ui.components.toneMarks

@Composable
fun Label.resolve(): String = when (this) {
    is Label.Raw -> musicText(text)
    is Label.Joined -> parts.map { it.resolve() }.joinToString(separator)
    is Label.Res -> LocalNoteNaming.current
        .fill(stringResource(id, *args.map { it.resolve() }.toTypedArray()))
}

/**
 * The question scrolls. The answers, what to do next and the correction stay at the bottom,
 * always in sight and near the thumb.
 */
@Composable
fun LessonScreen(ui: LessonUiState, viewModel: LessonViewModel, onExit: () -> Unit) {
    val session = ui.session
    BoxWithConstraints(Modifier.fillMaxSize().statusBarsPadding()) {
        val messageHeight = maxHeight * 0.38f
        val answersHeight = maxHeight * 0.45f
        // With very large text or in a short window the answers would leave no room to read.
        val docked = maxHeight >= 560.dp && LocalDensity.current.fontScale <= 1.3f
        Column(Modifier.fillMaxSize()) {
            LessonTopBar(session.index, session.lesson.activities.size, onExit)
            val soundBlocked by viewModel.soundBlocked.collectAsStateWithLifecycle()
            if (soundBlocked) {
                Text(
                    stringResource(R.string.sound_blocked),
                    Modifier
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .testTag("sound_blocked")
                        .semantics { liveRegion = LiveRegionMode.Polite },
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            val scroll = rememberScrollState()
            LaunchedEffect(session.index) { scroll.scrollTo(0) }
            val answers = answers(ui, viewModel)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .testTag("question")
                    .verticalScroll(scroll)
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                when (val activity = session.current) {
                    is Explanation -> ExplanationContent(activity, viewModel)
                    is ChoiceExercise -> ChoiceContent(activity, ui, viewModel)
                    is KeysExercise -> KeysContent(activity, ui, viewModel)
                    is HarmonizeExercise -> HarmonizeContent(activity, ui, viewModel)
                    is RealPianoPractice -> RealPianoContent(activity, viewModel)
                    null -> Summary(ui)
                }
                if (!docked) answers?.invoke()
            }
            if (docked && answers != null) {
                // The line says that the question goes on below.
                if (scroll.canScrollForward) HorizontalDivider()
                Column(
                    Modifier
                        .heightIn(max = answersHeight)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 4.dp),
                ) { answers() }
            }
            LessonDock(ui, viewModel, onExit, messageHeight)
        }
    }
}

/** What is touched to answer, when it is not part of the question as the piano is. */
private fun answers(ui: LessonUiState, viewModel: LessonViewModel): (@Composable () -> Unit)? =
    when (val activity = ui.session.current) {
        is ChoiceExercise -> {
            { ChoiceOptions(activity, ui, viewModel) }
        }
        is HarmonizeExercise -> if (ui.session.currentResult.solved) null else {
            { HarmonizeOffers(activity, ui.harmony[ui.slot], viewModel::placeChord) }
        }
        else -> null
    }

/** One key for each step: played, sounding now, or still to come. */
@Composable
private fun LessonTopBar(index: Int, total: Int, onExit: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 20.dp, top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onExit) {
            Icon(Icons.Rounded.Close, stringResource(R.string.lesson_exit))
        }
        val description = stringResource(
            R.string.lesson_progress, (index + 1).coerceAtMost(total).toString(), total.toString(),
        )
        Row(
            Modifier.weight(1f).semantics { contentDescription = description },
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            repeat(total) { step ->
                val color by animateColorAsState(
                    when {
                        step < index -> colors.onSurface
                        step == index -> colors.secondaryContainer
                        else -> colors.outlineVariant
                    },
                    label = "step",
                )
                Box(
                    Modifier
                        .weight(1f)
                        .height(if (step == index) 14.dp else 8.dp)
                        .clip(RoundedCornerShape(bottomStart = 3.dp, bottomEnd = 3.dp))
                        .background(color),
                )
            }
        }
    }
}

@Composable
private fun ExplanationContent(activity: Explanation, viewModel: LessonViewModel) {
    Heading(AnnotatedString(activity.title.resolve()))
    Text(activity.body.resolve(), style = MaterialTheme.typography.bodyLarge)
    if (activity.circle) CircleOfFifthsExplorer { viewModel.play(NoteSynthesizer.chord(it)) }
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
    Heading(exercise.prompt.highlighted())
    exercise.song?.let { SongCard(it, viewModel::stopSound) }
    val solved = ui.session.currentResult.solved
    // Once solved, the progression takes over: it plays the same chords and shows them.
    if (!solved || exercise.progression == null) {
        exercise.sound?.let { sound -> EarPrompt(sound, exercise.progression != null, viewModel) }
    }
    // What an ear exercise is about appears only after it has been solved.
    val revealed = exercise.sound == null || solved
    if (revealed) exercise.progression?.let { LessonProgression(it, solved, viewModel) }
    if (revealed) exercise.circle?.let { CircleOfFifthsPrompt(it, solved) }
    val chord = exercise.shownChord.takeIf { revealed }
    if (chord != null) {
        val tones = ChordBuilder.build(chord)
        PianoKeyboard(PianoLayout.rangeFor(tones.map { it.note.midi }), toneMarks(tones))
    }
}

/** Short answers go side by side. */
@Composable
private fun ChoiceOptions(exercise: ChoiceExercise, ui: LessonUiState, viewModel: LessonViewModel) {
    val solved = ui.session.currentResult.solved
    val texts = exercise.options.map { it.label.resolve() }
    val columns = when {
        LocalDensity.current.fontScale > 1.3f || texts.any { it.length > SHORT_ANSWER } -> 1
        else -> 2
    }
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        texts.withIndex().chunked(columns).forEach { row ->
            Row(
                Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                row.forEach { (index, text) ->
                    val selected = ui.selectedOption == index
                    OptionRow(
                        text = text,
                        state = when {
                            !selected -> OptionState.IDLE
                            solved -> OptionState.RIGHT
                            ui.feedback != null -> OptionState.WRONG
                            else -> OptionState.SELECTED
                        },
                        enabled = !solved,
                        onClick = { viewModel.selectOption(index) },
                        modifier = Modifier.weight(1f).fillMaxHeight().testTag("option_$index"),
                    )
                }
            }
        }
    }
}

/** Letters that fit in half a small phone. */
private const val SHORT_ANSWER = 12

internal enum class OptionState { IDLE, SELECTED, RIGHT, WRONG }

@Composable
internal fun OptionRow(
    text: String,
    state: OptionState,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val (background, content) = when (state) {
        OptionState.IDLE -> colors.surfaceContainerLow to colors.onSurface
        OptionState.SELECTED -> colors.secondaryContainer to colors.onSecondaryContainer
        OptionState.RIGHT -> colors.tertiaryContainer to colors.onTertiaryContainer
        OptionState.WRONG -> colors.errorContainer to colors.onErrorContainer
    }
    // The correction appears below and takes space: keep the marked answer in sight.
    val inView = remember { BringIntoViewRequester() }
    LaunchedEffect(state) {
        if (state == OptionState.RIGHT || state == OptionState.WRONG) {
            withFrameNanos {}
            inView.bringIntoView()
        }
    }
    Surface(
        modifier = modifier
            .bringIntoViewRequester(inView)
            .heightIn(min = 52.dp)
            .selectable(
                selected = state != OptionState.IDLE,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            ),
        shape = MaterialTheme.shapes.medium,
        color = background,
        contentColor = content,
        border = if (state == OptionState.IDLE) {
            BorderStroke(1.dp, colors.outline)
        } else {
            BorderStroke(2.dp, content)
        },
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(text, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            when (state) {
                OptionState.IDLE -> Unit
                // A tick here would look like a correction.
                OptionState.SELECTED ->
                    Box(Modifier.padding(6.dp).size(12.dp).background(content, CircleShape))
                OptionState.RIGHT -> Icon(Icons.Rounded.Check, contentDescription = null)
                OptionState.WRONG -> Icon(Icons.Rounded.Close, contentDescription = null)
            }
        }
    }
}

@Composable
private fun EarPrompt(sound: SoundPrompt, isProgression: Boolean, viewModel: LessonViewModel) {
    val single = sound.steps.singleOrNull()
    if (single != null) {
        ListenButtons(single.notes, viewModel::play)
        return
    }
    val playing by viewModel.playingStep.collectAsStateWithLifecycle()
    PlayButton(
        text = stringResource(
            when {
                playing != null -> R.string.progression_stop
                isProgression -> R.string.progression_play
                else -> R.string.listen_question
            },
        ),
        playing = playing != null,
        onClick = { if (playing == null) viewModel.play(sound.steps) else viewModel.stopSound() },
        modifier = Modifier.testTag("listen_question"),
    )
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
    Heading(AnnotatedString(stringResource(R.string.real_piano_title)))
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
    Heading(exercise.prompt.highlighted())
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
    when {
        !ui.notesAsButtons -> PianoKeyboard(ANSWER_RANGE, marks, onToggle = viewModel::toggleKey)
        // The buttons have done their job: the answer is seen as keys.
        solved -> PianoKeyboard(ANSWER_RANGE, marks)
        else -> NotePicker(ANSWER_RANGE, marks, viewModel::toggleKey)
    }
    if (solved) {
        ToneRow(tones)
        ListenButtons(tones.map { it.note }, viewModel::play)
        return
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
    TextButton(
        onClick = viewModel::switchKeyboard,
        modifier = Modifier.heightIn(min = 48.dp).testTag("switch_keyboard"),
    ) {
        Text(
            stringResource(
                if (ui.notesAsButtons) R.string.keys_as_piano else R.string.keys_as_buttons,
            ),
        )
    }
}

@Composable
private fun HarmonizeContent(exercise: HarmonizeExercise, ui: LessonUiState, viewModel: LessonViewModel) {
    Heading(exercise.prompt.highlighted())
    val playing by viewModel.playingStep.collectAsStateWithLifecycle()
    HarmonizeView(
        exercise = exercise,
        harmony = ui.harmony,
        slot = ui.slot,
        wrong = ui.feedback?.wrongSlots.orEmpty(),
        solved = ui.session.currentResult.solved,
        playingStep = playing,
        onSelect = viewModel::selectSlot,
        onPlay = viewModel::play,
        onStop = viewModel::stopSound,
    )
}

/** Two octaves from middle C: enough for every chord in any octave. */
private val ANSWER_RANGE = 60..83

@Composable
private fun Summary(ui: LessonUiState) {
    val kind = ui.session.lesson.kind
    val total = ui.session.exerciseCount.toString()
    val firstTry = ui.session.firstTryCount.toString()
    Heading(
        AnnotatedString(
            stringResource(
                when (kind) {
                    SessionKind.REVIEW -> R.string.review_finished
                    SessionKind.PRACTICE -> R.string.practice_finished
                    else -> R.string.lesson_finished
                },
            ),
        ),
    )
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                "$firstTry/$total",
                Modifier.clearAndSetSemantics {},
                style = MaterialTheme.typography.displayLarge,
            )
            Text(
                stringResource(R.string.lesson_summary, total, firstTry),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
    if (ui.session.earSkipped && kind in setOf(SessionKind.LESSON, SessionKind.EAR)) {
        Text(stringResource(R.string.lesson_ear_pending), style = MaterialTheme.typography.bodyLarge)
    }
    if (ui.canPractice) {
        Text(
            stringResource(R.string.lesson_practice_description),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun Heading(text: AnnotatedString) {
    Text(
        text,
        style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier.semantics { heading() },
    )
}
