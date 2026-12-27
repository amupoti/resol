package com.amupoti.resol.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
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
import com.amupoti.resol.R
import com.amupoti.resol.audio.ProgressionTimeline
import com.amupoti.resol.audio.SoundStep
import com.amupoti.resol.learning.Progression
import com.amupoti.resol.music.Voicing
import com.amupoti.resol.ui.musicText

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
        // Side by side when both fit; with large text the button goes below.
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                if (progression.hideKey && !solved) {
                    stringResource(R.string.progression_key_unknown)
                } else {
                    stringResource(
                        if (progression.key.minor) R.string.progression_key_minor else R.string.progression_key,
                        musicText(progression.key.tonic.toString()),
                    )
                },
                style = MaterialTheme.typography.titleMedium,
            )
            PlayButton(
                text = stringResource(
                    if (playingStep == null) R.string.progression_play else R.string.progression_stop,
                ),
                playing = playingStep != null,
                onClick = {
                    if (playingStep == null) onPlay(ProgressionTimeline.steps(visible)) else onStop()
                },
                modifier = Modifier.testTag("play_progression"),
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            visible.forEachIndexed { index, chord ->
                val numeral = progression.numeral(index)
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
        PianoKeyboard(remember(voices) { Voicing.rangeFor(voices) }, marks, keyHeight = SHORT_KEYS)
        Text(
            stringResource(
                R.string.progression_notes,
                musicText(visible[shown].symbol),
                musicText(bassFirst.joinToString(" ") { it.name.toString() }),
            ),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
internal fun ChordChip(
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
        color = if (selected) colors.secondaryContainer else colors.surfaceContainerLow,
        contentColor = if (selected) colors.onSecondaryContainer else colors.onSurface,
        border = BorderStroke(1.dp, if (selected) colors.onSecondaryContainer else colors.outline),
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
