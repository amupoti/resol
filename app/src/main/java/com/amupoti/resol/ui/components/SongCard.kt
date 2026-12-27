package com.amupoti.resol.ui.components

import android.content.ActivityNotFoundException
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.amupoti.resol.R
import com.amupoti.resol.learning.Song

/** Which song the chords are from. The link opens outside the app, and [onOpen] silences it first. */
@Composable
fun SongCard(song: Song, onOpen: () -> Unit) {
    val links = LocalUriHandler.current
    val description = stringResource(R.string.song_listen, song.title)
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(song.title, style = MaterialTheme.typography.titleMedium)
            Text(
                "${song.artist} · ${stringResource(song.part)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
        OutlinedButton(
            onClick = {
                onOpen()
                try {
                    links.openUri(song.url)
                } catch (_: IllegalArgumentException) {
                    // No browser and no YouTube: the exercise works without the link.
                } catch (_: ActivityNotFoundException) {
                }
            },
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("song_link")
                .semantics { contentDescription = description },
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
        ) { Text("YouTube") }
    }
}
