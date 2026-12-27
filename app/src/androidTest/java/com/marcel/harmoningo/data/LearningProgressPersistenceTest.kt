package com.marcel.harmoningo.data

import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.marcel.harmoningo.HarmoningoApplication
import com.marcel.harmoningo.MainActivity
import com.marcel.harmoningo.learning.LearningProgress
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class LearningProgressPersistenceTest {
    @get:Rule
    val rule = createEmptyComposeRule()

    private val app = InstrumentationRegistry.getInstrumentation().targetContext
        .applicationContext as HarmoningoApplication

    @Before
    fun clean() = app.progressRepository.update { LearningProgress() }

    @Test
    fun answersSurviveRotationAndAreOnDisk() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            rule.onNodeWithTag("recommended").performScrollTo().performClick()
            rule.onNodeWithTag("primary").performClick()
            rule.onNodeWithTag("option_0").performClick()
            rule.onNodeWithTag("primary").performClick()
            scenario.recreate()
            rule.onNodeWithTag("option_0").assertExists()

            val memory = app.progressRepository.progress.value
            assertNotNull(memory.session)
            assertEquals(1, memory.skills.values.single().attempts)
            scenario.moveToState(Lifecycle.State.CREATED)
            rule.waitForIdle()
            Thread.sleep(300)
            val disk = LearningProgressStore(File(app.filesDir, "learning_progress.json")).load()
            assertEquals(memory, disk.progress)
            // Closing a stopped activity makes ActivityScenario wait for its 45 s limit.
            scenario.moveToState(Lifecycle.State.RESUMED)
        }
    }
}
