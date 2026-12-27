package com.amupoti.resol.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * One key for each part, filled from 0 to 1. It is only drawn: the same progress has to be
 * written next to it for whoever cannot see it.
 */
@Composable
fun StepBar(
    parts: List<Float>,
    modifier: Modifier = Modifier,
    full: Color = MaterialTheme.colorScheme.onSurface,
    halfway: Color = MaterialTheme.colorScheme.secondaryContainer,
    track: Color = MaterialTheme.colorScheme.outlineVariant,
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        parts.forEach { part ->
            Box(
                Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(bottomStart = 3.dp, bottomEnd = 3.dp))
                    .background(track),
            ) {
                if (part > 0f) {
                    Box(
                        Modifier.fillMaxWidth(part).fillMaxHeight()
                            .background(if (part >= 1f) full else halfway),
                    )
                }
            }
        }
    }
}
