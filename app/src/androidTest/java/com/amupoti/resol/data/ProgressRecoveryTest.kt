package com.amupoti.resol.data

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.platform.app.InstrumentationRegistry
import com.amupoti.resol.R
import com.amupoti.resol.learning.Concept
import com.amupoti.resol.learning.LearningProgress
import com.amupoti.resol.learning.Modality
import com.amupoti.resol.learning.Outcome
import com.amupoti.resol.learning.PracticeMode
import com.amupoti.resol.ui.LearningHomeScreen
import java.io.File
import java.time.LocalDate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ProgressRecoveryTest {
    @get:Rule
    val rule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val folder = File(context.cacheDir, "recovery").apply {
        deleteRecursively()
        mkdirs()
    }
    private val file = File(folder, "progress.json")
    private fun repository() = LearningProgressRepository(LearningProgressStore(file)) { it.run() }

    @After
    fun clean() {
        folder.deleteRecursively()
    }

    @Test
    fun aDamagedFileIsKeptExplainedAndDoesNotStopTheLearning() {
        file.writeText("""{"format":1,"lessons":{"A01":""")
        val repository = repository()
        rule.setContent { LearningHomeScreen(repository, PracticeMode.SOUND, {}, { _, _ -> }, {}) }
        rule.onNodeWithText(context.getString(R.string.progress_unreadable)).assertIsDisplayed()
        rule.onNodeWithTag("recommended").assertIsDisplayed()
        assertEquals(1, folder.listFiles { f -> "unreadable" in f.name }!!.size)

        repository.update {
            it.recordAnswer(Concept.TRIADS, Modality.THEORY, Outcome.CORRECT, LocalDate.now())
        }
        assertEquals(repository.progress.value, repository().progress.value)
        assertEquals(1, folder.listFiles { f -> "unreadable" in f.name }!!.size)
    }

    @Test
    fun aHalfWrittenTemporaryFileIsIgnored() {
        val progress = LearningProgress()
            .recordAnswer(Concept.TRIADS, Modality.THEORY, Outcome.WRONG, LocalDate.now())
        repository().update { progress }
        File(folder, "progress.json.tmp").writeText("{\"form")
        assertEquals(progress, repository().progress.value)
    }
}
