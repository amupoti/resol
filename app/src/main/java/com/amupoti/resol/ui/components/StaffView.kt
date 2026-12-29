package com.amupoti.resol.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.amupoti.resol.R
import com.amupoti.resol.music.Note
import com.amupoti.resol.ui.Ink
import com.amupoti.resol.ui.Lit
import com.amupoti.resol.ui.musicText

/**
 * One chord on a treble staff, with the name of each note at its height. The note names
 * are not in the description: whoever shows the staff also writes them as text.
 */
@Composable
fun StaffView(notes: List<Note>, modifier: Modifier = Modifier) {
    val heads = remember(notes) { StaffLayout.heads(notes) }
    val names = heads.map { musicText(it.note.name.toString()) }
    val description = stringResource(R.string.staff_description)
    val measurer = rememberTextMeasurer()
    val ink = MaterialTheme.colorScheme.onSurface
    val lines = MaterialTheme.colorScheme.outline
    // Steps from the bottom line to the edges: the clef always fits, and so do far notes.
    val top = maxOf(CLEF_TOP, heads.last().step + 2)
    val bottom = minOf(CLEF_BOTTOM, heads.first().step - 2)
    Canvas(
        modifier
            .widthIn(max = SPACE * 26)
            .fillMaxWidth()
            .height(SPACE * (top - bottom) / 2)
            .testTag("staff")
            .semantics { contentDescription = description },
    ) {
        val space = SPACE.toPx()
        fun y(step: Int) = (top - step) * space / 2
        val end = size.width - NAMES * space
        val headX = (CLEF_WIDTH * space + end) / 2

        StaffLayout.LINES.forEach { line(lines, 0f, end, y(it)) }
        clef(ink, Offset(1.7f * space, y(G_LINE)), space)
        heads.forEachIndexed { index, head ->
            val center = Offset(headX + head.column * HEAD_WIDTH * space, y(head.step))
            StaffLayout.ledgerLines(head.step).forEach {
                line(lines, center.x - space, center.x + space, y(it))
            }
            noteHead(center, space)
            head.accidentalColumn?.let {
                val x = headX - (1.5f + it * 1.2f) * space
                accidental(ink, head.note.name.accidental, Offset(x, center.y), space)
            }
            val name = measurer.measure(
                names[index],
                // The size of the drawing, not of the text: a name has to fit between two lines.
                TextStyle(ink, (space * 0.95f).toSp(), FontWeight.Black),
                softWrap = false,
            )
            val nameX = end + (0.5f + head.column * 2.6f) * space
            drawText(name, topLeft = Offset(nameX, center.y - name.size.height / 2f))
        }
    }
}

private fun DrawScope.line(color: Color, from: Float, to: Float, y: Float) =
    drawLine(color, Offset(from, y), Offset(to, y), 1.dp.toPx())

/** Lit like the keys of the piano, with a border that tells apart the notes that touch. */
private fun DrawScope.noteHead(center: Offset, space: Float) {
    val size = Size(HEAD_WIDTH * space, 0.9f * space)
    val corner = center - Offset(size.width / 2, size.height / 2)
    rotate(-15f, center) {
        drawOval(Lit, corner, size)
        drawOval(Ink, corner, size, style = Stroke(1.5f.dp.toPx()))
    }
}

private fun DrawScope.accidental(color: Color, value: Int, center: Offset, space: Float) {
    fun at(x: Float, y: Float) = center + Offset(x * space, -y * space)
    fun stroke(fromX: Float, fromY: Float, toX: Float, toY: Float, width: Float) =
        drawLine(color, at(fromX, fromY), at(toX, toY), width * space)

    fun flat(x: Float) {
        stroke(x, 1.7f, x, -0.55f, THIN)
        val bowl = Path().apply {
            val start = at(x, 0.35f)
            val low = at(x, -0.55f)
            val high = at(x + 0.75f, 0.85f)
            val side = at(x + 0.65f, -0.05f)
            moveTo(start.x, start.y)
            cubicTo(high.x, high.y, side.x, side.y, low.x, low.y)
        }
        drawPath(bowl, color, style = Stroke(0.18f * space))
    }
    when (value) {
        1 -> {
            stroke(-0.18f, -1.35f, -0.18f, 1.2f, THIN)
            stroke(0.18f, -1.2f, 0.18f, 1.35f, THIN)
            stroke(-0.45f, 0.3f, 0.45f, 0.55f, THICK)
            stroke(-0.45f, -0.55f, 0.45f, -0.3f, THICK)
        }
        2 -> {
            stroke(-0.4f, -0.4f, 0.4f, 0.4f, THICK)
            stroke(-0.4f, 0.4f, 0.4f, -0.4f, THICK)
        }
        -1 -> flat(-0.25f)
        -2 -> {
            flat(-0.5f)
            flat(0.05f)
        }
    }
}

