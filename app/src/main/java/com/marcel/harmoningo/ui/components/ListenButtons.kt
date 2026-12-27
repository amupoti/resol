package com.marcel.harmoningo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.marcel.harmoningo.R
import com.marcel.harmoningo.audio.NoteSynthesizer
import com.marcel.harmoningo.audio.SoundStep
import com.marcel.harmoningo.music.Note

/** Sound only ever starts from one of these buttons. */
@Composable
fun ListenButtons(notes: List<Note>, onPlay: (List<SoundStep>) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PlayButton(
            text = stringResource(R.string.listen_chord),
            onClick = { onPlay(NoteSynthesizer.chord(notes)) },
            modifier = Modifier.testTag("listen_chord"),
        )
        OutlinedButton(
            onClick = { onPlay(NoteSynthesizer.arpeggio(notes)) },
            modifier = Modifier.heightIn(min = 48.dp),
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        ) {
            Text(stringResource(R.string.listen_notes))
        }
    }
}

@Composable
fun PlayButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    playing: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.filledTonalButtonColors(colors.surfaceContainerHigh, colors.onSurface),
        contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
    ) {
        Icon(if (playing) Icons.Rounded.Close else Icons.Rounded.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(text)
    }
}
