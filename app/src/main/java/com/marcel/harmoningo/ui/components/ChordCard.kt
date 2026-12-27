package com.marcel.harmoningo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.marcel.harmoningo.music.Chord
import com.marcel.harmoningo.music.ChordBuilder
import com.marcel.harmoningo.music.ChordTone
import com.marcel.harmoningo.ui.musicText

fun toneMarks(tones: List<ChordTone>): Map<Int, MarkedKey> =
    tones.associate { it.note.midi to MarkedKey(KeyMark.TONE, it.note.name.toString()) }

/** Symbol, keys, note names and formula of one chord. */
@Composable
fun ChordCard(
    chord: Chord,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {},
) {
    val tones = ChordBuilder.build(chord)
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(musicText(chord.symbol), style = MaterialTheme.typography.headlineMedium)
            PianoKeyboard(PianoLayout.rangeFor(tones.map { it.note.midi }), toneMarks(tones))
            ToneRow(tones)
            actions()
        }
    }
}

@Composable
fun ToneRow(tones: List<ChordTone>, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        tones.forEach { tone ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(musicText(tone.note.name.toString()), style = MaterialTheme.typography.titleMedium)
                Text(
                    tone.interval.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }
}
