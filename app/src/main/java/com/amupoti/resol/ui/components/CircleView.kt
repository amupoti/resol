package com.amupoti.resol.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.amupoti.resol.R
import com.amupoti.resol.learning.CirclePrompt
import com.amupoti.resol.music.Chord
import com.amupoti.resol.music.ChordBuilder
import com.amupoti.resol.music.CircleOfFifths
import com.amupoti.resol.music.Note
import com.amupoti.resol.music.TonalContext
import com.amupoti.resol.ui.musicText
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val NODE = 52.dp

/** The circle in a question. Only to look at: the answers are the usual options below. */
@Composable
fun CircleOfFifthsPrompt(prompt: CirclePrompt, solved: Boolean) {
    // Smaller than in an explanation, so that the answers fit below it.
    Circle(Modifier.widthIn(max = 276.dp)) { position ->
        val missing = position == prompt.hidden && !solved
        val lit = position in prompt.lit || (position == prompt.hidden && solved)
        val description = if (missing) {
            stringResource(R.string.circle_missing)
        } else {
            musicText(CircleOfFifths.LABELS[position])
        }
        CircleKey(
            text = if (missing) "?" else label(position),
            lit = lit,
            modifier = Modifier.clearAndSetSemantics { contentDescription = description },
        )
    }
}

/** The circle in an explanation: touching a key lights it, names its notes and plays it. */
@Composable
fun CircleOfFifthsExplorer(onPlay: (List<Note>) -> Unit) {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val key = TonalContext(CircleOfFifths.KEYS[selected])
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Circle(Modifier.selectableGroup()) { position ->
            val description = musicText(CircleOfFifths.LABELS[position])
            CircleKey(
                text = label(position),
                lit = position == selected,
                modifier = Modifier
                    .testTag("circle_$position")
                    .semantics { contentDescription = description }
                    .selectable(position == selected, role = Role.Tab) {
                        selected = position
                        val chord: Chord = TonalContext(CircleOfFifths.KEYS[position]).triad(1)
                        onPlay(ChordBuilder.build(chord).map { it.note })
                    },
            )
        }
        Text(
            stringResource(
                R.string.circle_key,
                musicText(key.tonic.toString()), musicText(key.relative.tonic.toString()),
            ),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.testTag("circle_key"),
        )
        Text(musicText(key.scale.joinToString("  ")), style = MaterialTheme.typography.bodyLarge)
        Text(
            stringResource(R.string.circle_help),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
    }
}

/** Two names for one key go on two lines. */
@Composable
private fun label(position: Int): String = musicText(CircleOfFifths.LABELS[position]).replace("/", "\n")

@Composable
private fun CircleKey(text: String, lit: Boolean, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val content = if (lit) colors.onSecondaryContainer else colors.onSurface
    Surface(
        modifier = Modifier.size(NODE),
        shape = CircleShape,
        color = if (lit) colors.secondaryContainer else colors.surfaceContainerLow,
        contentColor = content,
        border = BorderStroke(if (lit) 2.dp else 1.dp, if (lit) content else colors.outline),
    ) {
        Box(modifier.size(NODE), contentAlignment = Alignment.Center) {
            // The ring has no room to grow; every name is also a normal, larger text elsewhere.
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(1.2f)),
            ) {
                Text(
                    text,
                    style = if ('\n' in text) {
                        MaterialTheme.typography.labelMedium
                    } else {
                        MaterialTheme.typography.titleMedium
                    },
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                )
            }
        }
    }
}

/** Twelve places like the hours of a clock, with C at the top. */
@Composable
private fun Circle(modifier: Modifier = Modifier, key: @Composable (Int) -> Unit) {
    val line = MaterialTheme.colorScheme.outlineVariant
    val name = stringResource(R.string.circle_description)
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Layout(
            content = { repeat(CircleOfFifths.KEYS.size) { key(it) } },
            modifier = modifier
                .widthIn(max = 340.dp)
                .semantics { contentDescription = name }
                .drawBehind {
                    drawCircle(line, (size.minDimension - NODE.toPx()) / 2, style = Stroke(2.dp.toPx()))
                },
        ) { measurables, constraints ->
            val placeables = measurables.map { it.measure(Constraints()) }
            val side = constraints.maxWidth
            layout(side, side) {
                placeables.forEachIndexed { index, placeable ->
                    val angle = 2 * PI * index / placeables.size - PI / 2
                    val radius = (side - placeable.width) / 2.0
                    placeable.place(
                        (side / 2.0 + radius * cos(angle) - placeable.width / 2.0).roundToInt(),
                        (side / 2.0 + radius * sin(angle) - placeable.height / 2.0).roundToInt(),
                    )
                }
            }
        }
    }
}
