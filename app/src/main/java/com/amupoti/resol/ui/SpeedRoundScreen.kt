package com.amupoti.resol.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amupoti.resol.R
import com.amupoti.resol.learning.SpeedQuestion
import com.amupoti.resol.learning.SpeedQuestions
import com.amupoti.resol.learning.SpeedRounds

/** What will come out, the round itself, and how it went. */
@Composable
fun SpeedRoundScreen(ui: SpeedRoundUiState, viewModel: SpeedRoundViewModel) {
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        val question = ui.question
        Row(
            Modifier.fillMaxWidth().padding(start = 4.dp, end = 20.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = viewModel::close) {
                Icon(Icons.Rounded.Close, stringResource(R.string.round_exit))
            }
            if (question != null) TimeLeft(ui)
        }
        when {
            question != null -> {
                LaunchedEffect(Unit) {
                    var last = withFrameMillis { it }
                    while (true) withFrameMillis {
                        // No frames arrive in the background, so that time does not count.
                        viewModel.tick((it - last).coerceIn(0, MAX_FRAME_MS))
                        last = it
                    }
                }
                Playing(ui, question, viewModel::answer)
            }
            ui.finished -> Result(ui, viewModel)
            else -> Ready(ui, viewModel)
        }
    }
}

private const val MAX_FRAME_MS = 100L

@Composable
private fun TimeLeft(ui: SpeedRoundUiState) {
    val seconds = ((ui.remainingMs + 999) / 1000).toString()
    LinearProgressIndicator(
        progress = { ui.remainingMs.toFloat() / SpeedRounds.DURATION_MS },
        modifier = Modifier.fillMaxWidth(0.8f).height(8.dp).clearAndSetSemantics {},
        color = MaterialTheme.colorScheme.onSurface,
        trackColor = MaterialTheme.colorScheme.outlineVariant,
        drawStopIndicator = {},
    )
    Text(
        stringResource(R.string.round_seconds, seconds),
        Modifier.fillMaxWidth(),
        textAlign = TextAlign.End,
        maxLines = 1,
        style = MaterialTheme.typography.titleMedium,
    )
}

@Composable
private fun ColumnScope.Playing(ui: SpeedRoundUiState, question: SpeedQuestion, onAnswer: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            stringResource(R.string.round_level, ui.level.toString()),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            stringResource(R.string.round_right, ui.right.toString()),
            Modifier.testTag("round_right"),
            style = MaterialTheme.typography.titleMedium,
        )
    }
    BoxWithConstraints(Modifier.weight(1f)) {
        val answersHeight = maxHeight * 0.7f
        Column {
            Box(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        musicText(question.chord.symbol),
                        Modifier.testTag("round_symbol").semantics { liveRegion = LiveRegionMode.Polite },
                        style = MaterialTheme.typography.displayLarge,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        stringResource(R.string.round_question),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            Column(
                Modifier
                    .heightIn(max = answersHeight)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                question.options.forEachIndexed { index, notes ->
                    OptionRow(
                        text = musicText(notes),
                        state = when {
                            ui.picked == null -> OptionState.IDLE
                            index == question.correct -> OptionState.RIGHT
                            index == ui.picked -> OptionState.WRONG
                            else -> OptionState.IDLE
                        },
                        enabled = ui.picked == null,
                        onClick = { onAnswer(index) },
                        modifier = Modifier.fillMaxWidth().testTag("option_$index"),
                    )
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.Ready(ui: SpeedRoundUiState, viewModel: SpeedRoundViewModel) {
    Page {
        Title(stringResource(R.string.round_title))
        Text(stringResource(R.string.round_description), style = MaterialTheme.typography.bodyLarge)
        Column {
            Text(stringResource(R.string.round_chords), style = MaterialTheme.typography.titleMedium)
            Text(
                ui.kinds.map { musicText(it.example.symbol) }.joinToString("  ·  "),
                Modifier.testTag("round_kinds"),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                stringResource(R.string.round_chords_source),
                Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (ui.best > 0) {
            Text(
                stringResource(R.string.round_best, ui.best.toString()),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
    MainButton(R.string.round_start, viewModel)
}

@Composable
private fun ColumnScope.Result(ui: SpeedRoundUiState, viewModel: SpeedRoundViewModel) {
    Page {
        Title(stringResource(if (ui.newRecord) R.string.round_new_record else R.string.round_finished))
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(20.dp)) {
                Text(
                    ui.right.toString(),
                    Modifier.clearAndSetSemantics {},
                    style = MaterialTheme.typography.displayLarge,
                )
                Text(
                    stringResource(R.string.round_result, ui.right.toString(), ui.level.toString()),
                    Modifier.testTag("round_result"),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
        if (ui.best > 0) {
            Text(
                stringResource(
                    if (ui.newRecord) R.string.round_previous_best else R.string.round_best,
                    ui.best.toString(),
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        val missed = ui.missed.distinct()
        if (missed.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.round_missed), style = MaterialTheme.typography.titleMedium)
                missed.forEach {
                    Text(
                        musicText(it.symbol) + ": " + musicText(SpeedQuestions.spell(it)),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }
    }
    MainButton(R.string.round_again, viewModel)
    TextButton(
        onClick = viewModel::close,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 8.dp),
    ) { Text(stringResource(R.string.lesson_back_home)) }
}

@Composable
private fun ColumnScope.Page(content: @Composable ColumnScope.() -> Unit) = Column(
    modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp),
    content = content,
)

@Composable
private fun Title(text: String) = Text(
    text,
    style = MaterialTheme.typography.headlineSmall,
    modifier = Modifier.semantics { heading() },
)

@Composable
private fun MainButton(text: Int, viewModel: SpeedRoundViewModel) {
    Button(
        onClick = { viewModel.start() },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .heightIn(min = 56.dp)
            .testTag("round_start"),
        shape = MaterialTheme.shapes.medium,
    ) {
        Text(
            stringResource(text),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
    }
}
