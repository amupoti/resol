package com.marcel.harmoningo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.marcel.harmoningo.R
import com.marcel.harmoningo.audio.ProgressionTimeline
import com.marcel.harmoningo.audio.SoundStep
import com.marcel.harmoningo.learning.Progression
import com.marcel.harmoningo.music.Voicing
import com.marcel.harmoningo.ui.musicText

/**
 * Chords of a key in order. The keyboard shows the chord that is sounding or, in
 * silence, the last one touched. Until [solved], the numerals and the hidden chord
 * are left out because they could be the answer.
 */
@Composable
fun ProgressionView(
    progression: Progression,
    solved: Boolean,
    playingStep: Int?,
    onPlay: (List<SoundStep>) -> Unit,
    onStop: () -> Unit,
) {
    val visible = if (solved) progression.chords else progression.visibleChords
    val voices = remember(visible) { Voicing.progression(visible) }
    var selected by remember(progression) { mutableIntStateOf(progression.focus ?: 0) }
    LaunchedEffect(playingStep) { if (playingStep != null) selected = playingStep }
    val shown = selected.coerceIn(visible.indices)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            stringResource(R.string.progression_key, musicText(progression.key.tonic.toString())),
            style = MaterialTheme.typography.titleMedium,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            visible.forEachIndexed { index, chord ->
                val numeral = progression.key.roman(chord)
                    .takeIf { solved || progression.showNumerals }
                ChordChip(
                    symbol = musicText(chord.symbol),
                    numeral = numeral,
                    selected = index == shown,
                    modifier = Modifier.testTag("chord_$index"),
                    onClick = {
                        onStop()
                        selected = index
                    },
                )
            }
            if (visible.size < progression.chords.size) ChordChip("?", null, false, Modifier, null)
        }
        val bassFirst = voices[shown]
        val marks = bassFirst.associate { it.midi to MarkedKey(KeyMark.TONE, it.name.toString()) }
        PianoKeyboard(Voicing.RANGE, marks)
        Text(
            stringResource(
                R.string.progression_notes,
                musicText(visible[shown].symbol),
                musicText(bassFirst.joinToString(" ") { it.name.toString() }),
            ),
            style = MaterialTheme.typography.bodyLarge,
        )
        FilledTonalButton(
            onClick = {
                if (playingStep == null) onPlay(ProgressionTimeline.steps(visible)) else onStop()
            },
            modifier = Modifier.heightIn(min = 48.dp).testTag("play_progression"),
        ) {
            Icon(
                if (playingStep == null) Icons.Rounded.PlayArrow else Icons.Rounded.Close,
                contentDescription = null,
            )
            Text(
                stringResource(
                    if (playingStep == null) R.string.progression_play else R.string.progression_stop,
                ),
            )
        }
    }
}

@Composable
private fun ChordChip(
    symbol: String,
    numeral: String?,
    selected: Boolean,
    modifier: Modifier,
    onClick: (() -> Unit)?,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .widthIn(min = 56.dp)
            .heightIn(min = 52.dp)
            .selectable(
                selected = selected,
                enabled = onClick != null,
                role = Role.Tab,
                onClick = onClick ?: {},
            ),
        shape = MaterialTheme.shapes.small,
        color = if (selected) colors.primary else colors.surfaceContainerLow,
        contentColor = if (selected) colors.onPrimary else colors.onSurface,
        border = BorderStroke(1.dp, if (selected) colors.primary else colors.outline),
    ) {
        Column(
            Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(symbol, style = MaterialTheme.typography.titleMedium)
            if (numeral != null) Text(numeral, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
