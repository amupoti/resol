package com.amupoti.resol.ui

import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.Locales
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.text.intl.LocaleList
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amupoti.resol.data.LearningProgressRepository
import com.amupoti.resol.learning.ChoiceExercise
import com.amupoti.resol.learning.Concept
import com.amupoti.resol.learning.Curriculum
import com.amupoti.resol.learning.Harmonization
import com.amupoti.resol.learning.HarmonizeExercise
import com.amupoti.resol.learning.KeysExercise
import com.amupoti.resol.learning.LessonId
import com.amupoti.resol.learning.Modality
import com.amupoti.resol.learning.PracticeMode
import com.amupoti.resol.learning.SessionKind
import com.amupoti.resol.music.ChordBuilder
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Whole lessons answered by touching the screen, with the real content. */
class LearningJourneyTest {
    @get:Rule
    val rule = createComposeRule()

    private var today = LocalDate.of(2026, 12, 28)
    private lateinit var repository: LearningProgressRepository
    private lateinit var viewModel: LessonViewModel

    private fun start(language: String, mode: PracticeMode) {
        repository = temporaryRepository()
        viewModel = LessonViewModel(SilentPlayer(), repository) { today }
        rule.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.Locales(LocaleList(language))) {
                val lesson by viewModel.state.collectAsStateWithLifecycle()
                val open = lesson
                if (open == null) {
                    LearningHomeScreen(
                        repository, mode, {}, { id, kind -> viewModel.open(id, mode, kind) },
                        onOpenReview = { viewModel.openReview(mode) },
                        today = { today },
                    )
                } else {
                    LessonScreen(open, viewModel, viewModel::close)
                }
            }
        }
    }

    private fun session() = rule.runOnIdle { viewModel.state.value!!.session }

    private fun tapPrimary() = rule.onNodeWithTag("primary").performClick()

    private fun tapOption(index: Int) =
        rule.onNodeWithTag("option_$index").performScrollTo().performClick()

    /** Goes on to the end; [mistake] makes the first choice question wrong once. */
    private fun answerEverything(mistake: Boolean = false, leave: Boolean = true) {
        var pending = mistake
        while (true) {
            val session = session()
            if (session.finished) break
            when (val activity = session.current) {
                is ChoiceExercise -> {
                    if (pending) {
                        tapOption((activity.correct + 1) % activity.options.size)
                        tapPrimary()
                        pending = false
                    }
                    tapOption(activity.correct)
                    tapPrimary()
                }
                is KeysExercise -> {
                    // Only the lowest note has to be in its place; the others go just above it.
                    val classes = ChordBuilder.build(activity.chord).map { it.note.pitchClass }
                    val bass = (60..71).first { it % 12 == classes[0] }
                    (listOf(bass) + classes.drop(1).map { tone -> (bass + 1..83).first { it % 12 == tone } }).forEach {
                        rule.onNodeWithTag("key_$it").performScrollTo().performClick()
                    }
                    tapPrimary()
                }
                is HarmonizeExercise -> {
                    Harmonization.solutions(activity).last().forEach {
                        rule.onNodeWithTag("offer_$it").performScrollTo().performClick()
                    }
                    tapPrimary()
                }
                else -> Unit
            }
            assertTrue("$session", session().canContinue)
            tapPrimary()
        }
        if (leave) tapPrimary()
    }

    private fun openLesson(id: LessonId) {
        val header = "route_${Curriculum.info(id).route}"
        rule.onNode(hasScrollAction()).performScrollToNode(hasTestTag(header))
        val state = rule.onNodeWithTag(header).fetchSemanticsNode().config[SemanticsProperties.StateDescription]
        if (state in setOf("Tancat", "Cerrado", "Collapsed")) rule.onNodeWithTag(header).performClick()
        rule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("open_$id"))
        rule.onNodeWithTag("open_$id").performClick()
        assertEquals(id, session().lesson.id)
    }

    @Test
    fun fromTheFirstChordToTheDominantOfTheDominant() {
        start("ca", PracticeMode.SILENT)
        val route = LessonId.entries.filter { it <= LessonId.A06 || it in LessonId.B01..LessonId.B05 }
        for (id in route) {
            openLesson(id)
            answerEverything(mistake = id == LessonId.B05)
        }
        val progress = repository.progress.value
        assertEquals(route.map { it.name }.toSet(), progress.lessons.keys)
        assertTrue(progress.skill(Concept.SECONDARY_DOMINANT, Modality.THEORY)!!.pendingMistake)
        assertTrue(progress.lesson(LessonId.B05)!!.earPending)
        assertTrue(progress.skills.keys.none { it.endsWith("EAR") })
    }

    /** The most varied lesson of each route: circle, inversions, pedals, ninths, changes of key. */
    @Test
    fun oneLessonOfEachAdvancedRoute() {
        start("en", PracticeMode.SOUND)
        val route = listOf(
            LessonId.C03, LessonId.D03, LessonId.E03, LessonId.F02, LessonId.G03,
            LessonId.H05, LessonId.I02, LessonId.J01, LessonId.K04, LessonId.J09, LessonId.K07,
        )
        for (id in route) {
            openLesson(id)
            answerEverything()
        }
        val progress = repository.progress.value
        assertEquals(route.map { it.name }.toSet(), progress.lessons.keys)
        assertTrue(progress.lessons.values.all { it.lastFirstTry == it.lastExercises && !it.earPending })
    }

    @Test
    fun anyLessonOpensWithoutCompletingTheOthers() {
        start("ca", PracticeMode.SILENT)
        for (id in LessonId.entries) {
            openLesson(id)
            rule.runOnIdle { viewModel.close() }
        }
    }

    @Test
    fun theHomeScreenShowsWhatIsDoneAndWhatIsHalfway() {
        start("ca", PracticeMode.SOUND)
        openLesson(LessonId.A01)
        answerEverything()
        openLesson(LessonId.A03)
        tapPrimary()
        val total = session().lesson.activities.size
        rule.runOnIdle { viewModel.close() }

        rule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("open_A01"))
        val exercises = repository.progress.value.lesson(LessonId.A01)!!.lastExercises
        rule.onNodeWithText("$exercises de $exercises a la primera").assertIsDisplayed()
        rule.onNodeWithText("1/10").assertExists()
        rule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("open_A03"))
        rule.onNode(hasTestTag("open_A03") and hasText("Pas 2 de $total")).assertIsDisplayed()
    }

    /** As many rounds as wanted; none of them counts as doing the lesson again. */
    @Test
    fun practiceGoesOnAfterALesson() {
        start("ca", PracticeMode.SOUND)
        openLesson(LessonId.A02)
        answerEverything(leave = false)
        val completed = repository.progress.value.lessons
        repeat(2) {
            rule.onNodeWithText("Continua practicant").assertIsDisplayed().performClick()
            assertEquals(SessionKind.PRACTICE, session().lesson.kind)
            assertEquals(LessonId.A02, session().lesson.id)
            answerEverything(mistake = it == 0, leave = false)
            rule.onNodeWithText("Ronda completada").assertIsDisplayed()
        }
        val progress = repository.progress.value
        assertEquals(completed, progress.lessons)
        assertEquals(null, progress.session)
        assertTrue(progress.skills.values.any { it.pendingMistake })
        tapPrimary()
        rule.onNodeWithTag("recommended").assertIsDisplayed()
    }

    private fun lessonCorrectionAndReview(language: String, reviewTitle: String) {
        start(language, PracticeMode.SOUND)
        openLesson(LessonId.A01)
        answerEverything(mistake = true)
        rule.onNodeWithTag("review").assertDoesNotExist()
        rule.runOnIdle { viewModel.close() }

        // The next day: any change of progress or a return to the app shows the review.
        today = today.plusDays(1)
        openLesson(LessonId.A02)
        rule.runOnIdle { viewModel.close() }
        rule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("review"))
        rule.onNodeWithText(reviewTitle).assertIsDisplayed()
        rule.onNodeWithTag("review").performClick()
        assertEquals(SessionKind.REVIEW, session().lesson.kind)
        assertEquals(Concept.TRIADS, (session().skills.first().concept))
        answerEverything()
        rule.onNodeWithTag("review").assertDoesNotExist()
        val skill = repository.progress.value.skill(Concept.TRIADS, Modality.THEORY)!!
        assertEquals(false, skill.pendingMistake)
        assertEquals(1, skill.level)
    }

    @Test
    fun lessonAndReviewInCatalan() = lessonCorrectionAndReview("ca", "Repàs d'avui")

    @Test
    fun lessonAndReviewInSpanish() = lessonCorrectionAndReview("es", "Repaso de hoy")

    @Test
    fun lessonAndReviewInEnglish() = lessonCorrectionAndReview("en", "Today's review")
}
