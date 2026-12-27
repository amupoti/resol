package com.marcel.harmoningo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.marcel.harmoningo.R
import com.marcel.harmoningo.ui.musicText

/** The same answer as the keyboard, with large buttons and without scrolling sideways. */
@Composable
fun NotePicker(range: IntRange, marks: Map<Int, MarkedKey>, onToggle: (Int) -> Unit) {
    // Enlarged names such as Do#/Reb need wider buttons.
    val columns = if (LocalDensity.current.fontScale > 1.3f) 3 else 4
    Column(Modifier.testTag("note_picker"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        range.groupBy { it / 12 - 1 }.forEach { (octave, midis) ->
            Text(
                stringResource(R.string.octave, octave.toString()),
                style = MaterialTheme.typography.titleMedium,
            )
            midis.chunked(columns).forEach { row ->
                Row(
                    Modifier.height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    row.forEach { midi ->
                        NoteButton(midi, octave, marks[midi], Modifier.weight(1f)) { onToggle(midi) }
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteButton(
    midi: Int,
    octave: Int,
    marked: MarkedKey?,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extra = marked?.mark == KeyMark.EXTRA
    val name = musicText(marked?.name ?: PianoLayout.neutralName(midi))
    val description = stringResource(R.string.key_description, name, octave)
    val (background, content) = when {
        extra -> colors.errorContainer to colors.onErrorContainer
        marked != null -> colors.secondaryContainer to colors.onSecondaryContainer
        else -> colors.surfaceContainerLow to colors.onSurface
    }
    Surface(
        selected = marked != null,
        onClick = onClick,
        modifier = modifier
            .fillMaxHeight()
            .heightIn(min = 52.dp)
            .testTag("note_$midi")
            .semantics { contentDescription = description },
        shape = MaterialTheme.shapes.small,
        color = background,
        contentColor = content,
        border = BorderStroke(if (marked != null) 2.dp else 1.dp, if (marked != null) content else colors.outline),
    ) {
        Box(Modifier.padding(horizontal = 4.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
            Text(
                if (extra) "✕ $name" else name,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}
