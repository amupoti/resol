package com.amupoti.resol.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.amupoti.resol.R
import com.amupoti.resol.audio.ProgressionTimeline
import com.amupoti.resol.audio.SoundStep
import com.amupoti.resol.learning.HarmonizeExercise
import com.amupoti.resol.ui.musicText

/** The notes of a melody with a chord under each. */
@Composable
fun HarmonizeView(
    exercise: HarmonizeExercise,
    harmony: Map<Int, Int>,
    slot: Int,
    wrong: Set<Int>,
    solved: Boolean,
    playingStep: Int?,
    onSelect: (Int) -> Unit,
    onPlay: (List<SoundStep>) -> Unit,
    onStop: () -> Unit,
) {
    val chords = exercise.chords
    val chosen = exercise.melody.indices.map { harmony[it]?.let(chords::get) }
    SlotGrid(exercise.melody.size) { index, modifier ->
        val note = musicText("${exercise.melody[index].name}")
        val chord = chosen[index]?.let { musicText(it.symbol) }
        ChordSlot(
            top = note,
            bottom = chord ?: "?",
            description = if (chord == null) {
                stringResource(R.string.harmonize_slot_empty, "${index + 1}", note)
            } else {
                stringResource(R.string.harmonize_slot, "${index + 1}", note, chord)
            },
            state = when {
                playingStep != null -> if (playingStep == index) SlotState.LIT else SlotState.IDLE
                solved -> SlotState.RIGHT
                index in wrong -> SlotState.WRONG
                index == slot -> SlotState.LIT
                else -> SlotState.IDLE
            },
            enabled = !solved,
            selected = !solved && index == slot,
            onClick = { onSelect(index) },
            modifier = modifier.testTag("slot_$index"),
        )
    }
    PlayButton(
        text = stringResource(if (playingStep == null) R.string.harmonize_play else R.string.progression_stop),
        playing = playingStep != null,
        onClick = {
            if (playingStep == null) onPlay(ProgressionTimeline.harmonized(exercise.melody, chosen)) else onStop()
        },
        modifier = Modifier.testTag("play_harmony"),
    )
    if (solved) return
    Text(
        stringResource(R.string.harmonize_help),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.secondary,
    )
}

/** The chords to choose from; [chosen] is the one of the note being harmonized. */
@Composable
fun HarmonizeOffers(exercise: HarmonizeExercise, chosen: Int?, onPlace: (Int) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        exercise.chords.forEachIndexed { index, chord ->
            ChordChip(
                symbol = musicText(chord.symbol),
                numeral = exercise.offers[index],
                selected = chosen == index,
                modifier = Modifier.testTag("offer_$index"),
                onClick = { onPlace(index) },
            )
        }
    }
}

/** Places to fill in, in order, in as many rows as they need. */
@Composable
internal fun SlotGrid(count: Int, slot: @Composable (Int, Modifier) -> Unit) {
    val columns = when {
        LocalDensity.current.fontScale > 1.3f -> 2
        count > 4 -> 3
        else -> 4
    }
    FlowRow(
        Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = columns,
    ) { repeat(count) { slot(it, Modifier.weight(1f)) } }
}

internal enum class SlotState { IDLE, LIT, RIGHT, WRONG }

@Composable
internal fun ChordSlot(
    top: String,
    bottom: String,
    description: String,
    state: SlotState,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
    /** The one that gets the next chord, also when its colour says something else. */
    selected: Boolean = state == SlotState.LIT,
) {
    val colors = MaterialTheme.colorScheme
    val (background, content) = when (state) {
        SlotState.IDLE -> colors.surfaceContainerLow to colors.onSurface
        SlotState.LIT -> colors.secondaryContainer to colors.onSecondaryContainer
        SlotState.RIGHT -> colors.tertiaryContainer to colors.onTertiaryContainer
        SlotState.WRONG -> colors.errorContainer to colors.onErrorContainer
    }
    Surface(
        modifier = modifier
            .heightIn(min = 84.dp)
            .selectable(selected, enabled = enabled, role = Role.Tab, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = description },
        shape = MaterialTheme.shapes.medium,
        color = background,
        contentColor = content,
        border = BorderStroke(if (selected) 3.dp else 1.dp, if (state == SlotState.IDLE) colors.outline else content),
    ) {
        Column(
            Modifier.padding(horizontal = 4.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
        ) {
            Text(top, style = MaterialTheme.typography.headlineSmall)
            Text(bottom, style = MaterialTheme.typography.titleMedium)
        }
    }
}