private fun DrawScope.clef(color: Color, origin: Offset, space: Float) {
    fun at(point: ClefPoint) = origin + Offset(point.x * space, -point.y * space)
    CLEF.zipWithNext { from, to ->
        drawLine(color, at(from), at(to), (from.width + to.width) / 2 * space, StrokeCap.Round)
    }
    drawCircle(color, 0.27f * space, at(ClefPoint(-0.4f, -2f, 0f)))
}

/** In spaces of the staff, from the G line and with y upwards. [width] is that of the pen. */
private class ClefPoint(val x: Float, val y: Float, val width: Float)

/** The path of the pen, drawn here because not every phone has a font with the clef. */
private val CLEF: List<ClefPoint> = listOf(
    ClefPoint(0f, -0.55f, 0.10f), ClefPoint(-0.5f, -0.3f, 0.14f), ClefPoint(-0.55f, 0.25f, 0.18f),
    ClefPoint(0f, 0.72f, 0.24f), ClefPoint(0.7f, 0.45f, 0.24f), ClefPoint(0.95f, -0.15f, 0.20f),
    ClefPoint(0.65f, -0.8f, 0.15f), ClefPoint(-0.1f, -1.03f, 0.13f), ClefPoint(-0.95f, -0.75f, 0.20f),
    ClefPoint(-1.35f, 0.05f, 0.30f), ClefPoint(-1.1f, 0.95f, 0.30f), ClefPoint(-0.4f, 1.75f, 0.26f),
    ClefPoint(0.3f, 2.45f, 0.24f), ClefPoint(0.62f, 3.2f, 0.20f), ClefPoint(0.42f, 4.05f, 0.12f),
    ClefPoint(0.05f, 3.75f, 0.12f), ClefPoint(-0.15f, 2.9f, 0.13f), ClefPoint(0.05f, 1.4f, 0.13f),
    ClefPoint(0.32f, -0.6f, 0.13f), ClefPoint(0.5f, -1.7f, 0.13f), ClefPoint(0.2f, -2.45f, 0.13f),
    ClefPoint(-0.35f, -2.4f, 0.13f), ClefPoint(-0.6f, -2.0f, 0.10f),
).let(::smooth)

/** A curve through every point (Catmull-Rom). */
private fun smooth(points: List<ClefPoint>): List<ClefPoint> =
    points.indices.toList().dropLast(1).flatMap { i ->
        val before = points[maxOf(0, i - 1)]
        val from = points[i]
        val to = points[i + 1]
        val after = points[minOf(points.lastIndex, i + 2)]
        (0 until CURVE_STEPS).map { step ->
            val t = step / CURVE_STEPS.toFloat()
            fun mix(of: (ClefPoint) -> Float): Float {
                val (a, b, c, d) = listOf(of(before), of(from), of(to), of(after))
                return 0.5f * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t +
                    (3 * b - a - 3 * c + d) * t * t * t)
            }
            ClefPoint(mix(ClefPoint::x), mix(ClefPoint::y), mix(ClefPoint::width))
        }
    } + points.last()

private const val CURVE_STEPS = 8

/** Distance between two lines. */
private val SPACE = 14.dp
private const val G_LINE = 2
private const val CLEF_TOP = 11
private const val CLEF_BOTTOM = -4

/** In spaces of the staff. */
private const val CLEF_WIDTH = 3f
private const val HEAD_WIDTH = 1.25f
private const val NAMES = 5.2f
private const val THIN = 0.12f
private const val THICK = 0.24f
