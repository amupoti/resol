package com.marcel.harmoningo.ui

import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.marcel.harmoningo.learning.Concept
import com.marcel.harmoningo.learning.LearningProgress
import com.marcel.harmoningo.learning.Modality
import com.marcel.harmoningo.learning.Outcome
import com.marcel.harmoningo.learning.PracticeMode
import com.marcel.harmoningo.learning.SessionKind
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ReviewTest {
    @get:Rule
    val rule = createComposeRule()

    private val monday = LocalDate.of(2026, 12, 28)

    private fun show(today: LocalDate) {
        val repository = temporaryRepository(
            LearningProgress().recordAnswer(Concept.TRIADS, Modality.THEORY, Outcome.WRONG, monday),
        )
        val viewModel = LessonViewModel(SilentPlayer(), repository) { today }
        rule.setContent {
            val lesson by viewModel.state.collectAsStateWithLifecycle()
            val open = lesson
            if (open == null) {
                LearningHomeScreen(
                    repository, PracticeMode.SILENT, {}, { _, _ -> },
                    onOpenReview = { viewModel.openReview(PracticeMode.SILENT) },
                    today = { today },
                )
            } else {
                assertEquals(SessionKind.REVIEW, open.session.lesson.kind)
                LessonScreen(open, viewModel, viewModel::close)
            }
        }
    }

    @Test
    fun yesterdaysMistakeIsOfferedAndOpens() {
        show(monday.plusDays(1))
        rule.onNodeWithTag("review").assertIsDisplayed().performClick()
        rule.onNodeWithTag("primary").assertIsDisplayed()
    }

    @Test
    fun nothingIsOfferedWhenNothingIsDue() {
        show(monday)
        rule.onNodeWithTag("review").assertDoesNotExist()
        rule.onNodeWithTag("recommended").assertIsDisplayed()
    }
}
