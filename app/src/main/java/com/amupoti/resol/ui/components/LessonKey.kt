package com.amupoti.resol.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.amupoti.resol.R
import com.amupoti.resol.learning.Halfway
import com.amupoti.resol.learning.LessonInfo
import com.amupoti.resol.learning.LessonProgress
import com.amupoti.resol.ui.Ink
import com.amupoti.resol.ui.Lit
import com.amupoti.resol.ui.musicResource

/** A black key follows every white one except E and B, starting from C. */
private fun blackAfter(index: Int) = index % 7 != 2 && index % 7 != 6

/** A lesson as one white key of a keyboard that is seen from its side. */
@Composable
fun LessonKey(
    info: LessonInfo,
    index: Int,
    last: Boolean,
    /** The last time it was finished, if ever. */
    done: LessonProgress?,
    halfway: Halfway?,
    /** The next one to play. */
    lit: Boolean,
    onOpen: () -> Unit,
    onOpenEar: (() -> Unit)?,
    canListen: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val gap = colors.outlineVariant
    val content = if (lit) Ink else colors.onSurface
    Row(
        Modifier
            .fillMaxWidth()
            .padding(end = 16.dp)
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp))
            .background(if (lit) Lit else colors.surfaceContainerLow)
            .drawBehind {
                if (!last) {
                    drawRect(gap, Offset(0f, size.height - 1.dp.toPx()), Size(size.width, 1.dp.toPx()))
                }
                // Each half belongs to one row; the clip cuts the rest.
                val half = BLACK_HEIGHT.toPx() / 2
                val key = Size(BLACK_WIDTH.toPx() + half, half * 2)
                val corner = CornerRadius(5.dp.toPx())
                if (index > 0 && blackAfter(index - 1)) {
                    drawRoundRect(Ink, Offset(-half, -half), key, corner)
                }
                if (!last && blackAfter(index)) {
                    drawRoundRect(Ink, Offset(-half, size.height - half), key, corner)
                }
            }
            .clickable(onClick = onOpen)
            .testTag("open_${info.id}")
            .padding(start = BLACK_WIDTH + 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 8.dp)) {
            Text(musicResource(info.name), color = content, style = MaterialTheme.typography.titleMedium)
            if (done == null && halfway == null && !lit) {
                Text(musicResource(info.goal), color = content, style = MaterialTheme.typography.bodyMedium)
            }
            if (done != null && done.lastExercises > 0) {
                Text(
                    stringResource(
                        R.string.lesson_first_try, done.lastFirstTry.toString(), done.lastExercises.toString(),
                    ),
                    color = content,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            if (halfway != null) {
                Text(
                    stringResource(R.string.lesson_progress, halfway.step.toString(), halfway.total.toString()),
                    color = content,
                    style = MaterialTheme.typography.bodyMedium,
                )
                StepBar(
                    List(halfway.total) { if (it < halfway.step - 1) 1f else 0f },
                    Modifier.padding(top = 6.dp).testTag("halfway_${info.id}"),
                    full = content,
                    track = if (lit) Ink.copy(alpha = 0.25f) else colors.outlineVariant,
                )
            }
            if (onOpenEar != null) {
                OutlinedButton(
                    onClick = onOpenEar,
                    enabled = canListen,
                    modifier = Modifier.padding(top = 4.dp).testTag("ear_${info.id}"),
                ) { Text(stringResource(R.string.lesson_practice_ear)) }
            }
        }
        if (done != null) {
            Icon(
                Icons.Rounded.Check,
                stringResource(R.string.lesson_completed),
                Modifier.size(28.dp).clip(CircleShape).background(Lit).padding(5.dp),
                tint = Ink,
            )
        } else {
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = content,
            )
        }
    }
}

private val BLACK_WIDTH = 60.dp
private val BLACK_HEIGHT = 30.dp
