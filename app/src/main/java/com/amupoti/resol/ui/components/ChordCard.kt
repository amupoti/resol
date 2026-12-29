package com.amupoti.resol.ui.components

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
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.amupoti.resol.model.ChordDisplay
import com.amupoti.resol.music.Chord
import com.amupoti.resol.music.ChordBuilder
import com.amupoti.resol.music.ChordTone
import com.amupoti.resol.ui.musicText

fun toneMarks(tones: List<ChordTone>): Map<Int, MarkedKey> =
    tones.associate { it.note.midi to MarkedKey(KeyMark.TONE, it.note.name.toString()) }

val LocalChordDisplay = staticCompositionLocalOf { ChordDisplay.BOTH }

/** Symbol, staff, keys, note names and formula of one chord, for the explanations. */
@Composable
fun ChordCard(
    chord: Chord,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {},
) {
    val tones = ChordBuilder.build(chord)
    val display = LocalChordDisplay.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(musicText(chord.symbol), style = MaterialTheme.typography.displayMedium)
            if (display.showsStaff) StaffView(tones.map { it.note })
            if (display.showsKeyboard) {
                PianoKeyboard(PianoLayout.rangeFor(tones.map { it.note.midi }), toneMarks(tones))
            }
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
