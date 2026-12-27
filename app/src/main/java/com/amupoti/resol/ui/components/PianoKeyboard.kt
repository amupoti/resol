package com.amupoti.resol.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.amupoti.resol.R
import com.amupoti.resol.ui.Ink
import com.amupoti.resol.ui.Lit
import com.amupoti.resol.ui.musicText

enum class KeyMark { TONE, SELECTED, EXTRA, MISSING }

data class MarkedKey(val mark: KeyMark, val name: String)

/**
 * With [onToggle] the keys are answers: full touch width and horizontal scrolling.
 * Without it the keyboard is a demonstration that always fits on the screen.
 */
@Composable
fun PianoKeyboard(
    range: IntRange,
    marks: Map<Int, MarkedKey>,
    modifier: Modifier = Modifier,
    onToggle: ((Int) -> Unit)? = null,
    keyHeight: Dp = KEY_HEIGHT,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val whites = PianoLayout.whiteKeys(range)
        val whiteWidth =
            if (onToggle != null) ANSWER_KEY else minOf(maxWidth / whites.size, ANSWER_KEY)
        val blackWidth = whiteWidth * 0.68f
        val bodyWidth = minOf(maxWidth, whiteWidth * whites.size)
        val scroll = rememberScrollState()
        val firstMark = marks.keys.minOrNull()
        val keyPx = with(LocalDensity.current) { whiteWidth.toPx() }
        if (onToggle == null) {
            LaunchedEffect(firstMark, range) {
                if (firstMark != null) {
                    scroll.scrollTo(
                        ((PianoLayout.whitesBefore(firstMark, range) - 1) * keyPx).toInt()
                            .coerceAtLeast(0),
                    )
                }
            }
        }
        Column(Modifier.clip(MaterialTheme.shapes.small)) {
            Box(Modifier.width(bodyWidth).height(10.dp).background(BODY))
            Box(
                Modifier
                    .horizontalScroll(scroll)
                    .width(whiteWidth * whites.size)
                    .height(keyHeight)
                    .testTag("piano"),
            ) {
                whites.forEachIndexed { index, midi ->
                    Key(midi, marks[midi], whiteWidth, keyHeight, index * whiteWidth, false, onToggle)
                }
                range.filterNot(PianoLayout::isWhite).forEach { midi ->
                    val x = PianoLayout.whitesBefore(midi, range) * whiteWidth - blackWidth / 2
                    Key(midi, marks[midi], blackWidth, keyHeight * 0.62f, x, true, onToggle)
                }
            }
        }
    }
}

@Composable
private fun Key(
    midi: Int,
    marked: MarkedKey?,
    width: Dp,
    height: Dp,
    x: Dp,
    black: Boolean,
    onToggle: ((Int) -> Unit)?,
) {
    val name = musicText(marked?.name ?: PianoLayout.neutralName(midi))
    val state = when (marked?.mark) {
        KeyMark.TONE -> stringResource(R.string.key_in_chord)
        KeyMark.SELECTED -> stringResource(R.string.key_selected)
        KeyMark.EXTRA -> stringResource(R.string.key_extra)
        KeyMark.MISSING -> stringResource(R.string.key_missing)
        null -> null
    }
    val octaveName = stringResource(R.string.key_description, name, midi / 12 - 1)
    val shape = RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp)
    val description = Modifier.semantics {
        contentDescription = octaveName
        if (state != null) stateDescription = state
    }
    val interaction = when {
        onToggle != null -> description.toggleable(
            value = marked != null,
            role = Role.Checkbox,
            onValueChange = { onToggle(midi) },
        )
        // Unmarked keys of a demonstration are only decoration for a screen reader.
        marked == null -> Modifier.clearAndSetSemantics {}
        else -> description
    }
    val background by animateColorAsState(
        when (marked?.mark) {
            KeyMark.TONE, KeyMark.SELECTED -> Lit
            KeyMark.EXTRA -> WRONG
            KeyMark.MISSING, null -> if (black) Ink else Color.White
        },
        label = "key",
    )
    Box(
        Modifier
            .offset(x = x)
            .size(width, height)
            .testTag("key_$midi")
            .clip(shape)
            .background(background)
            .border(1.dp, if (black) Ink else Color(0xFF8B8F9B), shape)
            .then(interaction),
        contentAlignment = Alignment.BottomCenter,
    ) {
        if (marked != null) KeyName(marked, minOf(width - 2.dp, 40.dp), black)
    }
}

/** Colour is never the only signal: a lit key also has its name, and a wrong one a cross. */
@Composable
private fun KeyName(marked: MarkedKey, size: Dp, black: Boolean) {
    val color = when (marked.mark) {
        KeyMark.TONE, KeyMark.SELECTED -> Ink
        KeyMark.EXTRA -> Color.White
        KeyMark.MISSING -> if (black) Color.White else Ink
    }
    val prefix = when (marked.mark) {
        KeyMark.EXTRA -> "✕\n"
        KeyMark.MISSING -> "+\n"
        else -> ""
    }
    // Neutral names such as A#/Bb do not fit in one line of a key.
    val label = prefix + musicText(marked.name).replace("/", "\n")
    val fontSize = with(LocalDensity.current) {
        val factor = when (label.lines().maxOf { it.length }) {
            0, 1, 2 -> 0.46f
            3 -> 0.42f
            else -> 0.34f
        }
        (size * factor).toSp()
    }
    Text(
        text = label,
        modifier = Modifier.padding(bottom = 10.dp).clearAndSetSemantics {},
        color = color,
        fontSize = fontSize,
        lineHeight = fontSize * 1.1f,
        fontWeight = FontWeight.Black,
        textAlign = TextAlign.Center,
        softWrap = false,
    )
}

private val WRONG = Color(0xFFC3301C)
private val BODY = Color(0xFF2B2E37)
private val ANSWER_KEY = 48.dp
private val KEY_HEIGHT = 168.dp

/** Shorter keys, to leave room for the question they go with. */
val SHORT_KEYS = 116.dp
