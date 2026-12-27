package com.marcel.harmoningo.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import com.marcel.harmoningo.learning.Label

private const val OPEN = '\uE000'
private const val CLOSE = '\uE001'

/** Room around the highlighted text where the line cannot break. */
private const val EDGE = '\u202F'

/** A question whose chords, notes and numerals are lit, because they are what to look at. */
@Composable
fun Label.highlighted(): AnnotatedString {
    if (this !is Label.Res) return AnnotatedString(resolve())
    val shown = args.map { if (it is Label.Raw) "$OPEN${it.resolve()}$CLOSE" else it.resolve() }
    val text = LocalNoteNaming.current.fill(stringResource(id, *shown.toTypedArray()))
    val lit = SpanStyle(
        color = MaterialTheme.colorScheme.onSecondaryContainer,
        background = MaterialTheme.colorScheme.secondaryContainer,
        fontWeight = FontWeight.Black,
    )
    return buildAnnotatedString {
        text.split(OPEN).forEachIndexed { index, part ->
            if (index > 0) withStyle(lit) { append("$EDGE${part.substringBefore(CLOSE)}$EDGE") }
            append(if (index > 0) part.substringAfter(CLOSE) else part)
        }
    }
}
