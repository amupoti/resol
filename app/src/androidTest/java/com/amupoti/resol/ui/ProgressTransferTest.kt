package com.amupoti.resol.ui

import android.net.Uri
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.core.app.ActivityOptionsCompat
import androidx.test.platform.app.InstrumentationRegistry
import com.amupoti.resol.R
import com.amupoti.resol.data.LearningProgressRepository
import com.amupoti.resol.learning.LearningProgress
import com.amupoti.resol.learning.LessonProgress
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** The system file picker is replaced: it always answers with the same file. */
class ProgressTransferTest {
    @get:Rule
    val rule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val file = File.createTempFile("export", ".json", context.cacheDir)
    private val offered = mutableListOf<Any?>()

    private fun show(repository: LearningProgressRepository) {
        val owner = object : ActivityResultRegistryOwner {
            override val activityResultRegistry = object : ActivityResultRegistry() {
                override fun <I, O> onLaunch(
                    requestCode: Int,
                    contract: ActivityResultContract<I, O>,
                    input: I,
                    options: ActivityOptionsCompat?,
                ) {
                    if (contract is CreateDocument) offered += input
                    dispatchResult(requestCode, Uri.fromFile(file))
                }
            }
        }
        rule.setContent {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides owner) {
                ProgressTransfer(repository)
            }
        }
    }

    private fun message(id: Int) {
        rule.waitUntil(5_000) { rule.onAllNodesWithTag("transfer_message").fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithTag("transfer_message").assertTextEquals(context.getString(id))
    }

    private val some = LearningProgress(lessons = mapOf("A01" to LessonProgress(2), "K07" to LessonProgress(1)))

    @Test
    fun whatIsExportedCanBeImportedLater() {
        file.writeText("x".repeat(9_000))
        val repository = temporaryRepository(some)
        show(repository)
        rule.onNodeWithTag("export").performClick()
        message(R.string.progress_exported)
        assertTrue("${offered.single()}".matches(Regex("resol-\\d{4}-\\d\\d-\\d\\d\\.json")))

        rule.runOnIdle { repository.update { LearningProgress() } }
        rule.onNodeWithTag("import").performClick()
        rule.waitUntil(5_000) { rule.onAllNodesWithTag("confirm_import").fetchSemanticsNodes().isNotEmpty() }
        assertEquals("nothing changes before confirming", LearningProgress(), repository.progress.value)
        rule.onNodeWithTag("confirm_import").performClick()
        message(R.string.progress_imported)
        assertEquals(some, repository.progress.value)
    }

    @Test
    fun anotherFileIsRejectedAndTheProgressStays() {
        file.writeText("{\"name\":\"something else\"}")
        val repository = temporaryRepository(some)
        show(repository)
        rule.onNodeWithTag("import").performClick()
        message(R.string.progress_import_failed)
        assertEquals(some, repository.progress.value)
    }
}
