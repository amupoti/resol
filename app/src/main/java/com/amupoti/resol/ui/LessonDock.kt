package com.amupoti.resol.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.amupoti.resol.R
import com.amupoti.resol.learning.Exercise
import com.amupoti.resol.learning.Feedback
import com.amupoti.resol.learning.Modality
import com.amupoti.resol.learning.RealPianoPractice

/** The hint or the correction, always in sight, next to the button that goes on. */
@Composable
internal fun LessonDock(
    ui: LessonUiState,
    viewModel: LessonViewModel,
    onExit: () -> Unit,
    messageHeight: Dp,
) {
    val colors = MaterialTheme.colorScheme
    val exercise = ui.session.current as? Exercise
    val feedback = ui.feedback
    val hint = exercise?.hint.takeIf { ui.hintShown && feedback == null }
    val (background, content) = when {
        feedback?.correct == true -> colors.tertiaryContainer to colors.onTertiaryContainer
        feedback != null -> colors.errorContainer to colors.onErrorContainer
        hint != null -> colors.surfaceContainerHigh to colors.onSurface
        else -> colors.background to colors.onBackground
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = background,
        contentColor = content,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
    ) {
        Column(Modifier.navigationBarsPadding()) {
            if (exercise != null && (feedback != null || hint != null)) {
                Column(
                    Modifier
                        .heightIn(max = messageHeight)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (feedback != null) FeedbackTitle(feedback.correct)
                    Text(
                        hint?.resolve() ?: correction(feedback!!, exercise),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            Actions(ui, viewModel, onExit)
        }
    }
}

@Composable
private fun FeedbackTitle(correct: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(if (correct) Icons.Rounded.Check else Icons.Rounded.Close, contentDescription = null)
        Text(
            stringResource(if (correct) R.string.lesson_correct else R.string.lesson_not_yet),
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

/** A wrong answer explains the difference without giving the solution away. */
@Composable
private fun correction(feedback: Feedback, exercise: Exercise): String =
    if (feedback.correct) {
        exercise.explanation.resolve()
    } else {
        listOfNotNull(feedback.detail, exercise.hint).map { it.resolve() }.joinToString("\n")
    }

@Composable
private fun Actions(ui: LessonUiState, viewModel: LessonViewModel, onExit: () -> Unit) {
    val session = ui.session
    val exercise = session.current as? Exercise
    val canSkip = exercise?.modality == Modality.EAR && !session.currentResult.solved
    val canHint = exercise != null && session.currentResult.attempts == 0 && !ui.hintShown
    val link = ButtonDefaults.textButtonColors(contentColor = LocalContentColor.current)
    val secondary: @Composable () -> Unit = {
        if (canSkip) {
            TextButton(
                onClick = { viewModel.skipEar() },
                modifier = Modifier.testTag("skip_ear"),
                colors = link,
            ) { Text(stringResource(R.string.lesson_skip_ear)) }
        }
        if (canHint) {
            TextButton(onClick = viewModel::showHint, colors = link) {
                Text(stringResource(R.string.lesson_hint))
            }
        }
    }
    val primary: @Composable (Modifier) -> Unit = { modifier ->
        val (text, action) = when {
            session.finished -> R.string.lesson_back_home to onExit
            session.current is RealPianoPractice -> R.string.lesson_skip to viewModel::next
            session.canContinue -> R.string.lesson_continue to viewModel::next
            ui.feedback != null -> R.string.lesson_retry to viewModel::retry
            else -> R.string.lesson_check to viewModel::check
        }
        Button(
            onClick = action,
            enabled = session.finished || session.canContinue || ui.answer != null,
            modifier = modifier.heightIn(min = 56.dp).testTag("primary"),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(
                stringResource(text),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
    val padding = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)
    if (ui.canPractice) {
        Column(padding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = { viewModel.practice() },
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("practice"),
                shape = MaterialTheme.shapes.medium,
                // The default grey looks like a disabled button.
                colors = ButtonDefaults.outlinedButtonColors(contentColor = LocalContentColor.current),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Text(
                    stringResource(R.string.lesson_practice),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }
            primary(Modifier.fillMaxWidth())
        }
        return
    }
    // Side by side the main button would be squeezed by long or enlarged texts.
    if ((canSkip && canHint) || LocalDensity.current.fontScale > 1.3f) {
        Column(padding) {
            FlowRow { secondary() }
            primary(Modifier.fillMaxWidth())
        }
    } else {
        Row(
            padding,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            secondary()
            primary(Modifier.weight(1f))
        }
    }
}
