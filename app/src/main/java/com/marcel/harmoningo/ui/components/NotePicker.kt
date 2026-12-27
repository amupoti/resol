package com.marcel.harmoningo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.marcel.harmoningo.R
import com.marcel.harmoningo.ui.musicText

/** The same answer as the keyboard, with large buttons and without scrolling sideways. */
@Composable
fun NotePicker(range: IntRange, marks: Map<Int, MarkedKey>, onToggle: (Int) -> Unit) {
    Column(Modifier.testTag("note_picker"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        range.groupBy { it / 12 - 1 }.forEach { (octave, midis) ->
            Text(
                stringResource(R.string.octave, octave.toString()),
                style = MaterialTheme.typography.titleMedium,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                midis.forEach { midi ->
                    val marked = marks[midi]
                    val name = musicText(marked?.name ?: PianoLayout.neutralName(midi))
                    val description = stringResource(R.string.key_description, name, octave)
                    val prefix = if (marked?.mark == KeyMark.EXTRA) "✕ " else ""
                    FilterChip(
                        selected = marked != null,
                        onClick = { onToggle(midi) },
                        label = { Text(prefix + name) },
                        leadingIcon = if (marked != null && prefix.isEmpty()) {
                            { Icon(Icons.Rounded.Check, contentDescription = null) }
                        } else {
                            null
                        },
                        modifier = Modifier
                            .widthIn(min = 56.dp)
                            .heightIn(min = 48.dp)
                            .testTag("note_$midi")
                            .semantics { contentDescription = description },
                    )
                }
            }
        }
    }
}
