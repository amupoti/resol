package com.amupoti.resol.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amupoti.resol.R
import com.amupoti.resol.learning.Dictation
import com.amupoti.resol.learning.DictationStep
import com.amupoti.resol.ui.components.ChordChip
import com.amupoti.resol.ui.components.ChordSlot
import com.amupoti.resol.ui.components.PlayButton
import com.amupoti.resol.ui.components.SlotGrid
import com.amupoti.resol.ui.components.SlotState

/** Which chords to listen for, and then one dictation after another. */
@Composable
fun DictationScreen(ui: DictationUiState, viewModel: DictationViewModel) {
    BoxWithConstraints(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        val offersHeight = maxHeight * 0.4f
        Column {
            Row(
                Modifier.fillMaxWidth().padding(start = 4.dp, end = 20.dp, top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = viewModel::close) {
                    Icon(Icons.Rounded.Close, stringResource(R.string.dictation_exit))
                }
                if (ui.total > 0) {
                    Text(
                        stringResource(R.string.dictation_score, ui.right.toString(), ui.total.toString()),
                        Modifier.fillMaxWidth().testTag("dictation_score"),
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
            val dictation = ui.dictation
            if (dictation == null) {
                Ready(ui, viewModel)
            } else {
                Question(ui, dictation, viewModel)
                if (!ui.solved) {
                    HorizontalDivider()
                    Column(
                        Modifier
                            .heightIn(max = offersHeight)
                            .verticalScroll(rememberScrollState())
                            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 4.dp),
                    ) { Offers(ui, dictation, viewModel::place) }
                }
                Actions(ui, viewModel)
            }
        }
    }
}

@Composable
private fun ColumnScope.Ready(ui: DictationUiState, viewModel: DictationViewModel) {
    Page {
        Title(stringResource(R.string.dictation_title))
        Text(stringResource(R.string.dictation_description), style = MaterialTheme.typography.bodyLarge)
        Text(stringResource(R.string.dictation_choose), style = MaterialTheme.typography.titleMedium)
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ui.steps.forEach { step ->
                OptionRow(
                    text = name(step),
                    state = if (step == ui.step) OptionState.SELECTED else OptionState.IDLE,
                    enabled = true,
                    onClick = { viewModel.choose(step) },
                    modifier = Modifier.fillMaxWidth().testTag("step_$step"),
                )
            }
        }
        Text(
            stringResource(R.string.dictation_source),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    MainButton(R.string.dictation_start, enabled = true, viewModel::next)
}

@Composable
private fun name(step: DictationStep): String {
    val chords = step.offers.joinToString("  ")
    return if (step.minor) stringResource(R.string.dictation_minor, chords) else chords
}

@Composable
private fun ColumnScope.Question(ui: DictationUiState, dictation: Dictation, viewModel: DictationViewModel) {
    val playing by viewModel.playingStep.collectAsStateWithLifecycle()
    val blocked by viewModel.soundBlocked.collectAsStateWithLifecycle()
    val tonic = musicText(dictation.key.tonic.toString())
    fun sounding(sound: DictationSound) = playing != null && ui.sound == sound
    Page {
        if (blocked) Text(stringResource(R.string.sound_blocked), style = MaterialTheme.typography.bodyLarge)
        Title(
            stringResource(
                if (dictation.key.minor) R.string.progression_key_minor else R.string.progression_key, tonic,
            ),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PlayButton(
                stringResource(
                    if (sounding(DictationSound.DICTATION)) R.string.progression_stop else R.string.dictation_play,
                ),
                { viewModel.play(DictationSound.DICTATION) },
                Modifier.testTag("play_dictation"),
                playing = sounding(DictationSound.DICTATION),
            )
            PlayButton(
                stringResource(R.string.dictation_reference, tonic),
                { viewModel.play(DictationSound.REFERENCE) },
                Modifier.testTag("play_reference"),
                playing = sounding(DictationSound.REFERENCE),
            )
        }
        // The place of the chord that sounds is lit; which chord it is, never.
        val lit = playing?.minus(ui.lead)?.takeIf { it >= 0 && ui.sound != DictationSound.REFERENCE }
        SlotGrid(dictation.solution.size) { index, modifier ->
            val offer = ui.answer[index]
            val numeral = offer?.let(dictation.step.offers::get)
            val symbol = offer?.let { musicText(dictation.offers[it].symbol) }
            ChordSlot(
                top = numeral ?: "?",
                bottom = symbol ?: "",
                description = if (offer == null) {
                    stringResource(R.string.dictation_slot_empty, "${index + 1}")
                } else {
                    stringResource(R.string.dictation_slot, "${index + 1}", "$symbol, $numeral")
                },
                state = when {
                    lit != null -> if (lit == index) SlotState.LIT else SlotState.IDLE
                    ui.solved -> SlotState.RIGHT
                    index in ui.wrong -> SlotState.WRONG
                    index == ui.slot -> SlotState.LIT
                    else -> SlotState.IDLE
                },
                enabled = !ui.solved,
                selected = !ui.solved && index == ui.slot,
                onClick = { viewModel.selectSlot(index) },
                modifier = modifier.testTag("slot_$index"),
            )
        }
        Correction(ui)
        if (ui.wrong.isNotEmpty() && ui.complete) {
            PlayButton(
                stringResource(R.string.dictation_play_answer),
                { viewModel.play(DictationSound.ANSWER) },
                Modifier.testTag("play_answer"),
                playing = sounding(DictationSound.ANSWER),
            )
        }
    }
}

@Composable
private fun Correction(ui: DictationUiState) {
    val text = when {
        ui.shown -> stringResource(R.string.dictation_shown)
        ui.solved -> stringResource(R.string.dictation_solved)
        ui.wrong.isNotEmpty() -> stringResource(
            R.string.dictation_wrong, ui.wrong.sorted().joinToString(", ") { "${it + 1}" },
        )
        else -> stringResource(R.string.dictation_help)
    }
    val promotion = ui.promotedTo?.let { stringResource(R.string.dictation_promoted, name(it)) }
    Text(
        listOfNotNull(text, promotion).joinToString("\n\n"),
        Modifier.testTag("dictation_message").semantics { liveRegion = LiveRegionMode.Polite },
        style = MaterialTheme.typography.bodyLarge,
    )
}

@Composable
private fun Offers(ui: DictationUiState, dictation: Dictation, onPlace: (Int) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        dictation.offers.forEachIndexed { index, chord ->
            ChordChip(
                symbol = musicText(chord.symbol),
                numeral = dictation.step.offers[index],
                selected = ui.answer[ui.slot] == index,
                modifier = Modifier.testTag("offer_$index"),
                onClick = { onPlace(index) },
            )
        }
    }
}

@Composable
private fun Actions(ui: DictationUiState, viewModel: DictationViewModel) {
    if (ui.solved) {
        MainButton(R.string.dictation_next, enabled = true, viewModel::next)
        return
    }
    if (ui.attempts > 0) {
        TextButton(
            onClick = viewModel::showSolution,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).testTag("show_solution"),
        ) { Text(stringResource(R.string.dictation_show)) }
    }
    MainButton(R.string.dictation_check, enabled = ui.complete && ui.wrong.isEmpty(), viewModel::check)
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
private fun MainButton(text: Int, enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .heightIn(min = 56.dp)
            .testTag("dictation_main"),
        shape = MaterialTheme.shapes.medium,
    ) {
        Text(stringResource(text), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
    }
}
