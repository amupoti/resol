package com.amupoti.resol.ui

import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.platform.app.InstrumentationRegistry
import com.amupoti.resol.audio.SoundPlayer
import com.amupoti.resol.audio.SoundStep
import com.amupoti.resol.data.LearningProgressRepository
import com.amupoti.resol.data.LearningProgressStore
import com.amupoti.resol.learning.ChoiceExercise
import com.amupoti.resol.learning.LearningProgress
import com.amupoti.resol.learning.LessonId
import com.amupoti.resol.learning.LessonSession
import com.amupoti.resol.learning.Modality
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SilentPlayer : SoundPlayer {
    override val blocked = MutableStateFlow(false)
    val requests = mutableListOf<List<SoundStep>>()
    override val playingStep = MutableStateFlow<Int?>(null)
    override fun play(steps: List<SoundStep>) {
        requests += steps
    }

    override fun stop() {
        playingStep.value = null
    }
}

/** Repository in a throwaway file: tests never touch the real progress. */
fun temporaryRepository(initial: LearningProgress = LearningProgress()): LearningProgressRepository {
    val directory = InstrumentationRegistry.getInstrumentation().targetContext.cacheDir
    val file = File.createTempFile("progress", ".json", directory).apply { delete() }
    return LearningProgressRepository(LearningProgressStore(file)) { it.run() }
        .apply { update { initial } }
}

class EarExerciseTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun keysStayHiddenUntilTheAnswerIsRight() {
        val fresh = LessonSession.start(LessonId.A02, 11)
        val index = fresh.lesson.activities.indexOfFirst { it is ChoiceExercise && it.sound != null }
        val exercise = fresh.lesson.activities[index] as ChoiceExercise
        val repository = temporaryRepository(LearningProgress(session = fresh.copy(index = index).save()))
        val player = SilentPlayer()
        val viewModel = LessonViewModel(player, repository)
        viewModel.open(LessonId.A02)
        rule.setContent {
            val ui by viewModel.state.collectAsStateWithLifecycle()
            ui?.let { LessonScreen(it, viewModel) {} }
        }

        assertEquals("nothing sounds by itself", 0, player.requests.size)
        rule.onNodeWithTag("piano").assertDoesNotExist()
        rule.onNodeWithTag("listen_chord").performClick()
        assertEquals(1, player.requests.size)

        val wrong = (exercise.correct + 1) % exercise.options.size
        rule.onNodeWithTag("option_$wrong").performScrollTo().performClick()
        rule.onNodeWithTag("primary").performClick()
        rule.onNodeWithTag("piano").assertDoesNotExist()

        rule.onNodeWithTag("option_${exercise.correct}").performScrollTo().performClick()
        rule.onNodeWithTag("primary").performClick()
        rule.onNodeWithTag("piano").assertExists()
        val skills = repository.progress.value.skills
        assertEquals(setOf(LearningProgress.skillKey(exercise.concept, Modality.EAR)), skills.keys)
    }
}
