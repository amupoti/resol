package com.amupoti.resol.data

import com.amupoti.resol.learning.ActivityResult
import com.amupoti.resol.learning.Concept
import com.amupoti.resol.learning.LearningProgress
import com.amupoti.resol.learning.Modality
import com.amupoti.resol.learning.Outcome
import com.amupoti.resol.learning.SavedSession
import java.io.File
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class LearningProgressRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val file by lazy { File(folder.root, "progress.json") }
    private fun repository() = LearningProgressRepository(LearningProgressStore(file)) { it.run() }

    private val session = SavedSession(
        "A02", 1, 42, 3, mapOf("tone7" to ActivityResult(2, false, true, true)), listOf("tone7:C7"),
    )

    @Test
    fun startsEmptyWithoutAFile() {
        assertEquals(LearningProgress(), repository().progress.value)
        assertFalse(file.exists())
    }

    @Test
    fun everyUpdateIsReadBackByANewProcess() {
        repository().update {
            it.recordAnswer(Concept.SEVENTHS, Modality.THEORY, Outcome.WRONG, LocalDate.of(2026, 1, 2))
                .copy(session = session)
        }
        val restored = repository().progress.value
        assertEquals(session, restored.session)
        assertEquals(1, restored.skill(Concept.SEVENTHS, Modality.THEORY)!!.attempts)
        assertEquals(listOf("progress.json"), folder.root.list()!!.toList())
    }

    @Test
    fun damagedFilesAreKeptAside() {
        for ((round, content) in listOf("{\"format\":1,\"less", "", "[]").withIndex()) {
            file.writeText(content)
            val repository = repository()
            assertTrue(repository.startedFromUnreadableFile)
            repository.update { it.copy(session = session) }
            assertEquals(content, File(folder.root, "progress.unreadable-${round + 1}.json").readText())
            assertFalse(repository().startedFromUnreadableFile)
        }
    }

    @Test
    fun aFileThatTheDiskDoesNotReturnIsNeverOverwritten() {
        // A folder in its place fails to be read as a file does on a broken disk.
        file.mkdir()
        File(file, "inside").writeText("old progress")
        val repository = repository()
        assertTrue(repository.startedFromUnreadableFile)
        repository.update { it.copy(session = session) }
        val kept = folder.root.walk().single { it.name == "inside" }
        assertEquals("old progress", kept.readText())
    }

    @Test
    fun aNewerFormatIsNotOverwritten() {
        file.writeText("""{"format":99,"lessons":{}}""")
        assertTrue(repository().startedFromUnreadableFile)
        assertTrue(File(folder.root, "progress.unreadable-1.json").readText().contains("99"))
    }

    @Test
    fun olderDocumentsAndUnknownFieldsAreAccepted() {
        file.writeText("""{"lessons":{"A02":{"timesCompleted":2}},"future":{"x":1}}""")
        val progress = repository().progress.value
        assertEquals(2, progress.lessons.getValue("A02").timesCompleted)
        assertEquals(null, progress.session)
    }

    @Test
    fun anInterruptedWriteLeavesTheLastGoodVersion() {
        repository().update { it.copy(session = session) }
        File(folder.root, "progress.json.tmp").writeText("{\"form")
        assertEquals(session, repository().progress.value.session)
    }

    @Test
    fun anExportIsReadBackEqual() {
        val repository = repository()
        repository.update {
            it.recordAnswer(Concept.BLUES, Modality.EAR, Outcome.CORRECT, LocalDate.of(2026, 1, 2)).copy(session = session)
        }
        assertEquals(repository.progress.value, repository.read(repository.export()))
    }

    @Test
    fun otherFilesAreNotTakenForAnExport() {
        val broken = listOf(
            "", "hello", "[]", "{}", "{\"name\":1}", repository().export().dropLast(3),
            repository().export().replace("\"format\":1", "\"format\":99"),
            """{"format":1,"skills":{"BLUES:EAR":{"level":-4}}}""",
        )
        broken.forEach { assertEquals(it, null, repository().read(it)) }
    }

    @Test
    fun aFailedSaveIsReportedAndKeepsTheStateInMemory() {
        val missing = File(folder.root, "missing/progress.json")
        val repository = LearningProgressRepository(LearningProgressStore(missing)) { it.run() }
        repository.update { it.copy(session = session) }
        assertTrue(repository.saveFailed.value)
        assertEquals(session, repository.progress.value.session)
    }
}
