package com.amupoti.resol.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amupoti.resol.learning.ChoiceExercise
import com.amupoti.resol.learning.HarmonizeExercise
import com.amupoti.resol.learning.LearningProgress
import com.amupoti.resol.learning.LessonId
import com.amupoti.resol.learning.LessonSession
import com.amupoti.resol.model.ThemePreference
import org.junit.Rule
import org.junit.Test

/** On a small phone every answer is in sight as soon as the question opens. */
class AnswersInSightTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun noAnswerNeedsScrolling() {
        // The longest questions: progressions, songs, the circle of fifths and harmonization.
        val exercises = listOf(LessonId.A02, LessonId.C05, LessonId.K01, LessonId.K07, LessonId.L02, LessonId.L04).flatMap { id ->
            val fresh = LessonSession.start(id, 3)
            fresh.lesson.activities.indices.map { fresh.copy(index = it) }
                .filter { it.current is ChoiceExercise || it.current is HarmonizeExercise }
        }
        val models = exercises.map { session ->
            LessonViewModel(SilentPlayer(), temporaryRepository(LearningProgress(session = session.save())))
                .apply { open(session.lesson.id!!) }
        }
        var shown by mutableIntStateOf(0)
        rule.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 720.dp))) {
                AppTheme(ThemePreference.LIGHT) {
                    key(shown) {
                        val ui by models[shown].state.collectAsStateWithLifecycle()
                        ui?.let { LessonScreen(it, models[shown]) {} }
                    }
                }
            }
        }
        exercises.forEachIndexed { index, session ->
            shown = index
            rule.waitForIdle()
            when (val exercise = session.current) {
                is ChoiceExercise -> exercise.options.indices.forEach {
                    rule.onNodeWithTag("option_$it").assertIsDisplayed()
                }
                is HarmonizeExercise -> exercise.offers.indices.forEach {
                    rule.onNodeWithTag("offer_$it").assertIsDisplayed()
                }
                else -> Unit
            }
            rule.onNodeWithTag("primary").assertIsDisplayed()
        }
    }
}
