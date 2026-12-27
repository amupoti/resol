package com.marcel.harmoningo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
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
        FilledTonalButton(
            onClick = { onPlay(NoteSynthesizer.chord(notes)) },
            modifier = Modifier.heightIn(min = 48.dp).testTag("listen_chord"),
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
            Text(stringResource(R.string.listen_chord))
        }
        OutlinedButton(
            onClick = { onPlay(NoteSynthesizer.arpeggio(notes)) },
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.listen_notes))
        }
    }
}
